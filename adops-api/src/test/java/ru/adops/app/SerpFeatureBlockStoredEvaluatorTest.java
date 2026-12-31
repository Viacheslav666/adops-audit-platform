package ru.adops.app;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.junit.jupiter.api.Test;
import ru.adops.app.connector.serp.SerpAdvancedReportParser;
import ru.adops.app.connector.serp.SerpAdvancedReportParser.*;
import ru.adops.app.connector.serp.SerpAdvancedReportParserTest;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.SerpAdvancedStoredEvaluator.*;

/** Feature-block tests with actual verified synthetic V045 masked bytes, not provider acquisitions. */
class SerpFeatureBlockStoredEvaluatorTest {
    private static final ObjectMapper J=new ObjectMapper();
    private static final UUID WS=SerpAdvancedReportParserTest.WS,PROJECT=SerpAdvancedReportParserTest.PROJECT,CONFIG=SerpAdvancedReportParserTest.CONFIG,
        PREVIEW=SerpAdvancedReportParserTest.RECEIPT_ID,IMPORT=new UUID(0,5);
    private static final Instant PARSED=SerpAdvancedReportParserTest.PARSED,PREVIEW_AT=PARSED.plusSeconds(5),IMPORTED=PREVIEW_AT.plusSeconds(60),PLAN=Instant.parse("2026-01-31T00:00:00Z");
    private static final String ORIGIN="https://example.com",ORIGIN_HASH=SerpAdvancedReportParser.shaUtf8(ORIGIN),HOST_HASH=SerpAdvancedReportParser.shaUtf8("example.com"),A="a".repeat(64),B="b".repeat(64);
    private static final SerpAdvancedReportParser.Binding BINDING=new SerpAdvancedReportParser.Binding(WS,PROJECT,CONFIG,SerpAdvancedReportParser.CATALOG,ORIGIN);
    private static ObjectNode fixture()throws Exception{return (ObjectNode)J.readTree(SerpAdvancedReportParserTest.fixtureBytes());}
    private static Context context(Instant planAt,int maxAge){return new Context(WS,PROJECT,CONFIG,SerpAdvancedReportParser.CATALOG,IMPORT,planAt,maxAge,ORIGIN_HASH,HOST_HASH);}
    private static Receipt receipt(ObjectNode raw)throws Exception{return SerpAdvancedReportParser.parse(BINDING,PREVIEW,PARSED,J.writeValueAsBytes(raw));}
    private static String stamp(Instant at){return SerpAdvancedReportParser.timestamp(at);}
    private static ObjectNode envelope(Receipt r,Context c){
        ObjectNode env=J.createObjectNode();ObjectNode s=env.putObject("source");
        s.put("source",SOURCE);s.put("importId",c.importId().toString());s.put("configVersionId",c.configVersionId().toString());
        s.put("sourceVersion",r.sourceVersion());s.put("normalizerRevision",r.normalizerRevision());s.put("bindingRevision",r.bindingRevision());
        s.put("normalizedSha256",r.normalizedSha256());s.put("importedAt",stamp(IMPORTED));s.put("observationAt",stamp(Instant.parse(r.observedAt())));s.put("ageBasis",AGE_BASIS);
        s.put("freshness",Instant.parse(r.observedAt()).isBefore(c.threshold())?"STALE":"FRESH");s.put("sourceTrust",r.sourceTrust());s.put("declaredProjectHostSha256",HOST_HASH);
        s.set("receipt",SerpAdvancedReportParser.summary(r));env.set("receipt",J.valueToTree(r));
        ObjectNode proof=env.putObject("proof");proof.put("previewId",r.receiptId().toString());proof.put("previewCreatedAt",stamp(PREVIEW_AT));proof.put("previewExpiresAt",stamp(PREVIEW_AT.plusSeconds(900)));
        String hash=SerpAdvancedReportParser.previewHash(r,"owner-é",PREVIEW_AT,PREVIEW_AT.plusSeconds(900));
        proof.put("previewHash",hash);proof.put("importCreatedAt",stamp(IMPORTED));proof.put("requestSha256",SerpAdvancedReportParser.confirmHash(WS,PROJECT,"owner-é","fixture-key-12345678",PREVIEW,hash));
        return env;
    }
    private static Verified verified(ObjectNode raw,Context c)throws Exception{return SerpAdvancedStoredReceiptDecoder.decode(c,envelope(receipt(raw),c));}
    private static Verified verified(ObjectNode raw)throws Exception{return verified(raw,context(PLAN,90));}

    private static StoredImportRepository.SourceData data(Verified v){
        return new StoredImportRepository.SourceData(StoredImportRepository.serpAdvancedSnapshot(v.snapshot()),null,WS,null,null,null,null,null,v);
    }
    private static StoredImportRepository.Plan plan(Verified v,List<String> rules,String revision){
        var source=StoredImportRepository.serpAdvancedSnapshot(v.snapshot());
        var admitted=StoredImportEvaluator.REVISION_V33.equals(revision)?StoredImportEvaluator.featurePlanSupported(rules,List.of(source)):StoredImportEvaluator.serpPlanSupported(revision,rules,List.of(source));
        return new StoredImportRepository.Plan(UUID.randomUUID(),PROJECT,CONFIG,SerpAdvancedReportParser.CATALOG,A,v.context().planAt(),v.context().planAt().plusSeconds(900),
            rules,List.of(source),v.context().maxAgeDays(),List.of(),rules.stream().filter(admitted::contains).toList(),rules.stream().filter(x->!admitted.contains(x)).toList(),revision);
    }
    private static StoredImportRepository.Outcome feature(Verified v){
        return new StoredImportEvaluator().evaluate(plan(v,List.of("N-04"),StoredImportEvaluator.REVISION_V33),List.of(data(v))).getFirst();
    }
    private static ObjectNode item(ObjectNode root,int index){return (ObjectNode)root.get("items").get(index);}
    private static ObjectNode unavailable(){return J.createObjectNode().put("state","UNAVAILABLE").putNull("urlSha256").putNull("hostSha256");}
    private static ObjectNode usable(){return J.createObjectNode().put("state","USABLE").put("urlSha256",A).put("hostSha256",HOST_HASH);}
    private static final List<String> MISSING=List.of("APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE","CONTENT_TYPE_CLASSIFICATION",
        "INDEPENDENT_NATIVE_SERP_VERIFICATION","LOCAL_PACK_OBSERVATIONS","MANUAL_AMBIGUOUS_INTENT_REVIEW","REPRESENTATIVE_SERP_COVERAGE",
        "TARGET_PAGE_CONTENT_EVIDENCE","VERIFIED_QUERY_INTENT_MATCH");
    private static void outcome(StoredImportRepository.Outcome row,String reason,String extra,int count){
        assertEquals("N-04",row.ruleId());assertEquals("COMPLETED",row.status());assertEquals(count==0?"NO_DATA":"PARTIAL",row.verdict());assertFalse(row.complete());
        assertEquals(List.of(reason),row.reasonCodes());var expected=new TreeSet<>(MISSING);if(extra!=null)expected.add(extra);assertEquals(List.copyOf(expected),row.missingSources());
        assertEquals(count,row.matchedEvidenceCount());assertEquals(count,row.evidence().size());assertEquals(0,row.omittedEvidenceCount());
        assertNull(row.serpOutcome());assertNull(row.witnessGroups());assertNull(row.jointWitnessGroups());assertNull(row.canonryOutcome());assertNull(row.browserOutcome());
        assertTrue(row.evidence().stream().allMatch(x->"SERP_FEATURE_BLOCK".equals(x.kind())&&SOURCE.equals(x.source())&&IMPORT.equals(x.importId())));
    }
    private static List<Integer> ordinals(StoredImportRepository.Outcome o){return o.evidence().stream().map(StoredImportRepository.EvidenceRef::ordinal).toList();}
    @Test void sparseOriginalItemsNotLegacyFlatIndexOrSummaryInference()throws Exception{
        var raw=fixture();var snippet=item(raw,1).deepCopy();snippet.put("itemOrdinal",500).set("url",unavailable());((ArrayNode)raw.path("items")).add(snippet);
        raw.put("nativeItemsCount",500);
        var v=verified(raw);var rows=SerpFeatureBlockStoredEvaluator.derive(v);
        assertEquals(List.of(new SerpFeatureBlockStoredEvaluator.FeatureBlock(3,"FEATURED_SNIPPET",v.receipt().observedAt()),
            new SerpFeatureBlockStoredEvaluator.FeatureBlock(4,"PEOPLE_ALSO_ASK",v.receipt().observedAt()),
            new SerpFeatureBlockStoredEvaluator.FeatureBlock(500,"FEATURED_SNIPPET",v.receipt().observedAt())),rows);
        assertEquals(9,v.rows().size());
        for(var row:rows){assertEquals(row,SerpFeatureBlockStoredEvaluator.evidence(v,row.itemOrdinal()));assertEquals(row,SerpFeatureBlockStoredEvaluator.parseBlock(J.valueToTree(row)));}
        for(int ordinal:List.of(0,1,2,5,6,7,8,499,501))assertThrows(IllegalArgumentException.class,()->SerpFeatureBlockStoredEvaluator.evidence(v,ordinal));
        var result=feature(v);outcome(result,"RETAINED_SERP_TOP_LEVEL_FEATURE_BLOCKS",null,3);assertEquals(List.of(3,4,500),ordinals(result));
        assertEquals("NO_DATA",evaluate("N-44",v).verdict());assertEquals("PARTIAL",evaluate("N-45",v).verdict());
        var before=raw.deepCopy();item(before,1).set("url",usable());var old=verified(before);
        var requested=List.of("N-04","N-44","N-45","N-46","S-12");var mixedPlan=plan(old,requested,StoredImportEvaluator.REVISION_V33);
        var mixed=new StoredImportEvaluator().evaluate(mixedPlan,List.of(data(old)));assertEquals(result, mixed.getFirst());
        var legacyPlan=plan(old,requested.subList(1,requested.size()),StoredImportEvaluator.REVISION_V15);
        assertEquals(new StoredImportEvaluator().evaluate(legacyPlan,List.of(data(old))),mixed.subList(1,mixed.size()));
        // V15 did not support N-04; its nonempty legacy residual requires a selected
        // legacy source even though that archived rule itself stays unsupported.
        assertThrows(IllegalArgumentException.class,()->plan(old,requested,StoredImportEvaluator.REVISION_V15));
        UUID legacyId=new UUID(0,6);
        var legacySource=new StoredImportRepository.SourceSnapshot("ELMO",legacyId,CONFIG,"v0.8.2","elmo-run-v2-relative-sha",A,B,
            old.context().planAt().minusSeconds(1),old.context().planAt().minusSeconds(60),"ELMO_RUN","FRESH");
        var legacyReceipt=J.createObjectNode().put("projectId",PROJECT.toString()).put("runId",legacyId.toString())
            .put("sourceVersion","v0.8.2").put("revision","elmo-run-v2-relative-sha");
        legacyReceipt.putObject("observation");
        var legacyData=new StoredImportRepository.SourceData(legacySource,legacyReceipt,WS);
        var historicalSources=List.of(legacySource,StoredImportRepository.serpAdvancedSnapshot(old.snapshot()));
        var admitted=StoredImportEvaluator.serpPlanSupported(StoredImportEvaluator.REVISION_V15,requested,historicalSources);
        var historic=new StoredImportRepository.Plan(UUID.randomUUID(),PROJECT,CONFIG,SerpAdvancedReportParser.CATALOG,A,
            old.context().planAt(),old.context().planAt().plusSeconds(900),requested,historicalSources,old.context().maxAgeDays(),List.of(),
            requested.stream().filter(admitted::contains).toList(),requested.stream().filter(x->!admitted.contains(x)).toList(),StoredImportEvaluator.REVISION_V15);
        assertEquals(requested.subList(1,requested.size()),historic.supportedRuleIds());assertEquals(List.of("N-04"),historic.unsupportedRuleIds());
        var historical=new StoredImportEvaluator().evaluate(historic,List.of(legacyData,data(old)));
        assertEquals("SKIPPED",historical.getFirst().status());assertEquals(List.of("RULE_UNSUPPORTED"),historical.getFirst().reasonCodes());
        assertEquals(mixed.subList(1,mixed.size()),historical.subList(1,historical.size()));
        assertFalse(StoredImportRepository.SUPPORTED_V32.contains("N-04"));assertTrue(StoredImportRepository.SUPPORTED_V33.contains("N-04"));
        for(int rev=1;rev<=32;rev++)assertFalse(StoredImportEvaluator.featureRule("stored-import-evaluator-v"+rev,"N-04"));
        assertTrue(StoredImportEvaluator.featureRule(StoredImportEvaluator.REVISION_V33,"N-04"));assertTrue(StoredImportEvaluator.featureRule(StoredImportEvaluator.REVISION_V34,"N-04"));assertTrue(StoredImportEvaluator.featureRule("stored-import-evaluator-v35","N-04"));assertFalse(StoredImportEvaluator.featureRule("stored-import-evaluator-v38","N-04"));
    }
    @Test void actualHundredBlocksAndSinglePositiveEvenWithoutLegacyChildOrUsableUrl()throws Exception{
        var raw=fixture();var a=item(raw,1).deepCopy();a.set("url",unavailable());var b=item(raw,2).deepCopy();var details=(ObjectNode)b.get("details");
        details.put("questionsState","NOT_AVAILABLE").put("otherChildCount",0).putArray("questions");
        var items=raw.putArray("items");raw.put("nativeItemsCount",106);
        for(int i=1;i<=100;i++){var n=(i%2==0?b:a).deepCopy();n.put("itemOrdinal",i+(i-1)/17);items.add(n);}
        var v=verified(raw);var result=feature(v);outcome(result,"RETAINED_SERP_TOP_LEVEL_FEATURE_BLOCKS",null,100);
        assertEquals(50,SerpFeatureBlockStoredEvaluator.derive(v).stream().filter(x->"FEATURED_SNIPPET".equals(x.blockType())).count());
        assertEquals(50,SerpFeatureBlockStoredEvaluator.derive(v).stream().filter(x->"PEOPLE_ALSO_ASK".equals(x.blockType())).count());
        assertEquals("NO_DATA",evaluate("N-44",v).verdict());assertEquals("NO_DATA",evaluate("N-45",v).verdict());
        var one=raw.deepCopy();one.putArray("items").add(a.deepCopy().put("itemOrdinal",106));
        outcome(feature(verified(one)),"RETAINED_SERP_TOP_LEVEL_FEATURE_BLOCKS",null,1);
        var duplicate=raw.deepCopy();((ObjectNode)duplicate.path("items").get(1)).put("itemOrdinal",1);
        assertThrows(IllegalArgumentException.class,()->verified(duplicate));
    }
    @Test void exactMicroFreshnessCorrectionPrecedenceEmptyNativeAndVerifiedProofRejection()throws Exception{
        var raw=fixture();var stale=verified(raw,context(PLAN.plusNanos(1000),90));
        outcome(feature(stale),"FRESH_COMPATIBLE_SERP_REPORT_REQUIRED","FRESH_COMPATIBLE_SERP_REPORT",0);
        assertTrue(SerpFeatureBlockStoredEvaluator.derive(stale).isEmpty());assertThrows(IllegalArgumentException.class,()->SerpFeatureBlockStoredEvaluator.evidence(stale,3));
        for(String correction:List.of("SHOWING_RESULTS_FOR","DID_YOU_MEAN")){
            var correctedRaw=raw.deepCopy();correctedRaw.put("spellState","CORRECTION_REPORTED").put("correctionType",correction).put("correctedQuerySha256",A);
            item(correctedRaw,1).set("url",usable());var corrected=verified(correctedRaw);
            outcome(feature(corrected),"SERP_QUERY_CORRECTION_REPORTED","UNCORRECTED_REPORTED_QUERY_CONTEXT",0);
            assertTrue(SerpFeatureBlockStoredEvaluator.derive(corrected).isEmpty());assertThrows(IllegalArgumentException.class,()->SerpFeatureBlockStoredEvaluator.evidence(corrected,3));
            assertEquals("PARTIAL",evaluate("N-44",corrected).verdict());assertEquals("PARTIAL",evaluate("N-45",corrected).verdict());
            assertEquals("NO_DATA",evaluateV15("S-12",corrected).verdict());
            outcome(feature(verified(correctedRaw,context(PLAN.plusNanos(1000),90))),"FRESH_COMPATIBLE_SERP_REPORT_REQUIRED","FRESH_COMPATIBLE_SERP_REPORT",0);
        }
        var empty=raw.deepCopy();empty.put("nativeItemsState","NOT_AVAILABLE").put("nativeItemsCount",0).putArray("items");
        var listed=verified(empty);assertTrue(listed.receipt().typeSummary().stream().allMatch(TypeSummary::listed));outcome(feature(listed),"NO_RETAINED_SERP_FEATURE_BLOCK","RETAINED_SERP_FEATURE_BLOCKS",0);
        var onlyOrganic=raw.deepCopy();onlyOrganic.putArray("items").add(item(raw,0).deepCopy());
        outcome(feature(verified(onlyOrganic)),"NO_RETAINED_SERP_FEATURE_BLOCK","RETAINED_SERP_FEATURE_BLOCKS",0);
        var c=context(PLAN,90);var proof=envelope(receipt(raw),c);
        for(String field:List.of("featuredSnippetItems","paaItems")){
            var forged=proof.deepCopy();((ObjectNode)forged.at("/source/receipt/counts")).put(field,99);
            assertThrows(IllegalArgumentException.class,()->SerpAdvancedStoredReceiptDecoder.decode(c,forged));
        }
        var forged=proof.deepCopy();((ObjectNode)forged.path("receipt").path("items").get(1)).put("type","ORGANIC");
        assertThrows(IllegalArgumentException.class,()->SerpAdvancedStoredReceiptDecoder.decode(c,forged));
    }
    @Test void strictPublicBlockAndOutcomeStructureNoCoercionExtraOrSubstitution()throws Exception{
        var v=verified(fixture());var first=SerpFeatureBlockStoredEvaluator.derive(v).getFirst();ObjectNode base=J.valueToTree(first);
        for(String patch:List.of("{\"itemOrdinal\":0}","{\"itemOrdinal\":-0}","{\"itemOrdinal\":501}","{\"itemOrdinal\":3.0}","{\"itemOrdinal\":\"3\"}","{\"blockType\":\"ORGANIC\"}",
            "{\"blockType\":\"AI_OVERVIEW\"}","{\"blockType\":null}","{\"blockType\":\"local_pack\"}","{\"observedAt\":\"2026-01-01T00:00:00.000Z\"}",
            "{\"observedAt\":\"2026-01-01T01:00:00+01:00\"}","{\"rawUrl\":\"redacted\"}","{\"hash\":\"redacted\"}","{\"rankGroup\":1}","{\"flatOrdinal\":2}")){
            var bad=base.deepCopy();bad.setAll((ObjectNode)J.readTree(patch));assertThrows(IllegalArgumentException.class,()->SerpFeatureBlockStoredEvaluator.parseBlock(bad),patch);
        }
        for(String key:List.of("itemOrdinal","blockType","observedAt")){var bad=base.deepCopy();bad.remove(key);assertThrows(IllegalArgumentException.class,()->SerpFeatureBlockStoredEvaluator.parseBlock(bad));}
        var p=plan(v,List.of("N-04"),StoredImportEvaluator.REVISION_V33);var source=p.sources().getFirst();var genuine=feature(v);
        SerpFeatureBlockStoredEvaluator.validateResult(p,genuine,source);
        var r=genuine.evidence();var wrong=new StoredImportRepository.EvidenceRef(SOURCE,IMPORT,"SERP_ROW",r.getFirst().ordinal());
        var foreign=new StoredImportRepository.EvidenceRef(SOURCE,UUID.randomUUID(),"SERP_FEATURE_BLOCK",r.getFirst().ordinal());
        for(var refs:List.of(List.of(r.getLast(),r.getFirst()),List.of(r.getFirst(),r.getFirst()),List.of(wrong,r.getLast()),List.of(foreign,r.getLast()),List.of(r.getFirst()))){
            var bad=new StoredImportRepository.Outcome("N-04","COMPLETED","PARTIAL",false,genuine.reasonCodes(),genuine.missingSources(),refs,2,0);
            assertThrows(IllegalArgumentException.class,()->SerpFeatureBlockStoredEvaluator.validateResult(p,bad,source));
        }
        for(String verdict:List.of("PASS","FAIL","NO_DATA")){
            var bad=new StoredImportRepository.Outcome("N-04","COMPLETED",verdict,false,genuine.reasonCodes(),genuine.missingSources(),r,2,0);
            assertThrows(IllegalArgumentException.class,()->SerpFeatureBlockStoredEvaluator.validateResult(p,bad,source));
        }
        var unsupported=new StoredImportRepository.Outcome("N-04","SKIPPED","NO_DATA",false,List.of("RULE_UNSUPPORTED"),List.of(),List.of(),0,0);
        assertThrows(IllegalArgumentException.class,()->SerpFeatureBlockStoredEvaluator.validateResult(p,unsupported,source));
        var missing=new StoredImportRepository.Outcome("N-04","COMPLETED","PARTIAL",false,genuine.reasonCodes(),List.of(),r,2,0);
        assertThrows(IllegalArgumentException.class,()->SerpFeatureBlockStoredEvaluator.validateResult(p,missing,source));
    }
    private static boolean priorAllowed(List<String> old,List<StoredImportRepository.SourceSelection> selected){
        if(selected.isEmpty())return false;
        if(old.contains("N-15"))return StoredImportEvaluator.rankSelectionsAllowed(old,selected);
        if(old.contains("N-14"))return StoredImportEvaluator.hostSelectionsAllowed(old,selected);
        if(old.contains("N-03"))return StoredImportEvaluator.overlapSelectionsAllowed(old,selected);
        if(old.contains("N-01"))return StoredImportEvaluator.collectionSelectionsAllowed(old,selected);
        // Corpus may never be selected without a prior corpus family.
        if(selected.stream().anyMatch(x->x.source().equals("SERP_ADVANCED_CORPUS_OWNER")))return false;
        String oldSerp=StoredImportEvaluator.currentSerpRevision(old);
        if(oldSerp!=null)return StoredImportEvaluator.serpSelectionsAllowed(oldSerp,old,selected);
        if(old.contains("M-76"))return StoredImportEvaluator.canonrySelectionsAllowed(old,selected);
        // Only M-08 remains in this restricted oracle domain; its generic
        // legacy sources here are GSC_QUERY_CSV/CANONRY/ELMO (<=3).
        return selected.stream().allMatch(x->Set.of("GSC_QUERY_CSV","CANONRY","ELMO").contains(x.source()));
    }
    @Test void exactOuterResidualAdmissionAgainstReleasedPriorSelectorsAllBitsets(){
        List<String> oldRules=List.of("N-44","N-45","N-46","S-12","N-03","N-14","N-15","N-01","M-76","M-08");
        Set<String> legacyF=Set.of("N-44","N-45","N-46","S-12");
        var names=List.of(SOURCE,"SERP_ADVANCED_CORPUS_OWNER","GSC_QUERY_CSV","CANONRY","ELMO");
        var options=names.stream().map(x->new StoredImportRepository.SourceSelection(x,UUID.randomUUID())).toList();int comparisons=0;
        for(int mask=0;mask<(1<<oldRules.size());mask++){
            var old=new ArrayList<String>();for(int i=0;i<oldRules.size();i++)if((mask&(1<<i))!=0)old.add(oldRules.get(i));
            var rules=new ArrayList<>(old);rules.add("N-04");Collections.sort(rules);Collections.sort(old);
            for(int sm=0;sm<(1<<options.size());sm++){
                var full=new ArrayList<StoredImportRepository.SourceSelection>();for(int i=0;i<options.size();i++)if((sm&(1<<i))!=0)full.add(options.get(i));
                boolean expected;
                if(old.stream().allMatch(legacyF::contains))expected=full.size()==1&&SOURCE.equals(full.getFirst().source());
                else{
                    List<StoredImportRepository.SourceSelection> residual=old.stream().anyMatch(legacyF::contains)?full:full.stream().filter(x->!SOURCE.equals(x.source())).toList();
                    expected=priorAllowed(old,residual);
                }
                assertEquals(expected,StoredImportEvaluator.featureSelectionsAllowed(rules,full),"rule mask="+mask+" source mask="+sm);comparisons++;
            }
        }
        assertEquals(32768,comparisons);
        var standalone=options.getFirst();var corpus=options.get(1);
        assertFalse(StoredImportEvaluator.featureSelectionsAllowed(List.of("N-04","N-04"),List.of(standalone)));
        assertFalse(StoredImportEvaluator.featureSelectionsAllowed(List.of("N-04"),List.of(standalone,standalone)));
        assertFalse(StoredImportEvaluator.featureSelectionsAllowed(List.of("N-04","N-15"),List.of(standalone,new StoredImportRepository.SourceSelection(corpus.source(),standalone.importId()))));
        assertFalse(StoredImportEvaluator.featureSelectionsAllowed(List.of("N-44"),List.of(standalone)));
    }
}
