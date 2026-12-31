package ru.adops.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.RetainedPaaGscQuestionPairsStoredEvaluator.*;
import static ru.adops.app.StoredImportRepository.*;

/** Closed pure V080 contract; native scoped workflows exercise all receipt-positive and no-data branches. */
class RetainedPaaGscQuestionPairsStoredEvaluatorTest {
    private static final ObjectMapper JSON=new ObjectMapper();
    private static final String VALID="{\"seedRowOrdinal\":1,\"country\":\"USA\",\"locationCode\":2840,\"device\":\"DESKTOP\",\"ownerDeclaredMarketPair\":true}";
    @Test void exactPolicyShapeNoCoercionNoUnverifiedMarketMapping()throws Exception{
        assertEquals(new Policy(1,"USA",2840,"DESKTOP",true),policy(JSON.readTree(VALID)));
        assertEquals(new Policy(1000,"DEU",2147483647,"MOBILE",true),policy(JSON.readTree(VALID.replace(":1,",":1000,").replace("USA","DEU").replace("2840","2147483647").replace("DESKTOP","MOBILE"))));
        for(String invalid:List.of("null","[]","{}",VALID.replace(":1,",":0,"),VALID.replace(":1,",":1001,"),VALID.replace(":1,",":1.0,"),VALID.replace(":1,",":\"1\","),VALID.replace("USA","usa"),VALID.replace("USA","ZZZ"),VALID.replace("2840","-1"),VALID.replace("2840","2147483648"),VALID.replace("2840","2840.0"),VALID.replace("DESKTOP","TABLET"),VALID.replace("true","false"),VALID.replace("true","\"true\""),VALID.replace("true}","true,\"extra\":true}")))
            assertThrows(IllegalArgumentException.class,()->policy(JSON.readTree(invalid)),invalid);
    }
    @Test void proofRolesHaveExactDistinctKindSourceOrdinalAndCaps(){
        UUID j=UUID.randomUUID(),s=UUID.randomUUID();var seed=new EvidenceRef(JOINT_SOURCE,j,SEED_KIND,1);var query=new EvidenceRef(JOINT_SOURCE,j,QUERY_KIND,1);
        assertTrue(validRef(seed));assertTrue(validRef(query));assertNotEquals(seed,query);assertEquals(2,Set.of(seed,query).size());assertTrue(validRef(new EvidenceRef(SERP_SOURCE,s,SERP_KIND,50000)));
        for(var bad:List.of(new EvidenceRef(SERP_SOURCE,s,SEED_KIND,1),new EvidenceRef(JOINT_SOURCE,j,SERP_KIND,1),new EvidenceRef(JOINT_SOURCE,j,QUERY_KIND,0),new EvidenceRef(JOINT_SOURCE,j,SEED_KIND,1001),new EvidenceRef(SERP_SOURCE,s,SERP_KIND,50001),new EvidenceRef(SERP_SOURCE,s,SERP_KIND,null),new EvidenceRef(SERP_SOURCE,null,SERP_KIND,1),new EvidenceRef(SERP_SOURCE,s,"SERP_ROW",1)))assertFalse(validRef(bad),bad.kind());
    }
    @Test void pureV38ExactSourcesAndMixedPriorSelectionCannotWaiveOriginalShape(){
        var j=new SourceSelection(JOINT_SOURCE,UUID.randomUUID());var s=new SourceSelection(SERP_SOURCE,UUID.randomUUID());var q=new SourceSelection("GSC_QUERY_CSV",UUID.randomUUID());
        assertEquals(List.of(),StoredImportEvaluator.n09ResidualSelections(List.of("N-09"),List.of(j,s)));
        assertEquals(List.of(),StoredImportEvaluator.n09ResidualSelections(List.of("N-09"),List.of(s,j)));
        for(var selection:List.of(List.<SourceSelection>of(),List.of(j),List.of(s),List.of(j,s,q),List.of(j,j),List.of(j,new SourceSelection(SERP_SOURCE,j.importId())),List.of(j,new SourceSelection("UNKNOWN",UUID.randomUUID()))))assertNull(StoredImportEvaluator.n09ResidualSelections(List.of("N-09"),selection));
        assertEquals(List.of(q),StoredImportEvaluator.n09ResidualSelections(List.of("N-09","N-01"),List.of(j,q,s)));
        assertEquals(List.of(s),StoredImportEvaluator.n09ResidualSelections(List.of("N-09","N-04"),List.of(j,s)));
        assertEquals(List.of(j),StoredImportEvaluator.n09ResidualSelections(List.of("N-09","N-05"),List.of(s,j)));
        assertNull(StoredImportEvaluator.n09ResidualSelections(List.of("N-09","N-09","N-01"),List.of(q)));
        assertNull(StoredImportEvaluator.n09ResidualSelections(List.of("N-01"),List.of(q)));
    }
}
