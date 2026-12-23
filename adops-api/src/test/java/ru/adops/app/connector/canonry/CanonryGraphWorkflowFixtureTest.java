package ru.adops.app.connector.canonry;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.adops.domain.http.transport.CanonryGraphWorkflowTlsLab;
import java.nio.file.Path;
import java.time.Clock;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.connector.canonry.CanonryGraphConnector.*;

final class CanonryGraphWorkflowFixtureTest {
    @Test void allSixActualMappedTlsReads(@TempDir Path temp)throws Exception{
        var b=CanonryGraphConnectorTest.binding();var r=CanonryGraphConnectorTest.request(b);
        var paths=CanonryGraphWorkflowFixture.paths(b,r.providerRunId());var bodies=CanonryGraphWorkflowFixture.bodies(b,r.providerRunId());
        var hook=new AtomicInteger();
        try(var lab=new CanonryGraphWorkflowTlsLab(temp,paths,bodies);var pinned=CanonryGraphWorkflowFixture.transport(b,r.providerRunId(),lab,hook::incrementAndGet)){
            var out=new CanonryGraphConnector(b,pinned,Clock.systemUTC()).importExisting(r);
            assertEquals(6,hook.get());assertEquals(6,lab.dials());assertEquals(paths,lab.requests());
            assertEquals(2,out.pages().size());assertEquals(1,out.edges().size());assertFalse(out.authorizesMetricPass());
            assertEquals(out.pages().getFirst().nodeKeySha256(),out.crawl().rootNodeSha256());
            assertFalse(out.toString().contains("private anchor text"));assertFalse(out.toString().contains("private=query"));
        }
    }
}

