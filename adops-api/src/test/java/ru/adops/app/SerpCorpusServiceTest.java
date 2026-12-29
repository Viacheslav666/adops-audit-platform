package ru.adops.app;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import ru.adops.app.connector.serp.SerpCorpusReceipt.Selection;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static ru.adops.app.SerpCorpusProblem.Code.*;

class SerpCorpusServiceTest {
    private static final UUID W=UUID.randomUUID(),P=UUID.randomUUID(),C=UUID.randomUUID(),
        A=UUID.fromString("7fffffff-0000-0000-0000-000000000001"),B=UUID.fromString("80000000-0000-0000-0000-000000000001");
    private static final String ACTOR="synthetic-owner",KEY="synthetic-key-123456";
    private final SerpCorpusRepository repo=mock(SerpCorpusRepository.class);
    private final SerpCorpusService service=new SerpCorpusService(repo);

    @Test void ownerBeforeBodyAndH2UnknownLengthGet()throws Exception{
        var request=spy(body("{}"));
        doThrow(new SerpCorpusProblem(WORKSPACE_ACCESS_DENIED)).when(repo).authorize(W,P,ACTOR,true);
        reject(WORKSPACE_ACCESS_DENIED,()->service.preview(W,P,ACTOR,request));
        reject(WORKSPACE_ACCESS_DENIED,()->service.confirm(W,P,ACTOR,request));
        var h2=spy(h2Get("{}"));
        reject(WORKSPACE_ACCESS_DENIED,()->service.getPreview(W,P,ACTOR,A,h2));
        verify(request,never()).getInputStream();verify(h2,never()).getInputStream();
        reject(INVALID_SERP_CORPUS_HEADERS,()->service.get(W,P,ACTOR,A,h2));
        verify(repo,never()).getCorpus(any(),any(),any(),any());
        var empty=spy(h2Get(""));
        service.get(W,P,ACTOR,A,empty);
        verify(repo).getCorpus(W,P,ACTOR,A);
    }
    @Test void strictSelectionFlagsAndCanonicalUuidSort(){
        String input=input();
        service.preview(W,P,ACTOR,body(input));
        verify(repo).preview(W,P,ACTOR,C,List.of(new Selection(A,"a".repeat(64)),new Selection(B,"b".repeat(64))));
        reject(INVALID_SERP_CORPUS_SCOPE,()->service.preview(W,P,ACTOR,body(input.replace("2026-12-23-v1","other"))));
        reject(INVALID_SERP_CORPUS_CONFIRMATION,()->service.preview(W,P,ACTOR,body(input.replace("\"confirmAuthorizedAggregation\":true","\"confirmAuthorizedAggregation\":false"))));
        reject(INVALID_SERP_CORPUS_FORMAT,()->service.preview(W,P,ACTOR,body(input.replace(B.toString(),A.toString()))));
        reject(INVALID_SERP_CORPUS_FORMAT,()->service.preview(W,P,ACTOR,body(input.replace(A.toString(),A.toString().toUpperCase(Locale.ROOT)))));
        reject(INVALID_SERP_CORPUS_FORMAT,()->service.preview(W,P,ACTOR,body(input.replace("\"importId\":","\"extra\":1,\"importId\":"))));
        reject(INVALID_SERP_CORPUS_FORMAT,()->service.preview(W,P,ACTOR,body(input.replace("a".repeat(64),"e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"))));
        verify(repo,times(1)).preview(any(),any(),any(),any(),any());
    }
    @Test void exactConfirmBodyAndHeaderAfterOwnerBeforeRead()throws Exception{
        var r=spy(body("{}"));
        r.addHeader("Idempotency-Key","ambiguous,key");
        reject(INVALID_SERP_CORPUS_HEADERS,()->service.confirm(W,P,ACTOR,r));
        verify(r,never()).getInputStream();
        String confirm="{\"previewId\":\""+A+"\",\"previewHash\":\""+"f".repeat(64)+"\",\"confirmCorpus\":true}";
        reject(INVALID_SERP_CORPUS_CONFIRMATION,()->service.confirm(W,P,ACTOR,confirmBody(confirm.replace("true","false"))));
        reject(INVALID_SERP_CORPUS_CONFIRMATION,()->service.confirm(W,P,ACTOR,confirmBody(confirm.replace("confirmCorpus","confirmImport"))));
        service.confirm(W,P,ACTOR,confirmBody(confirm));
        verify(repo).confirm(W,P,ACTOR,A,"f".repeat(64),KEY);
    }
    @Test void strictBoundedBodyAndObservableFraming(){
        var chunked=body("{}");chunked.addHeader("Transfer-Encoding","chunked");
        reject(INVALID_SERP_CORPUS_HEADERS,()->SerpCorpusBody.read(chunked,4096));
        var identity=body("{}");identity.addHeader("Content-Encoding","identity");
        reject(INVALID_SERP_CORPUS_HEADERS,()->SerpCorpusBody.read(identity,4096));
        var wrong=body("{}");wrong.setContentType("application/xml");
        reject(SERP_CORPUS_MEDIA_UNSUPPORTED,()->SerpCorpusBody.read(wrong,4096));
        reject(INVALID_SERP_CORPUS_FORMAT,()->SerpCorpusBody.read(body("{\"x\":1,\"x\":2}"),4096));
        reject(INVALID_SERP_CORPUS_FORMAT,()->SerpCorpusBody.read(body("{}{}"),4096));
        reject(INVALID_SERP_CORPUS_FORMAT,()->SerpCorpusBody.read(body("\ufeff{}"),4096));
        var invalid=body("{}");invalid.setContent(new byte[]{(byte)0xc0,(byte)0xaf});
        reject(INVALID_SERP_CORPUS_FORMAT,()->SerpCorpusBody.read(invalid,4096));
        reject(INVALID_SERP_CORPUS_FORMAT,()->SerpCorpusBody.read(body("{\"x\":\"\\uD800\"}"),4096));
        reject(INVALID_SERP_CORPUS_FORMAT,()->SerpCorpusBody.read(body("{\"x\":1.0}"),4096));
        reject(INVALID_SERP_CORPUS_FORMAT,()->SerpCorpusBody.read(body("{\"x\":1e0}"),4096));
        reject(SERP_CORPUS_LIMIT,()->SerpCorpusBody.read(body(" ".repeat(4097)),4096));
        reject(SERP_CORPUS_LIMIT,()->SerpCorpusBody.read(body(" ".repeat(513)),512));
        reject(INVALID_SERP_CORPUS_FORMAT,()->SerpCorpusBody.read(body("{\"x\":\""+ "a".repeat(129)+"\"}"),4096));
    }
    private static String input(){return "{\"configVersionId\":\""+C+"\",\"catalogVersionId\":\"2026-12-23-v1\",\"members\":[{\"importId\":\""+B+
        "\",\"normalizedSha256\":\""+"b".repeat(64)+"\"},{\"importId\":\""+A+"\",\"normalizedSha256\":\""+"a".repeat(64)+
        "\"}],\"confirmAuthorizedAggregation\":true,\"confirmDeclaredSelectedCore\":true,\"acknowledgeUnverifiedAndNoCoverage\":true}";}
    private static MockHttpServletRequest confirmBody(String content){var r=body(content);r.addHeader("Idempotency-Key",KEY);return r;}
    private static MockHttpServletRequest h2Get(String content){
        var r=new MockHttpServletRequest(){@Override public long getContentLengthLong(){return -1;}};
        r.setMethod("GET");r.setProtocol("HTTP/2.0");r.setContent(content.getBytes(StandardCharsets.UTF_8));return r;
    }
    private static MockHttpServletRequest body(String content){
        var r=new MockHttpServletRequest();r.setMethod("POST");r.setContentType("application/json");
        r.setContent(content.getBytes(StandardCharsets.UTF_8));return r;
    }
    private static void reject(SerpCorpusProblem.Code expected,Runnable action){assertEquals(expected,assertThrows(SerpCorpusProblem.class,action::run).code());}
}
