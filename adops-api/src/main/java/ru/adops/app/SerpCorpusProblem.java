package ru.adops.app;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** The route-only closed redacted problem DTO. */
final class SerpCorpusProblem extends RuntimeException {
    enum Code {
        INVALID_SERP_CORPUS_FORMAT(400), INVALID_SERP_CORPUS_HEADERS(400), INVALID_SERP_CORPUS_CONFIRMATION(400), INVALID_SERP_CORPUS_SCOPE(400),
        PROJECT_NOT_FOUND(404), SERP_CORPUS_PREVIEW_NOT_FOUND(404), SERP_CORPUS_NOT_FOUND(404),
        WORKSPACE_ACCESS_DENIED(403), SERP_CORPUS_CONFIG_STALE(409), SERP_CORPUS_SOURCE_UNAVAILABLE(409),
        SERP_CORPUS_SOURCE_DIGEST_MISMATCH(409), SERP_CORPUS_CONTEXT_MISMATCH(409), SERP_CORPUS_DUPLICATE_QUERY(409),
        SERP_CORPUS_PREVIEW_MISMATCH(409), SERP_CORPUS_PREVIEW_EXPIRED(409), SERP_CORPUS_PREVIEW_USED(409),
        SERP_CORPUS_DUPLICATE_SET(409), SERP_CORPUS_PREVIEW_LIMIT(409), SERP_CORPUS_IMPORT_LIMIT(409), IDEMPOTENCY_CONFLICT(409),
        SERP_CORPUS_LIMIT(413), SERP_CORPUS_SOURCE_LIMIT(413), SERP_CORPUS_MEDIA_UNSUPPORTED(415), SERP_CORPUS_PREVIEW_RATE_LIMIT(429),
        INVALID_STORED_SERP_CORPUS(500), SERVICE_UNAVAILABLE(503);
        final int status;
        Code(int status){this.status=status;}
    }
    private final Code code;
    SerpCorpusProblem(Code code){super(code.name(),null,false,false);this.code=code;}
    Code code(){return code;}
    int status(){return code.status;}
    @JsonInclude(JsonInclude.Include.ALWAYS)
    record Dto(String type,String title,int status,String detail,String code){}
    Dto dto(){
        String title=switch(status()){
            case 400->"Bad Request";case 404->"Not Found";case 409->"Conflict";
            case 413->"Payload Too Large";case 415->"Unsupported Media Type";case 429->"Too Many Requests";
            case 500->"Internal Server Error";case 503->"Service Unavailable";default->throw new IllegalStateException();
        };
        String detail=switch(status()){
            case 400->"SERP corpus request rejected";case 404->"SERP corpus resource not found";case 409->"SERP corpus conflict";
            case 413->"SERP corpus size limit exceeded";case 415->"SERP corpus media unsupported";
            case 429->"SERP corpus preview rate limit exceeded";case 500->"SERP corpus integrity error";
            case 503->"SERP corpus temporarily unavailable";default->throw new IllegalStateException();
        };
        return new Dto("about:blank",title,status(),detail,code.name());
    }
    ResponseEntity<?> response(){
        if(status()==403)return ResponseEntity.status(403).cacheControl(CacheControl.noStore()).build();
        return ResponseEntity.status(status()).cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(dto());
    }
    static SerpCorpusProblem unavailable(){return new SerpCorpusProblem(Code.SERVICE_UNAVAILABLE);}
}
