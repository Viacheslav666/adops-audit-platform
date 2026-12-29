package ru.adops.app;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.*;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import ru.adops.app.connector.serp.SerpAdvancedReportParser;
import ru.adops.app.connector.serp.SerpCorpusReceipt;
import ru.adops.app.connector.serp.SerpCorpusReceipt.Original;
import ru.adops.app.connector.serp.SerpCorpusReceipt.Selection;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.function.Supplier;
import static ru.adops.app.SerpCorpusProblem.Code.*;

/** Independent Java proof over the exact scoped original V045 pairs, never SQL-projected evidence. */
@Repository
class SerpCorpusRepository {
    private static final String CATALOG=SerpCorpusReceipt.CATALOG,ZERO="0".repeat(64);
    @JsonInclude(JsonInclude.Include.ALWAYS)
    @JsonPropertyOrder({"previewId","previewHash","projectId","configVersionId","catalogVersionId","createdAt","expiresAt","receipt"})
    record Preview(UUID previewId,String previewHash,UUID projectId,UUID configVersionId,String catalogVersionId,
        String createdAt,String expiresAt,SerpCorpusReceipt receipt){
        @Override public String toString(){return "SerpCorpusPreview[redacted]";}
    }
    @JsonInclude(JsonInclude.Include.ALWAYS)
    @JsonPropertyOrder({"corpusId","previewId","previewHash","projectId","configVersionId","catalogVersionId","createdAt","status","receipt"})
    record Corpus(UUID corpusId,UUID previewId,String previewHash,UUID projectId,UUID configVersionId,String catalogVersionId,
        String createdAt,String status,SerpCorpusReceipt receipt){
        @Override public String toString(){return "SerpCorpus[redacted]";}
    }
    @JsonInclude(JsonInclude.Include.ALWAYS)
    record History(List<Corpus> items,UUID nextCursor){
        History{items=List.copyOf(items);}
    }
    private record RawPreview(UUID workspace,UUID project,UUID id,UUID cfg,String cat,String actor,Instant created,
        Instant expiry,String receipt,String selected,String set,String core,String normalized,String hash,
        boolean aggregate,boolean declared,boolean acknowledge){}
    private record RawImport(UUID workspace,UUID project,UUID id,UUID preview,UUID cfg,String cat,String actor,
        Instant created,String status,String key,String request,boolean confirm,String set,String core,String normalized,String hash){}
    private record Proven(RawPreview raw,SerpCorpusReceipt receipt){
        Preview dto(){return new Preview(raw.id(),raw.hash(),raw.project(),raw.cfg(),raw.cat(),time(raw.created()),time(raw.expiry()),receipt);}
    }
    private record PageKey(UUID id,Instant created){}
    private record Bound(int rows,long bytes){}
    private static final String PREVIEW_TABLE="s3x_serp_corpus_preview",IMPORT_TABLE="s3x_serp_corpus_import";
    // The full original V045 composite FK, not just matching preview IDs.
    private static final String ORIGINAL_JOIN=" FROM s3o_serp_advanced_import i JOIN s3o_serp_advanced_preview p ON "+
        "(i.workspace_id,i.project_id,i.preview_id,i.config_version_id,i.catalog_version,i.file_sha256,i.native_file_sha256,i.binding_sha256,i.declaration_sha256,i.preview_hash,i.created_by)="+
        "(p.workspace_id,p.project_id,p.id,p.config_version_id,p.catalog_version,p.file_sha256,p.native_file_sha256,p.binding_sha256,p.declaration_sha256,p.preview_hash,p.created_by)";
    private static final String SOURCE_FIELDS="""
        p.workspace_id,p.project_id,p.id,p.config_version_id,p.catalog_version,p.created_by,p.created_at,p.expires_at,
        p.receipt::text AS receipt_text,p.file_sha256,p.native_file_sha256,p.binding_sha256,p.declaration_sha256,p.preview_hash,
        p.already_held_native_report,p.authorized_project_scope,p.no_personal_secrets_or_restricted_data,p.acknowledge_unverified_and_no_coverage,
        i.workspace_id AS iw,i.project_id AS ip,i.id AS iid,i.preview_id AS ipre,i.config_version_id AS icfg,i.catalog_version AS icat,
        i.created_by AS iactor,i.created_at AS icreated,i.file_sha256 AS ifile,i.native_file_sha256 AS inative,
        i.binding_sha256 AS ibinding,i.declaration_sha256 AS ideclaration,i.preview_hash AS ihash,
        i.confirm_import,i.idem_key,i.request_sha256,i.status
        """;
    private final JdbcTemplate db;private final ObjectMapper json;private final TransactionTemplate tx;
    SerpCorpusRepository(JdbcTemplate db,ObjectMapper mapper,PlatformTransactionManager manager){
        this.db=db;this.json=mapper.copy().findAndRegisterModules().setSerializationInclusion(JsonInclude.Include.ALWAYS)
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        tx=new TransactionTemplate(manager);tx.setTimeout(15);
    }
    void authorize(UUID ws,UUID p,String actor,boolean owner){in(ws,()->{member(ws,p,actor,owner);return null;});}

    Preview preview(UUID ws,UUID p,String actor,UUID cfg,List<Selection> picked){
        return in(ws,()->{
            lock(ws,p,actor);requireCurrent(ws,p,cfg);
            Instant asOf=now();
            UUID id=UUID.randomUUID();
            List<Selection> selected=canonical(picked,false);
            var expected=derive(ws,p,cfg,CATALOG,id,selected,asOf,false);
            String payload=write(expected);
            // The SQL guard independently derives the projection and authoritative clock.
            RawPreview row=one(db.query("INSERT INTO "+PREVIEW_TABLE+
                "(workspace_id,project_id,id,config_version_id,catalog_version,created_by,receipt,selected_sources,source_set_sha256,core_sha256,normalized_sha256,preview_hash,created_at,expires_at,confirm_authorized_aggregation,confirm_declared_selected_core,acknowledge_unverified_and_no_coverage) "+
                "VALUES(?,?,?,?,?,?,?::jsonb,?::jsonb,?,?,?,?,clock_timestamp(),clock_timestamp(),true,true,true) RETURNING *",
                this::rawPreview,ws,p,id,cfg,CATALOG,actor,payload,write(selected),expected.sourceSetSha256(),expected.coreSha256(),expected.normalizedSha256(),ZERO));
            if(!ws.equals(row.workspace())||!p.equals(row.project())||!cfg.equals(row.cfg())||!id.equals(row.id())
                ||!actor.equals(row.actor())||row.created().isBefore(asOf))throw bad();
            // No redundant full original SQL proof in the same newly inserted transaction:
            // actual canonical returned payload is compared with independently derived Java candidate.
            validatePreview(row,expected,selected,now());
            return new Proven(row,expected).dto();
        });
    }
    Corpus confirm(UUID ws,UUID p,String actor,UUID previewId,String hash,String key){
        if(key==null||!key.matches("[A-Za-z0-9._:-]{16,128}"))throw error(INVALID_SERP_CORPUS_HEADERS);
        if(previewId==null||hash==null||!hash.matches("[a-f0-9]{64}"))throw error(INVALID_SERP_CORPUS_CONFIRMATION);
        return in(ws,()->{
            lock(ws,p,actor);
            String request=SerpCorpusReceipt.requestHash(ws,p,actor,key,previewId,hash);
            var prior=db.query("SELECT * FROM "+IMPORT_TABLE+" WHERE workspace_id=? AND project_id=? AND created_by=? AND idem_key=?",
                this::rawImport,ws,p,actor,key);
            if(!prior.isEmpty()){
                RawImport i=one(prior);
                Corpus result=proveImport(ws,p,i,true);
                if(!previewId.equals(i.preview())||!hash.equals(i.hash())||!request.equals(i.request()))throw error(IDEMPOTENCY_CONFLICT);
                return result;
            }
            RawPreview raw=findPreview(ws,p,actor,previewId,false);
            Proven proved=provePreview(raw,false);
            if(!hash.equals(raw.hash()))throw error(SERP_CORPUS_PREVIEW_MISMATCH);
            requireCurrent(ws,p,raw.cfg());
            Instant before=now();
            if(before.isBefore(raw.created()))throw bad();
            if(!before.isBefore(raw.expiry()))throw error(SERP_CORPUS_PREVIEW_EXPIRED);
            UUID id=UUID.randomUUID();
            if(id.equals(previewId))throw bad();
            // SQL guard independently reproofs frozen original members, duplicate/used/quota under same lock.
            RawImport inserted=one(db.query("INSERT INTO "+IMPORT_TABLE+
                "(workspace_id,project_id,id,preview_id,config_version_id,catalog_version,created_by,created_at,status,idem_key,request_sha256,confirm_corpus,source_set_sha256,core_sha256,normalized_sha256,preview_hash) "+
                "VALUES(?,?,?,?,?,?,?,clock_timestamp(),'COMMITTED',?,?,true,?,?,?,?) RETURNING *",
                this::rawImport,ws,p,id,previewId,raw.cfg(),raw.cat(),actor,key,request,raw.set(),raw.core(),raw.normalized(),raw.hash()));
            if(!id.equals(inserted.id())||!key.equals(inserted.key())||!request.equals(inserted.request())||inserted.created().isBefore(before))throw bad();
            validateImport(inserted,raw,now());
            return corpus(inserted,proved.receipt());
        });
    }
    Preview getPreview(UUID ws,UUID p,String actor,UUID id){return in(ws,()->{
        member(ws,p,actor,true);return provePreview(findPreview(ws,p,actor,id,false),true).dto();
    });}
    Corpus getCorpus(UUID ws,UUID p,String actor,UUID id){return in(ws,()->{
        member(ws,p,actor,false);return proveImport(ws,p,findImport(ws,p,id),true);
    });}
    History history(UUID ws,UUID p,String actor,UUID cursor){return in(ws,()->{
        member(ws,p,actor,false);
        String query="SELECT id,created_at FROM "+IMPORT_TABLE+" WHERE workspace_id=? AND project_id=?";
        List<PageKey> candidates;
        if(cursor==null)candidates=db.query(query+" ORDER BY created_at DESC,id DESC LIMIT 2",this::pageKey,ws,p);
        else{
            var anchor=db.query(query+" AND id=?",this::pageKey,ws,p,cursor);
            if(anchor.isEmpty())throw error(SERP_CORPUS_NOT_FOUND);
            PageKey a=one(anchor);
            candidates=db.query(query+" AND (created_at,id)<(?,?) ORDER BY created_at DESC,id DESC LIMIT 2",
                this::pageKey,ws,p,a.created().atOffset(ZoneOffset.UTC),a.id());
        }
        if(candidates.isEmpty())return new History(List.of(),null);
        UUID id=candidates.getFirst().id();
        Corpus result=proveImport(ws,p,findImport(ws,p,id),true);
        return new History(List.of(result),candidates.size()>1?id:null);
    });}

    private SerpCorpusReceipt derive(UUID ws,UUID p,UUID cfg,String cat,UUID preview,List<Selection> selected,Instant asOf,boolean historical){
        try{
            String origin=origin(ws,p,cfg,historical);
            var originals=readOriginals(ws,p,cfg,cat,selected,asOf);
            return SerpCorpusReceipt.derive(ws,p,cfg,cat,origin,preview,selected,originals,asOf);
        }catch(SerpCorpusReceipt.Problem e){
            if(historical)throw bad();
            throw switch(e.reason()){
                case SOURCE_UNAVAILABLE->error(SERP_CORPUS_SOURCE_UNAVAILABLE);
                case SOURCE_DIGEST_MISMATCH->error(SERP_CORPUS_SOURCE_DIGEST_MISMATCH);
                case CONTEXT_MISMATCH->error(SERP_CORPUS_CONTEXT_MISMATCH);
                case DUPLICATE_QUERY->error(SERP_CORPUS_DUPLICATE_QUERY);case INTEGRITY->bad();
            };
        }catch(SerpCorpusProblem e){if(historical)throw bad();throw e;}
        catch(DataAccessException e){throw e;}
        catch(RuntimeException e){throw bad();}
    }
    private List<Original> readOriginals(UUID ws,UUID p,UUID cfg,String cat,List<Selection> selected,Instant asOf){
        String where=" WHERE i.workspace_id=? AND i.project_id=? AND i.config_version_id=? AND i.catalog_version=?"+
            " AND i.status='COMMITTED' AND i.id IN ("+String.join(",",Collections.nCopies(selected.size(),"?"))+")";
        var args=new ArrayList<Object>(List.of(ws,p,cfg,cat));selected.forEach(s->args.add(s.importId()));
        Object[] parameters=args.toArray();
        // Separate queries ensure the expensive original receipt decode/proof can never execute before the cap.
        if(count("SELECT count(*)::int FROM s3o_serp_advanced_import i"+where,parameters)!=selected.size())
            throw error(SERP_CORPUS_SOURCE_UNAVAILABLE);
        Bound cap=db.queryForObject("SELECT count(*)::int,COALESCE(sum(octet_length(p.receipt::text)),0)::bigint"+
            ORIGINAL_JOIN+where,(r,n)->new Bound(r.getInt(1),r.getLong(2)),parameters);
        if(cap==null||cap.rows()!=selected.size())throw bad();
        if(cap.bytes()>SerpCorpusReceipt.MAX_SOURCE_BYTES)throw error(SERP_CORPUS_SOURCE_LIMIT);
        String site=site(ws,p,cfg);
        var rows=db.query("SELECT "+SOURCE_FIELDS+ORIGINAL_JOIN+where,(r,n)->readOriginal(r,ws,p,cfg,cat,site,asOf),parameters);
        if(rows.size()!=selected.size())throw bad();
        return rows;
    }
    private Original readOriginal(ResultSet r,UUID ws,UUID p,UUID cfg,String cat,String site,Instant asOf)throws SQLException{
        try{
            UUID preview=uuid(r,"id"),id=uuid(r,"iid");
            String actor=r.getString("created_by"),hash=r.getString("preview_hash"),key=r.getString("idem_key");
            Instant created=instant(r,"created_at"),expiry=instant(r,"expires_at"),imported=instant(r,"icreated");
            time(created);time(expiry);time(imported);
            if(!ws.equals(uuid(r,"workspace_id"))||!ws.equals(uuid(r,"iw"))||!p.equals(uuid(r,"project_id"))||!p.equals(uuid(r,"ip"))
                ||!cfg.equals(uuid(r,"config_version_id"))||!cfg.equals(uuid(r,"icfg"))||!cat.equals(r.getString("catalog_version"))
                ||!cat.equals(r.getString("icat"))||!CATALOG.equals(cat)||preview==null||id==null||id.equals(preview)
                ||!preview.equals(uuid(r,"ipre"))||actor==null||!actor.equals(r.getString("iactor"))
                ||!hash.equals(r.getString("ihash"))||!key.matches("[A-Za-z0-9._:-]{16,128}")
                ||!r.getBoolean("already_held_native_report")||!r.getBoolean("authorized_project_scope")||
                !r.getBoolean("no_personal_secrets_or_restricted_data")||!r.getBoolean("acknowledge_unverified_and_no_coverage")
                ||!r.getBoolean("confirm_import")||!"COMMITTED".equals(r.getString("status"))
                ||!expiry.equals(created.plus(Duration.ofMinutes(15)))||imported.isBefore(created)
                ||!imported.isBefore(expiry)||imported.isAfter(asOf)
                ||!SerpAdvancedReportParser.confirmHash(ws,p,actor,key,preview,hash).equals(r.getString("request_sha256")))throw bad();
            var receipt=SerpAdvancedReportParser.decodeReceipt(tree(r.getString("receipt_text")));
            if(!preview.equals(receipt.receiptId())||!ws.equals(receipt.workspaceId())||!p.equals(receipt.projectId())
                ||!cfg.equals(receipt.configVersionId())||!cat.equals(receipt.catalogVersionId())
                ||!SerpAdvancedReportParser.shaUtf8(SerpAdvancedReportParser.expectedOrigin(site)).equals(receipt.expectedOriginSha256())
                ||Instant.parse(receipt.parsedAt()).isAfter(created)||Instant.parse(receipt.observedAt()).isAfter(created)
                ||!SerpAdvancedReportParser.previewHash(receipt,actor,created,expiry).equals(hash)
                ||!keysMatch(r,receipt))throw bad();
            return new Original(id,imported,receipt);
        }catch(RuntimeException e){throw bad();}
    }
    private static boolean keysMatch(ResultSet r,SerpAdvancedReportParser.Receipt receipt)throws SQLException{
        return receipt.fileSha256().equals(r.getString("file_sha256"))&&receipt.fileSha256().equals(r.getString("ifile"))
            &&receipt.nativeFileSha256().equals(r.getString("native_file_sha256"))&&receipt.nativeFileSha256().equals(r.getString("inative"))
            &&receipt.bindingSha256().equals(r.getString("binding_sha256"))&&receipt.bindingSha256().equals(r.getString("ibinding"))
            &&receipt.declarationSha256().equals(r.getString("declaration_sha256"))&&receipt.declarationSha256().equals(r.getString("ideclaration"));
    }
    private Proven provePreview(RawPreview row,boolean sqlProof){
        Instant dbTime=now();
        if(row.created().isAfter(dbTime))throw bad();
        List<Selection> selected=readSelected(row.selected());
        var expected=derive(row.workspace(),row.project(),row.cfg(),row.cat(),row.id(),selected,row.created(),true);
        validatePreview(row,expected,selected,dbTime);
        if(sqlProof&&!Boolean.TRUE.equals(db.queryForObject("SELECT s3x_serp_corpus_preview_proof(p) FROM "+PREVIEW_TABLE+
            " p WHERE workspace_id=? AND project_id=? AND id=?",Boolean.class,row.workspace(),row.project(),row.id())))throw bad();
        return new Proven(row,expected);
    }
    /** Scoped internal proof for the stored evaluator. Caller already checks the member/OWNER and
     * holds its existing transaction and current-workspace binding. This path never opens another
     * transaction or changes the GUC and never substitutes the SQL-projected receipt for Java proof. */
    Corpus proveForStoredPlan(UUID ws,UUID p,UUID cfg,String catalog,UUID id,Instant planAt,boolean strictCurrent){
        try{
            if(!TransactionSynchronizationManager.isActualTransactionActive()||ws==null||p==null||cfg==null||id==null||
                !ws.toString().equals(db.queryForObject("SELECT current_setting('adops.workspace_id',true)",String.class))||
                !CATALOG.equals(catalog)||planAt==null||planAt.isAfter(now()))throw bad();
            if(strictCurrent)requireCurrent(ws,p,cfg);
            RawImport row=findImport(ws,p,id);
            if(!cfg.equals(row.cfg())||!catalog.equals(row.cat())){
                if(strictCurrent)throw error(SERP_CORPUS_SOURCE_UNAVAILABLE);
                throw bad();
            }
            if(row.created().isAfter(planAt)||!id.equals(row.id()))throw bad();
            return proveImport(ws,p,row,false);
        }catch(SerpCorpusProblem e){
            if(strictCurrent&&(e.code()==SERP_CORPUS_NOT_FOUND||e.code()==SERP_CORPUS_SOURCE_UNAVAILABLE))
                throw new StoredImportRepository.Problem(409,"SOURCE_IMPORT_UNAVAILABLE");
            if(strictCurrent&&e.code()==SERP_CORPUS_CONFIG_STALE)throw new StoredImportRepository.Problem(409,"CONFIG_STALE");
            throw new StoredImportRepository.Problem(500,"INVALID_STORED_SOURCE");
        }catch(DataAccessException e){throw e;}
        catch(RuntimeException e){throw new StoredImportRepository.Problem(500,"INVALID_STORED_SOURCE");}
    }

    private Corpus proveImport(UUID ws,UUID p,RawImport row,boolean sqlProof){
        if(!ws.equals(row.workspace())||!p.equals(row.project()))throw bad();
        RawPreview raw=findPreview(ws,p,row.actor(),row.preview(),true);
        Proven proved=provePreview(raw,false);
        validateImport(row,raw,now());
        if(sqlProof&&!Boolean.TRUE.equals(db.queryForObject("SELECT s3x_serp_corpus_import_proof(p,i) FROM "+IMPORT_TABLE+" i JOIN "+PREVIEW_TABLE+
            " p ON (i.workspace_id,i.project_id,i.preview_id)=(p.workspace_id,p.project_id,p.id) WHERE i.workspace_id=? AND i.project_id=? AND i.id=?",
            Boolean.class,ws,p,row.id())))throw bad();
        return corpus(row,proved.receipt());
    }
    private void validatePreview(RawPreview row,SerpCorpusReceipt expected,List<Selection> selected,Instant dbTime){
        try{
            String created=time(row.created()),expiry=time(row.expiry());
            if(!expected.workspaceId().equals(row.workspace())||!expected.projectId().equals(row.project())||
                !expected.configVersionId().equals(row.cfg())||!expected.catalogVersionId().equals(row.cat())||
                !expected.receiptId().equals(row.id())||row.actor()==null||row.created().isAfter(dbTime)||
                !row.expiry().equals(row.created().plus(Duration.ofMinutes(15)))||!row.aggregate()||!row.declared()||!row.acknowledge()||
                !tree(row.selected()).equals(tree(write(selected)))||!tree(row.receipt()).equals(tree(write(expected)))||
                !expected.sourceSetSha256().equals(row.set())||!expected.coreSha256().equals(row.core())||
                !expected.normalizedSha256().equals(row.normalized())||
                !expected.previewHash(row.actor(),Instant.parse(created),Instant.parse(expiry)).equals(row.hash()))throw bad();
        }catch(RuntimeException e){throw bad();}
    }
    private static void validateImport(RawImport row,RawPreview pr,Instant dbTime){
        try{
            time(row.created());
            if(!pr.workspace().equals(row.workspace())||!pr.project().equals(row.project())||!pr.id().equals(row.preview())||
                !pr.cfg().equals(row.cfg())||!pr.cat().equals(row.cat())||!pr.actor().equals(row.actor())||
                !pr.set().equals(row.set())||!pr.core().equals(row.core())||!pr.normalized().equals(row.normalized())||
                !pr.hash().equals(row.hash())||row.id()==null||row.id().equals(pr.id())||!row.confirm()||!"COMMITTED".equals(row.status())||
                !row.key().matches("[A-Za-z0-9._:-]{16,128}")||row.created().isBefore(pr.created())||!row.created().isBefore(pr.expiry())||
                row.created().isAfter(dbTime)||!SerpCorpusReceipt.requestHash(row.workspace(),row.project(),row.actor(),row.key(),row.preview(),row.hash()).equals(row.request()))throw bad();
        }catch(RuntimeException e){throw bad();}
    }
    private static Corpus corpus(RawImport i,SerpCorpusReceipt receipt){
        return new Corpus(i.id(),i.preview(),i.hash(),i.project(),i.cfg(),i.cat(),time(i.created()),"COMMITTED",receipt);
    }
    private List<Selection> readSelected(String jsonText){
        try{
            JsonNode n=tree(jsonText);
            if(!n.isArray()||n.size()<2||n.size()>SerpCorpusReceipt.MAX_MEMBERS)throw bad();
            List<Selection> out=new ArrayList<>();
            for(JsonNode item:n){
                if(!item.isObject()||item.size()!=2||!item.path("importId").isTextual()||!item.path("normalizedSha256").isTextual())throw bad();
                String raw=item.path("importId").textValue();UUID id=UUID.fromString(raw);
                if(!id.toString().equals(raw))throw bad();
                out.add(new Selection(id,item.path("normalizedSha256").textValue()));
            }
            List<Selection> canonical=canonical(out,true);
            if(!out.equals(canonical)||!n.equals(tree(write(canonical))))throw bad();
            return canonical;
        }catch(RuntimeException e){throw bad();}
    }
    private static List<Selection> canonical(List<Selection> picked,boolean historical){
        try{return SerpCorpusReceipt.canonicalSelection(picked);}
        catch(RuntimeException e){throw historical?bad():error(INVALID_SERP_CORPUS_FORMAT);}
    }

    private RawPreview findPreview(UUID ws,UUID p,String actor,UUID id,boolean bound){
        var rows=db.query("SELECT * FROM "+PREVIEW_TABLE+" WHERE workspace_id=? AND project_id=? AND created_by=? AND id=?",
            this::rawPreview,ws,p,actor,id);
        if(rows.isEmpty())throw bound?bad():error(SERP_CORPUS_PREVIEW_NOT_FOUND);
        return one(rows);
    }
    private RawImport findImport(UUID ws,UUID p,UUID id){
        var rows=db.query("SELECT * FROM "+IMPORT_TABLE+" WHERE workspace_id=? AND project_id=? AND id=?",this::rawImport,ws,p,id);
        if(rows.isEmpty())throw error(SERP_CORPUS_NOT_FOUND);
        return one(rows);
    }
    private RawPreview rawPreview(ResultSet r,int n)throws SQLException{
        return new RawPreview(uuid(r,"workspace_id"),uuid(r,"project_id"),uuid(r,"id"),uuid(r,"config_version_id"),r.getString("catalog_version"),
            r.getString("created_by"),instant(r,"created_at"),instant(r,"expires_at"),r.getString("receipt"),r.getString("selected_sources"),
            r.getString("source_set_sha256"),r.getString("core_sha256"),r.getString("normalized_sha256"),r.getString("preview_hash"),
            r.getBoolean("confirm_authorized_aggregation"),r.getBoolean("confirm_declared_selected_core"),r.getBoolean("acknowledge_unverified_and_no_coverage"));
    }
    private RawImport rawImport(ResultSet r,int n)throws SQLException{
        return new RawImport(uuid(r,"workspace_id"),uuid(r,"project_id"),uuid(r,"id"),uuid(r,"preview_id"),uuid(r,"config_version_id"),
            r.getString("catalog_version"),r.getString("created_by"),instant(r,"created_at"),r.getString("status"),r.getString("idem_key"),
            r.getString("request_sha256"),r.getBoolean("confirm_corpus"),r.getString("source_set_sha256"),r.getString("core_sha256"),
            r.getString("normalized_sha256"),r.getString("preview_hash"));
    }
    private PageKey pageKey(ResultSet r,int n)throws SQLException{return new PageKey(uuid(r,"id"),instant(r,"created_at"));}
    private static UUID uuid(ResultSet r,String name)throws SQLException{return r.getObject(name,UUID.class);}
    private static Instant instant(ResultSet r,String name)throws SQLException{
        try{Instant i=r.getObject(name,OffsetDateTime.class).toInstant();time(i);return i;}
        catch(RuntimeException e){throw bad();}
    }
    private static String time(Instant i){try{return SerpCorpusReceipt.time(i);}catch(RuntimeException e){throw bad();}}
    private String write(Object o){try{return json.writeValueAsString(o);}catch(Exception e){throw bad();}}
    private JsonNode tree(String s){try{JsonNode n=json.readTree(s);if(n==null)throw bad();return n;}catch(Exception e){throw bad();}}
    private void lock(UUID ws,UUID p,String actor){member(ws,p,actor,true);db.queryForObject("SELECT s2_lock_project(?,?,?,true)",Object.class,ws,p,actor);}
    private void member(UUID ws,UUID p,String actor,boolean owner){
        var roles=actor==null?List.<String>of():db.queryForList("SELECT role FROM s1_member WHERE workspace_id=? AND principal=?",String.class,ws,actor);
        if(roles.size()!=1||count("SELECT count(*)::int FROM s1_project WHERE workspace_id=? AND id=?",ws,p)!=1)throw error(PROJECT_NOT_FOUND);
        if(owner&&!"OWNER".equals(roles.getFirst()))throw error(WORKSPACE_ACCESS_DENIED);
    }
    private void requireCurrent(UUID ws,UUID p,UUID cfg){
        UUID current=db.queryForObject("SELECT current_config_id FROM s1_project WHERE workspace_id=? AND id=?",UUID.class,ws,p);
        if(cfg==null||!cfg.equals(current)||count("SELECT count(*)::int FROM catalog_version WHERE version=?",CATALOG)!=1)throw error(SERP_CORPUS_CONFIG_STALE);
    }
    private String site(UUID ws,UUID p,UUID cfg){
        var values=db.query("SELECT payload->>'siteUrl' FROM s1_config WHERE workspace_id=? AND project_id=? AND id=?",
            (r,n)->r.getString(1),ws,p,cfg);
        return one(values);
    }
    private String origin(UUID ws,UUID p,UUID cfg,boolean historical){
        try{
            String javaHash=SerpAdvancedReportParser.shaUtf8(SerpAdvancedReportParser.expectedOrigin(site(ws,p,cfg)));
            String sql=db.queryForObject("SELECT s3o_serp_advanced_origin_sha(?,?,?)",String.class,ws,p,cfg);
            if(!javaHash.equals(sql))throw bad();
            return javaHash;
        }catch(DataAccessException e){throw e;}
        catch(SerpCorpusProblem e){throw e;}
        catch(RuntimeException e){throw historical?bad():error(INVALID_SERP_CORPUS_SCOPE);}
    }
    private Instant now(){try{Instant i=db.queryForObject("SELECT clock_timestamp()",OffsetDateTime.class).toInstant();time(i);return i;}
        catch(DataAccessException e){throw e;}catch(RuntimeException e){throw bad();}}
    private int count(String sql,Object...args){return Objects.requireNonNull(db.queryForObject(sql,Integer.class,args));}
    private <T>T in(UUID ws,Supplier<T> operation){
        Objects.requireNonNull(ws);
        if(TransactionSynchronizationManager.isActualTransactionActive())throw new IllegalStateException("SERP corpus requires its own transaction");
        try{return tx.execute(s->{db.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws.toString());return operation.get();});}
        catch(DataAccessException e){throw mapped(e);}
        catch(org.springframework.transaction.TransactionException e){throw error(SERVICE_UNAVAILABLE);}
    }
    private static <T>T one(List<T> values){if(values.size()!=1||values.getFirst()==null)throw bad();return values.getFirst();}
    private static SerpCorpusProblem error(SerpCorpusProblem.Code c){return new SerpCorpusProblem(c);}
    private static SerpCorpusProblem bad(){return error(INVALID_STORED_SERP_CORPUS);}
    private static SerpCorpusProblem mapped(DataAccessException e){
        String state=e.getMostSpecificCause() instanceof SQLException sql?Objects.toString(sql.getSQLState(),""):"";
        return error(switch(state){
            case "P71A0"->SERP_CORPUS_CONFIG_STALE;case "P71A1"->SERP_CORPUS_PREVIEW_LIMIT;case "P71A2"->SERP_CORPUS_PREVIEW_RATE_LIMIT;
            case "P71A3"->INVALID_SERP_CORPUS_SCOPE;case "P71A4"->SERP_CORPUS_PREVIEW_MISMATCH;case "P71A5"->SERP_CORPUS_PREVIEW_EXPIRED;
            case "P71A6"->SERP_CORPUS_PREVIEW_USED;case "P71A7"->SERP_CORPUS_DUPLICATE_SET;case "P71A8"->SERP_CORPUS_IMPORT_LIMIT;
            case "P71A9"->IDEMPOTENCY_CONFLICT;case "P71AA"->SERP_CORPUS_PREVIEW_NOT_FOUND;case "P71AB"->SERP_CORPUS_SOURCE_UNAVAILABLE;
            case "P71AC"->SERP_CORPUS_SOURCE_DIGEST_MISMATCH;case "P71AD"->SERP_CORPUS_CONTEXT_MISMATCH;case "P71AE"->SERP_CORPUS_DUPLICATE_QUERY;
            case "P71AF"->SERP_CORPUS_SOURCE_LIMIT;case "XX000","23502","23503","23505","23514","22000","22P02"->INVALID_STORED_SERP_CORPUS;
            default->SERVICE_UNAVAILABLE;
        });
    }
}
