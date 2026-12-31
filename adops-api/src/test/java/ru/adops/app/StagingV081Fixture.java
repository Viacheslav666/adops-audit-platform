package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.MapPropertySource;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import ru.adops.app.connector.har.HarHttpComparisonReportParser;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static ru.adops.app.StagingDatabaseRolesPostgresTest.*;
import static ru.adops.app.HarHttpComparisonFixture.*;

/** V081 direct actual PostgreSQL proof, synthetic-only fixtures; reused disposable staging cluster. */
final class StagingV081Fixture {
    private static final String PRE="s3_har_http_comparison_preview", IMP="s3_har_http_comparison_import", F="s6ap_har_http_comparison_";
    private static final String PREVIEW_SQL="INSERT INTO "+PRE+"(workspace_id,project_id,id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,created_by,receipt,expires_at,preview_hash,already_held_native_report,authorized_project_scope,no_personal_secrets_or_restricted_data,acknowledge_unverified_and_no_coverage) VALUES(?,?,?,?,'2026-12-23-v1',?,?,?,?,?,?::jsonb,clock_timestamp(),?,true,true,true,true) RETURNING preview_hash";
    private static final String CONFIRM_SQL="INSERT INTO "+IMP+"(workspace_id,project_id,id,preview_id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,preview_hash,created_by,confirm_import,idem_key,request_sha256) VALUES(?,?,?,?,?,'2026-12-23-v1',?,?,?,?,?,?,true,?,?) RETURNING request_sha256";
    private static final String HOLDER="e".repeat(64), PARSED="2026-01-03T00:00:00.000000Z";
    private record Scope(UUID project,UUID config){}
    private static Scope project(boolean mirror){
        var s=new Scope(UUID.randomUUID(),UUID.randomUUID());
        for(UUID ws:mirror?List.of(ws1,ws2):List.of(ws1))in(ws,()->{
            runtime.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,'V081 synthetic comparison')",ws,s.project);
            runtime.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/fixture\"}')",ws,s.project,s.config);
            runtime.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",s.config,ws,s.project);return true;
        });return s;
    }
    private static String actor(String role)throws Exception{
        String actor="oidc:"+sha("local-v081-"+UUID.randomUUID());String sql=read("preprovision.sql")
            .replace(" :'workspace_id'"," '"+ws1+"'").replace(" :'principal'"," '"+actor+"'").replace(" :'role'"," '"+role+"'")
            .replace(" :'workspace_name'"," ''").replace("\\gset",";");
        execute(migratorSource,sql);return actor;
    }
    private static ObjectNode r(Scope s,ObjectNode f){return receipt(f,ws1,s.project,s.config,UUID.randomUUID(),PARSED);}
    private static ObjectNode fixed(){try{return receipt(HarHttpComparisonFixture.parse(masked(true)),FIX_WS,FIX_PROJECT,FIX_CONFIG,FIX_RECEIPT,PARSED);}catch(Exception e){throw new AssertionError(e);}}
    private static ObjectNode newId(ObjectNode r){ObjectNode n=r.deepCopy();n.put("receiptId",UUID.randomUUID().toString());return rehash(n,true,true);}
    private static UUID id(JsonNode n){return UUID.fromString(n.path("receiptId").asText());}
    private static String preview(Scope s,String actor,ObjectNode r){
        return in(ws1,()->insertPreview(s,actor,r));
    }
    private static String insertPreview(Scope s,String actor,ObjectNode r){
        return runtime.queryForObject(PREVIEW_SQL,String.class,ws1,s.project,id(r),s.config,r.path("fileSha256").asText(),r.path("nativeFileSha256").asText(),r.path("bindingSha256").asText(),r.path("declarationSha256").asText(),actor,r.toString(),HOLDER);
    }
    private static String confirm(Scope s,String actor,ObjectNode r,String hash,String key,UUID imp){
        return in(ws1,()->runtime.queryForObject(CONFIRM_SQL,String.class,ws1,s.project,imp,id(r),s.config,r.path("fileSha256").asText(),r.path("nativeFileSha256").asText(),r.path("bindingSha256").asText(),r.path("declarationSha256").asText(),hash,actor,key,HOLDER));
    }
    private static boolean previewProof(UUID id){return in(ws1,()->runtime.queryForObject("SELECT "+F+"preview_proof(p) FROM "+PRE+" p WHERE id=?",Boolean.class,id));}
    private static boolean importProof(UUID id){return in(ws1,()->runtime.queryForObject("SELECT "+F+"import_proof(p,i) FROM "+IMP+" i JOIN "+PRE+" p ON (p.workspace_id,p.project_id,p.id)=(i.workspace_id,i.project_id,i.preview_id) WHERE i.id=?",Boolean.class,id));}
    private static int count(UUID w,Scope s,String table){return in(w,()->runtime.queryForObject("SELECT count(*)::int FROM "+table+" WHERE project_id=?",Integer.class,s.project));}
    private static void fails(String expected,Runnable action){assertEquals(expected,state(assertThrows(DataAccessException.class,action::run)));}
    private static String key(){return UUID.randomUUID().toString();}
    private static ObjectNode obs(ObjectNode r,int i){return (ObjectNode)r.path("pairs").get(i).path("observation");}
    private static ObjectNode pair(ObjectNode r,int i){return (ObjectNode)r.path("pairs").get(i);}
    private static void invalid(Scope s,ObjectNode r){int before=count(ws1,s,PRE);fails("XX000",()->preview(s,principal,r));assertEquals(before,count(ws1,s,PRE),"Failed direct write must leave no preview");}
    static void vectors()throws Exception{
        var r=fixed();String j=r.toString();
        assertEquals("852751b7ac5d15094758297e7d66a600437349a30cef5add96d198e8fcc5d810",r.path("bindingSha256").asText());
        assertEquals("bedecffe43e1f2d8606535c10aa8936c5e15bd98aa694f87e27b484c8eb829a8",r.path("declarationSha256").asText());
        assertEquals("73b565f547b66230a44d7c318d8f57de32bcc59bfb998a19c3405fc725961ba2",r.path("normalizedSha256").asText());
        // SQL independently canonicalizes explicit root and manifest with exact native masking bytes.
        for(String zone:List.of("UTC","Pacific/Honolulu","Europe/Paris"))in(ws1,()->{
            runtime.queryForObject("SELECT set_config('TimeZone',?,true)",String.class,zone);
            assertEquals(new String(bytes(projectFile(r)),StandardCharsets.US_ASCII),runtime.queryForObject("SELECT "+F+"canonical(?::jsonb,'file')",String.class,projectFile(r).toString()));
            assertEquals(new String(bytes(manifestProjection(r.path("pairs"))),StandardCharsets.US_ASCII),runtime.queryForObject("SELECT "+F+"canonical(?::jsonb,'manifest')",String.class,j));
            assertEquals(r.path("bindingSha256").asText(),runtime.queryForObject("SELECT "+F+"binding_digest(?::jsonb)",String.class,j));
            assertEquals(r.path("declarationSha256").asText(),runtime.queryForObject("SELECT "+F+"declaration_digest(?::jsonb,true,true,true,true)",String.class,j));
            assertEquals(r.path("normalizedSha256").asText(),runtime.queryForObject("SELECT "+F+"normalized_digest(?::jsonb)",String.class,j));
            String preview=runtime.queryForObject("""
                SELECT s6ap_har_http_comparison_preview_digest(jsonb_populate_record(NULL::s3_har_http_comparison_preview,
                  jsonb_build_object('workspace_id',?::text,'project_id',?::text,'config_version_id',?::text,'catalog_version','2026-12-23-v1','id',?::text,
                  'created_by','owner-é','created_at','2026-01-03T00:00:00.123456Z','expires_at','2026-01-03T00:15:00.123456Z','receipt',?::jsonb)))
                """,String.class,FIX_WS.toString(),FIX_PROJECT.toString(),FIX_CONFIG.toString(),FIX_RECEIPT.toString(),j);
            assertEquals("6c8d96fffc6beb52d84ce88685d20ef71f9fb8a09924670778ac02bd3c7ada22",preview);
            String confirm=runtime.queryForObject("""
                SELECT s6ap_har_http_comparison_request_digest(jsonb_populate_record(NULL::s3_har_http_comparison_import,
                  jsonb_build_object('workspace_id',?::text,'project_id',?::text,'created_by','owner-é','idem_key','fixture-key-12345678',
                  'preview_id',?::text,'preview_hash',?::text,'confirm_import',true)))
                """,String.class,FIX_WS.toString(),FIX_PROJECT.toString(),FIX_RECEIPT.toString(),preview);
            assertEquals("a95b8bb326960f0e3ba9b0426563e9ef6fce45bd116e4604689f9664910d59ac",confirm);return true;
        });
        assertArrayEquals(masked(true),bytes(projectFile(r)));assertArrayEquals(manifest(true),bytes(manifestProjection(r.path("pairs"))));
    }
    static void typedAndAcl()throws Exception{
        Scope s=project(true);String viewer=actor("VIEWER"),other=actor("OWNER");
        var f=HarHttpComparisonFixture.parse(masked(false));var r=r(s,f);
        assertThrows(DataAccessException.class,()->preview(s,viewer,r));
        String hash=preview(s,principal,r);assertTrue(previewProof(id(r)));assertEquals(0,count(ws2,s,PRE));
        UUID imported=UUID.randomUUID();String k=key();
        fails("P0815",()->confirm(s,principal,r,HOLDER,k,imported));
        fails("P0821",()->confirm(s,other,r,hash,k,imported));
        assertEquals(0,count(ws1,s,IMP));
        assertEquals(requestHash(ws1,s.project,principal,k,id(r),hash),confirm(s,principal,r,hash,k,imported));
        assertTrue(importProof(imported));assertEquals(0,count(ws2,s,IMP));
        fails("P0820",()->confirm(s,principal,r,hash,k,UUID.randomUUID()));
        fails("P0817",()->confirm(s,principal,r,hash,key(),UUID.randomUUID()));
        var duplicate=newId(r);String duplicateHash=preview(s,other,duplicate);
        fails("P0818",()->confirm(s,other,duplicate,duplicateHash,key(),UUID.randomUUID()));
        var sameNative=r(s,HarHttpComparisonFixture.parse(masked(true)));sameNative.put("nativeFileSha256",r.path("nativeFileSha256").asText());
        rehash(sameNative,true,true);assertNotEquals(r.path("manifestFileSha256"),sameNative.path("manifestFileSha256"));
        String sameNativeHash=preview(s,principal,sameNative);
        fails("P0818",()->confirm(s,principal,sameNative,sameNativeHash,key(),UUID.randomUUID()));
        var different=newId(r);different.put("nativeFileSha256",sha("unit-only alternate native digest"));rehash(different,true,true);
        assertEquals(r.path("manifestFileSha256"),different.path("manifestFileSha256"));String differentHash=preview(s,principal,different);
        assertNotNull(confirm(s,principal,different,differentHash,key(),UUID.randomUUID()));
        var zero=r(s,unavailable());String zeroHash=preview(s,principal,zero);assertEquals(0,zero.path("counts").path("retainedPairCount").asInt());
        assertNotNull(confirm(s,principal,zero,zeroHash,key(),UUID.randomUUID()));
        var max=r(s,dense());assertEquals(50,max.path("pairs").size());long start=System.nanoTime();String maxHash=preview(s,principal,max);assertTrue(previewProof(id(max)));
        UUID maxImport=UUID.randomUUID();assertNotNull(confirm(s,principal,max,maxHash,key(),maxImport));assertTrue(importProof(maxImport));
        assertTrue(System.nanoTime()-start<Duration.ofSeconds(15).toNanos(),"Maximum coherent 50 pairs, actual preview+confirm+proof bounded");
        var validShare=r(s,shared(true));assertNotNull(preview(s,principal,validShare));
        var repeat=r(s,shared(false));invalid(s,repeat); // Rehashed identical retained identity but impossible header presence in shared repeat200.
        var lowerBody=r(s,unavailable());pair(lowerBody,0).put("outcome","UNAVAILABLE_BODY");rehash(lowerBody,true,true);invalid(s,lowerBody);
        var source=HarHttpComparisonFixture.parse(masked(true));
        for(String bad:List.of("COUNTS","ORDER","DUPLICATE_MEMBER","NATIVE_BOUND","MISSING_OBS","UNKNOWN","BAD_STATUS","BAD_VALIDATOR","BAD_BODY","VARY","LOCATION","NULL_LOCATION","BAD_TIME","TIME_ORDER","FRACTIONAL","UNKNOWN_PAIR_KEY","INVALID_SHARED_URL","INVALID_SHARED_ACCEPT","INVALID_SHARED_VARY","MANIFEST","FILE","PROJECTION")){
            var x=r(s,Set.of("INVALID_SHARED_URL","INVALID_SHARED_ACCEPT","INVALID_SHARED_VARY").contains(bad)?shared(true):source);
            switch(bad){
                case "COUNTS" -> ((ObjectNode)x.path("counts")).put("declaredPairCount",11);
                case "ORDER" -> pair(x,0).put("firstNativeOrdinal",3);
                case "DUPLICATE_MEMBER" -> pair(x,2).put("firstNativeOrdinal",3);
                case "NATIVE_BOUND" -> pair(x,9).put("secondNativeOrdinal",22);
                case "MISSING_OBS" -> pair(x,0).putNull("observation");
                case "UNKNOWN" -> pair(x,4).put("outcome","UNAVAILABLE_UNKNOWN");
                case "BAD_STATUS" -> obs(x,0).put("secondStatus",302);
                case "BAD_VALIDATOR" -> obs(x,2).put("repeatEtag","ABSENT");
                case "BAD_BODY" -> obs(x,0).put("repeatBodySize","WRITER_REPORTED_POSITIVE_200");
                case "VARY" -> obs(x,0).putArray("varyNames").add("accept");
                case "LOCATION" -> obs(x,1).put("firstResolvedLocationSha256",sha("wrong location"));
                case "NULL_LOCATION" -> obs(x,1).putNull("firstResolvedLocationSha256");
                case "BAD_TIME" -> obs(x,0).put("firstStartedAt","2026-01-01T00:00:00.010001Z");
                case "TIME_ORDER" -> obs(x,0).put("secondStartedAt",obs(x,0).path("firstStartedAt").asText());
                case "FRACTIONAL" -> obs(x,0).put("secondStatus",304.0);
                case "UNKNOWN_PAIR_KEY" -> pair(x,0).put("unknown",false);
                case "INVALID_SHARED_URL" -> obs(x,0).put("firstUrlSha256",sha("wrong")).put("secondUrlSha256",sha("wrong"));
                case "INVALID_SHARED_ACCEPT" -> obs(x,0).put("accept","SINGLE_LITERAL_MATCH");
                case "INVALID_SHARED_VARY" -> {obs(x,0).put("accept","SINGLE_LITERAL_MATCH").putArray("varyNames").add("accept");obs(x,1).put("accept","SINGLE_LITERAL_MATCH");}
                case "MANIFEST" -> x.put("manifestFileSha256",sha("wrong manifest"));
                case "FILE" -> x.put("fileBytes",x.path("fileBytes").asInt()+1);
                case "PROJECTION" -> x.put("rawField","unit-only sentinel");
                default -> throw new AssertionError(bad);
            }
            rehash(x,!bad.equals("FILE"),!bad.equals("MANIFEST"));invalid(s,x);
        }
        var future=r(s,HarHttpComparisonFixture.parse(masked(false)));
        for(int i=0;i<2;i++)obs(future,i).put("firstStartedAt","2099-01-01T00:00:00.001000Z").put("secondStartedAt","2099-01-01T00:00:00.002000Z");
        rehash(future,true,true);fails("P0822",()->preview(s,principal,future));
        var wrong=r(s,f);wrong.put("expectedOriginSha256",sha("https://example.org"));rehash(wrong,true,true);fails("P0814",()->preview(s,principal,wrong));
        // No source admission to existing durable evaluation plan even with an actual committed receipt.
        assertThrows(DataAccessException.class,()->in(ws1,()->runtime.update("INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,rule_ids,sources,max_age_days,important_url_sha256,expires_at,plan_hash) VALUES(?,?,?,?,'2026-12-23-v1',?,'[\"M-08\"]',?::jsonb,90,'[]',clock_timestamp(),?)",ws1,s.project,UUID.randomUUID(),s.config,principal,"[{\"source\":\"HAR_HTTP_COMPARISON_OWNER\",\"importId\":\""+imported+"\"}]",HOLDER)));
        assertThrows(DataAccessException.class,()->in(ws1,()->runtime.update("UPDATE "+PRE+" SET receipt='{}' WHERE id=?",id(r))));
        assertThrows(DataAccessException.class,()->in(ws1,()->runtime.update("DELETE FROM "+IMP+" WHERE id=?",imported)));
        assertThrows(DataAccessException.class,()->runtime.execute("TRUNCATE "+PRE));
        fails("XX000",()->in(ws1,()->runtime.queryForObject("SELECT "+F+"import_proof(p,jsonb_populate_record(i,jsonb_build_object('created_at',p.expires_at))) FROM "+IMP+" i JOIN "+PRE+" p ON (p.workspace_id,p.project_id,p.id)=(i.workspace_id,i.project_id,i.preview_id) WHERE i.id=?",Boolean.class,imported)));
        assertEquals(4,count(ws1,s,IMP));assertEquals(7,count(ws1,s,PRE));
    }
    static void lockAndAcl()throws Exception{
        Scope s=project(false);var r=r(s,HarHttpComparisonFixture.parse(masked(false)));
        try(Connection holding=owner.getDataSource().getConnection()){
            holding.setAutoCommit(false);
            try(PreparedStatement p=holding.prepareStatement("SELECT id FROM s1_project WHERE workspace_id=? AND id=? FOR UPDATE")){
                try(PreparedStatement scope=holding.prepareStatement("SELECT set_config('adops.workspace_id',?,true)")){scope.setString(1,ws1.toString());scope.execute();}
                p.setObject(1,ws1);p.setObject(2,s.project);try(ResultSet rs=p.executeQuery()){assertTrue(rs.next());}
                for(String timeout:List.of("lock_timeout","statement_timeout")){
                    fails(timeout.equals("lock_timeout")?"55P03":"57014",()->in(ws1,()->{runtime.queryForObject("SELECT set_config(?,'50ms',true)",String.class,timeout);return insertPreview(s,principal,r);}));
                    assertEquals(0,count(ws1,s,PRE));
                }
            }finally{holding.rollback();}
        }
        assertNotNull(preview(s,principal,r));
        var guard=new StagingDatabaseRoleGuard(runtime);guard.verify();
        assertEquals(81,runtime.queryForObject("SELECT count(*)::int FROM flyway_schema_history WHERE success AND version IS NOT NULL",Integer.class));
        assertEquals(754,runtime.queryForObject("SELECT count(DISTINCT p.proname)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname<>'s5_staging_workspace_lock_only'",Integer.class));
        assertEquals(755,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname<>'s5_staging_workspace_lock_only'",Integer.class));
        assertEquals(135,runtime.queryForObject("SELECT count(*)::int FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace WHERE n.nspname='public' AND c.relkind='r'",Integer.class));
        var signatures=List.of("token(text)","scalar(jsonb)","nested_tokens(jsonb,text)","binding_digest(jsonb)","declaration_digest(jsonb,boolean,boolean,boolean,boolean)","normalized_digest(jsonb)",
            "preview_digest("+PRE+")","request_digest("+IMP+")","origin_sha(uuid,uuid,uuid)","int(jsonb,text,bigint,bigint)","time(jsonb,text)","native_time(jsonb,text)","canonical(jsonb,text)",
            "validate(jsonb,uuid,uuid,uuid,text,uuid,text,timestamptz,boolean,boolean,boolean,boolean)","preview_proof("+PRE+")","import_proof("+PRE+","+IMP+")","preview_guard()","import_guard()");
        assertEquals(18,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname LIKE 's6ap_har_http_comparison_%'",Integer.class));
        for(String signature:signatures)assertTrue(runtime.queryForObject("""
           SELECT r.rolname='adops_owner' AND NOT p.prosecdef AND has_function_privilege('adops_runtime',p.oid,'EXECUTE')
           AND NOT has_function_privilege('adops_gsc_fixture_worker',p.oid,'EXECUTE')
           AND NOT EXISTS(SELECT 1 FROM aclexplode(coalesce(p.proacl,acldefault('f',p.proowner))) a WHERE a.grantee=0 OR a.is_grantable AND a.grantee=(SELECT oid FROM pg_roles WHERE rolname='adops_runtime'))
           FROM pg_proc p JOIN pg_roles r ON r.oid=p.proowner WHERE p.oid=to_regprocedure(?)
           """,Boolean.class,F+signature),signature);
        for(String table:List.of(PRE,IMP))assertTrue(runtime.queryForObject("""
           SELECT c.relrowsecurity AND c.relforcerowsecurity AND r.rolname='adops_owner'
           AND has_table_privilege('adops_runtime',c.oid,'SELECT') AND has_table_privilege('adops_runtime',c.oid,'INSERT')
           AND NOT has_table_privilege('adops_runtime',c.oid,'UPDATE,DELETE,TRUNCATE,REFERENCES,TRIGGER')
           AND NOT has_table_privilege('adops_gsc_fixture_worker',c.oid,'SELECT,INSERT,UPDATE,DELETE,TRUNCATE,REFERENCES,TRIGGER')
           AND NOT EXISTS(SELECT 1 FROM aclexplode(coalesce(c.relacl,acldefault('r',c.relowner))) a WHERE a.grantee=0 OR a.is_grantable AND a.grantee=(SELECT oid FROM pg_roles WHERE rolname='adops_runtime'))
           FROM pg_class c JOIN pg_roles r ON r.oid=c.relowner WHERE c.oid=to_regclass(?)
           """,Boolean.class,table),table);
        String fn=F+"token(text)";
        for(var change:List.of(
            List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_gsc_fixture_worker","REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_gsc_fixture_worker"),
            List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO PUBLIC","REVOKE EXECUTE ON FUNCTION "+fn+" FROM PUBLIC"),
            List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime WITH GRANT OPTION","REVOKE GRANT OPTION FOR EXECUTE ON FUNCTION "+fn+" FROM adops_runtime"),
            List.of("REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_runtime","GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime"),
            List.of("ALTER FUNCTION "+fn+" SECURITY DEFINER","ALTER FUNCTION "+fn+" SECURITY INVOKER"),
            List.of("GRANT UPDATE(receipt) ON "+PRE+" TO adops_runtime","REVOKE UPDATE(receipt) ON "+PRE+" FROM adops_runtime"),
            List.of("GRANT SELECT(receipt) ON "+PRE+" TO adops_gsc_fixture_worker","REVOKE SELECT(receipt) ON "+PRE+" FROM adops_gsc_fixture_worker"))){
            owner.execute(change.getFirst());try{assertThrows(IllegalStateException.class,guard::verify);}finally{owner.execute(change.getLast());}
        }
        guard.verify();
    }
    /** Test-only historical seed: insert exact proof-consistent old rows, with all table constraints
     * active, in the disposable cluster. The production guard remains authoritative for normal inserts. */
    private static void seedExpired(Scope s,ObjectNode r,UUID importId,String key){
        var ownerTx=new TransactionTemplate(new DataSourceTransactionManager(owner.getDataSource()));
        ownerTx.executeWithoutResult(status->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws1.toString());
            owner.execute("ALTER TABLE "+PRE+" DISABLE TRIGGER "+F+"preview_insert");
            if(importId!=null)owner.execute("ALTER TABLE "+IMP+" DISABLE TRIGGER "+F+"import_insert");
            try{
                String hash=previewHash(r,principal,PREVIEW_TIME,EXPIRES_TIME);
                assertEquals(1,owner.update("""
                    INSERT INTO s3_har_http_comparison_preview(workspace_id,project_id,id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,created_by,receipt,created_at,expires_at,preview_hash,already_held_native_report,authorized_project_scope,no_personal_secrets_or_restricted_data,acknowledge_unverified_and_no_coverage)
                    VALUES(?,?,?,?,'2026-12-23-v1',?,?,?,?,?,?::jsonb,?::timestamptz,?::timestamptz,?,true,true,true,true)
                    """,ws1,s.project,id(r),s.config,r.path("fileSha256").asText(),r.path("nativeFileSha256").asText(),r.path("bindingSha256").asText(),r.path("declarationSha256").asText(),principal,r.toString(),PREVIEW_TIME,EXPIRES_TIME,hash));
                if(importId!=null)assertEquals(1,owner.update("""
                    INSERT INTO s3_har_http_comparison_import(workspace_id,project_id,id,preview_id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,preview_hash,created_by,created_at,confirm_import,idem_key,request_sha256)
                    VALUES(?,?,?,?,?,'2026-12-23-v1',?,?,?,?,?,?,?::timestamptz,true,?,?)
                    """,ws1,s.project,importId,id(r),s.config,r.path("fileSha256").asText(),r.path("nativeFileSha256").asText(),r.path("bindingSha256").asText(),r.path("declarationSha256").asText(),hash,principal,"2026-01-03T00:01:00.123456Z",key,requestHash(ws1,s.project,principal,key,id(r),hash)));
            }finally{
                if(importId!=null)owner.execute("ALTER TABLE "+IMP+" ENABLE TRIGGER "+F+"import_insert");
                owner.execute("ALTER TABLE "+PRE+" ENABLE TRIGGER "+F+"preview_insert");
            }
        });
    }
    static void expiryAndQuota()throws Exception{
        Scope s=project(false);var f=HarHttpComparisonFixture.parse(masked(false));var historical=r(s,f);var unused=r(s,HarHttpComparisonFixture.parse(masked(true)));
        UUID imported=UUID.randomUUID();String idem=key();seedExpired(s,historical,imported,idem);seedExpired(s,unused,null,null);
        assertTrue(previewProof(id(historical)));assertTrue(importProof(imported));assertTrue(previewProof(id(unused)));
        assertTrue(runtime.queryForObject("SELECT clock_timestamp()>'2026-01-03T00:15:00.123456Z'::timestamptz",Boolean.class),"Synthetic frozen historical expiry must be in the past");
        var repo=new HarHttpComparisonImportRepository(runtime,new com.fasterxml.jackson.databind.ObjectMapper().findAndRegisterModules().setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS),new DataSourceTransactionManager(runtimeSource));
        String oldHash=previewHash(historical,principal,PREVIEW_TIME,EXPIRES_TIME),unusedHash=previewHash(unused,principal,PREVIEW_TIME,EXPIRES_TIME);
        var replay=repo.confirm(ws1,s.project,principal,id(historical),oldHash,idem);
        assertEquals(imported,replay.importId());assertEquals(1,count(ws1,s,IMP));assertEquals(replay,repo.getImport(ws1,s.project,principal,imported));
        var expired=assertThrows(HarHttpComparisonImportRepository.Problem.class,()->repo.confirm(ws1,s.project,principal,id(unused),unusedHash,key()));
        assertEquals(409,expired.status());assertEquals("HAR_HTTP_COMPARISON_PREVIEW_EXPIRED",expired.code());
        fails("P0816",()->confirm(s,principal,unused,unusedHash,key(),UUID.randomUUID()));
        String different=key();assertEquals("HAR_HTTP_COMPARISON_PREVIEW_EXPIRED",assertThrows(HarHttpComparisonImportRepository.Problem.class,()->repo.confirm(ws1,s.project,principal,id(historical),oldHash,different)).code());
        UUID next=UUID.randomUUID();in(ws1,()->{runtime.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,2,'{\"siteUrl\":\"https://example.org/\"}')",ws1,s.project,next);runtime.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",next,ws1,s.project);return true;});
        assertEquals(replay,repo.confirm(ws1,s.project,principal,id(historical),oldHash,idem));
        assertEquals("HAR_HTTP_COMPARISON_CONFIG_STALE",assertThrows(HarHttpComparisonImportRepository.Problem.class,()->repo.confirm(ws1,s.project,principal,id(unused),unusedHash,key())).code());
        assertEquals("IDEMPOTENCY_CONFLICT",assertThrows(HarHttpComparisonImportRepository.Problem.class,()->repo.confirm(ws1,s.project,principal,id(unused),unusedHash,idem)).code());
        assertEquals(1,count(ws1,s,IMP));
        Scope q=project(false);
        var zero=unavailable();
        // Historical rows are legitimate full proofs and count toward lifetime quotas, not the current rolling window.
        var ownerTx=new TransactionTemplate(new DataSourceTransactionManager(owner.getDataSource()));
        ownerTx.executeWithoutResult(status->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws1.toString());owner.execute("ALTER TABLE "+PRE+" DISABLE TRIGGER "+F+"preview_insert");
            try{
                for(int i=0;i<90;i++){
                    var row=r(q,zero);String hash=previewHash(row,principal,PREVIEW_TIME,EXPIRES_TIME);
                    assertEquals(1,owner.update("""
                        INSERT INTO s3_har_http_comparison_preview(workspace_id,project_id,id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,created_by,receipt,created_at,expires_at,preview_hash,already_held_native_report,authorized_project_scope,no_personal_secrets_or_restricted_data,acknowledge_unverified_and_no_coverage)
                        VALUES(?,?,?,?,'2026-12-23-v1',?,?,?,?,?,?::jsonb,?::timestamptz,?::timestamptz,?,true,true,true,true)
                        """,ws1,q.project,id(row),q.config,row.path("fileSha256").asText(),row.path("nativeFileSha256").asText(),row.path("bindingSha256").asText(),row.path("declarationSha256").asText(),principal,row.toString(),PREVIEW_TIME,EXPIRES_TIME,hash));
                }
            }finally{owner.execute("ALTER TABLE "+PRE+" ENABLE TRIGGER "+F+"preview_insert");}
        });
        assertEquals(90,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM "+PRE+" p WHERE project_id=? AND "+F+"preview_proof(p)",Integer.class,q.project)));
        for(int i=0;i<10;i++)assertNotNull(preview(q,principal,r(q,zero)));
        assertEquals(100,count(ws1,q,PRE));fails("P0812",()->preview(q,principal,r(q,zero)));assertEquals(100,count(ws1,q,PRE));
        Scope rate=project(false);for(int i=0;i<10;i++)assertNotNull(preview(rate,principal,r(rate,zero)));
        fails("P0813",()->preview(rate,principal,r(rate,zero)));assertEquals(10,count(ws1,rate,PRE));
    }
    @TestConfiguration @EnableWebMvc @EnableWebSecurity
    static class WebFixture {
        @Bean HarHttpComparisonImportController controller(HarHttpComparisonImportService service){return new HarHttpComparisonImportController(service);}
        @Bean HarHttpComparisonImportAdvice advice(){return new HarHttpComparisonImportAdvice();}
    }
    private static byte[] upload(byte[] raw,UUID config){
        var o=JSON.createObjectNode().put("configVersionId",config.toString()).put("catalogVersionId",CATALOG).put("fileBase64",Base64.getEncoder().encodeToString(raw));
        for(String flag:List.of("alreadyHeldNativeReport","authorizedProjectScope","noPersonalSecretsOrRestrictedData","acknowledgeUnverifiedAndNoCoverage"))o.put(flag,true);return bytes(o);
    }
    private static byte[] confirmBody(JsonNode p){return bytes(JSON.createObjectNode().put("previewId",p.path("previewId").asText()).put("previewHash",p.path("previewHash").asText()).put("confirmImport",true));}
    private static org.springframework.mock.web.MockHttpServletRequest body(byte[] value){
        var r=new org.springframework.mock.web.MockHttpServletRequest();r.setMethod("POST");r.setContentType("application/json");r.setContent(value);return r;
    }
    /** Deliberately corrupt a synthetic retained receipt for public 500/redaction proof; restore in finally. */
    private static void replaceStoredReceipt(UUID previewId,ObjectNode receipt){
        var ownerTx=new TransactionTemplate(new DataSourceTransactionManager(owner.getDataSource()));
        ownerTx.executeWithoutResult(status->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws1.toString());
            owner.execute("ALTER TABLE "+PRE+" DISABLE TRIGGER "+F+"preview_immutable");
            try{assertEquals(1,owner.update("UPDATE "+PRE+" SET receipt=?::jsonb WHERE id=?",receipt.toString(),previewId));}
            finally{owner.execute("ALTER TABLE "+PRE+" ENABLE TRIGGER "+F+"preview_immutable");}
        });
    }
    static void http()throws Exception{
        Scope s=project(true);String viewer=actor("VIEWER"),other=actor("OWNER");
        var repo=new HarHttpComparisonImportRepository(runtime,new com.fasterxml.jackson.databind.ObjectMapper().findAndRegisterModules().setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS),new DataSourceTransactionManager(runtimeSource));
        var service=new HarHttpComparisonImportService(repo);
        try(var context=new AnnotationConfigWebApplicationContext()){
            context.setServletContext(new MockServletContext());context.getEnvironment().setActiveProfiles("test");
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("synthetic-test",Map.<String,Object>of("ADOPS_DEV_USERNAME","synthetic-owner","ADOPS_DEV_PASSWORD","synthetic-password-for-local-test")));
            context.register(WebFixture.class,SecurityConfig.class);context.addBeanFactoryPostProcessor(factory->factory.registerSingleton("harService",service));context.refresh();
            MockMvc mvc=MockMvcBuilders.webAppContextSetup(context).addFilters(new HarHttpComparisonUploadFilter()).apply(springSecurity()).build();
            String previews="/api/v1/projects/"+s.project+"/har-http-comparison-import-previews",imports="/api/v1/projects/"+s.project+"/har-http-comparison-imports";
            byte[] raw=masked(true);
            mvc.perform(post(previews).with(user(principal).roles("OWNER")).header("X-Workspace-Id",ws1.toString()).contentType("application/json").content(upload(raw,s.config))).andExpect(status().isForbidden()).andExpect(header().string("Cache-Control","no-store"));
            mvc.perform(post(previews).with(user(viewer).roles("VIEWER")).with(csrf().asHeader()).header("X-Workspace-Id",ws1.toString()).contentType("application/json").content(upload(raw,s.config))).andExpect(status().isForbidden()).andExpect(header().string("Cache-Control","no-store"));
            for(byte[] b:List.of(nativeHar(false),manifest(false))){
                var rejected=mvc.perform(post(previews).with(user(principal).roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",ws1.toString()).contentType("application/json").content(upload(b,s.config)))
                    .andExpect(status().isBadRequest()).andExpect(header().string("Cache-Control","no-store")).andReturn();
                assertEquals(6,JSON.readTree(rejected.getResponse().getContentAsByteArray()).size());
                assertFalse(rejected.getResponse().getContentAsString().contains("example.com"));assertFalse(rejected.getResponse().getContentAsString().contains("WebInspector"));
            }
            assertEquals(0,count(ws1,s,PRE));
            long started=System.nanoTime();
            var created=mvc.perform(post(previews).with(user(principal).roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",ws1.toString()).contentType("application/json").content(upload(raw,s.config))).andExpect(status().isCreated()).andExpect(header().string("Cache-Control","no-store")).andReturn();
            var preview=JSON.readTree(created.getResponse().getContentAsByteArray());assertEquals(7,preview.size());var rr=preview.path("receipt");
            assertEquals(29,rr.size());assertEquals(10,rr.path("pairs").size());assertEquals(4,rr.path("counts").path("retainedPairCount").asInt());assertEquals(6,rr.path("counts").path("unavailablePairCount").asInt());
            assertEquals(sha(raw),rr.path("fileSha256").asText());assertFalse(rr.path("authorizesMetricPass").asBoolean());assertFalse(rr.path("populationCoverageKnown").asBoolean());assertFalse(preview.toString().contains("example.com"));
            assertEquals(Duration.ofSeconds(900),Duration.between(Instant.parse(preview.path("createdAt").asText()),Instant.parse(preview.path("expiresAt").asText())));
            String prUrl=previews+"/"+preview.path("previewId").asText();
            mvc.perform(get(prUrl).with(user(viewer).roles("VIEWER")).header("X-Workspace-Id",ws1.toString())).andExpect(status().isForbidden());
            mvc.perform(get(prUrl).with(user(other).roles("OWNER")).header("X-Workspace-Id",ws1.toString())).andExpect(status().isNotFound());
            assertEquals(preview,JSON.readTree(mvc.perform(get(prUrl).with(user(principal).roles("OWNER")).header("X-Workspace-Id",ws1.toString())).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray()));
            String idem=key();byte[] confirm=confirmBody(preview);
            HarHttpComparisonImportRepository.Import committed;
            try(var pool=Executors.newVirtualThreadPerTaskExecutor()){
                var one=pool.submit(()->service.confirm(ws1,s.project,principal,idem,body(confirm)));
                var two=pool.submit(()->service.confirm(ws1,s.project,principal,idem,body(confirm)));
                committed=one.get(20,TimeUnit.SECONDS);assertEquals(committed,two.get(20,TimeUnit.SECONDS));
            }
            var replay=mvc.perform(post(imports).with(user(principal).roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",ws1.toString()).header("Idempotency-Key",idem).contentType("application/json").content(confirm)).andExpect(status().isCreated()).andExpect(header().string("Cache-Control","no-store")).andReturn();
            JsonNode commit=JSON.readTree(replay.getResponse().getContentAsByteArray());assertEquals(8,commit.size());assertEquals(rr,commit.path("receipt"));assertEquals("COMMITTED",commit.path("status").asText());assertEquals(committed.importId().toString(),commit.path("importId").asText());assertNotEquals(commit.path("previewId"),commit.path("importId"));
            assertEquals(1,count(ws1,s,IMP));
            var history=JSON.readTree(mvc.perform(get(imports).with(user(viewer).roles("VIEWER")).header("X-Workspace-Id",ws1.toString())).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
            assertEquals(2,history.size());assertEquals(1,history.path("total").asInt());assertEquals(28,history.at("/items/0/receipt").size());assertFalse(history.at("/items/0/receipt").has("pairs"));
            String detail=imports+"/"+committed.importId();
            assertEquals(commit,JSON.readTree(mvc.perform(get(detail).with(user(viewer).roles("VIEWER")).header("X-Workspace-Id",ws1.toString())).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray()));
            mvc.perform(get(detail).with(user(principal).roles("VIEWER")).header("X-Workspace-Id",ws2.toString())).andExpect(status().isNotFound());
            assertTrue(System.nanoTime()-started<Duration.ofSeconds(15).toNanos(),"Actual source preview/confirm/detail/history bounded");
            // Corrupt stored proof after a genuine committed synthetic import; API and replay fail closed, never return raw receipt.
            var broken=(ObjectNode)rr.deepCopy();broken.put("rawField","unit-only-private-sentinel");rehash(broken,true,true);
            replaceStoredReceipt(committed.previewId(),broken);
            try{
                var bad=mvc.perform(get(detail).with(user(viewer).roles("VIEWER")).header("X-Workspace-Id",ws1.toString()))
                    .andExpect(status().isInternalServerError()).andExpect(header().string("Cache-Control","no-store"))
                    .andExpect(jsonPath("$.code").value("INVALID_STORED_HAR_HTTP_COMPARISON_SOURCE")).andReturn();
                assertEquals(6,JSON.readTree(bad.getResponse().getContentAsByteArray()).size());
                assertFalse(bad.getResponse().getContentAsString().contains("unit-only-private-sentinel"));
                mvc.perform(post(imports).with(user(principal).roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",ws1.toString()).header("Idempotency-Key",idem).contentType("application/json").content(confirm))
                    .andExpect(status().isInternalServerError()).andExpect(jsonPath("$.code").value("INVALID_STORED_HAR_HTTP_COMPARISON_SOURCE"));
                assertEquals(1,count(ws1,s,IMP));
            }finally{replaceStoredReceipt(committed.previewId(),(ObjectNode)rr);}
            assertTrue(importProof(committed.importId()));
            var untouched=service.preview(ws1,s.project,principal,body(upload(masked(false),s.config)));
            UUID next=UUID.randomUUID();in(ws1,()->{runtime.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,2,'{\"siteUrl\":\"https://example.org/\"}')",ws1,s.project,next);runtime.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",next,ws1,s.project);return true;});
            assertEquals(committed,service.confirm(ws1,s.project,principal,idem,body(confirm)));
            assertEquals(committed,repo.getImport(ws1,s.project,viewer,committed.importId()));
            var stale=assertThrows(HarHttpComparisonImportRepository.Problem.class,()->repo.confirm(ws1,s.project,principal,untouched.previewId(),untouched.previewHash(),key()));
            assertEquals(409,stale.status());assertEquals("HAR_HTTP_COMPARISON_CONFIG_STALE",stale.code());
        }
    }
}
