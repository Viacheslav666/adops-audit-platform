package ru.adops.app;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** The route-only closed error DTO; no untrusted raw data or hidden proof in errors. */
final class HarHttpComparisonProblem extends RuntimeException {
    enum Code {
        INVALID_HAR_HTTP_COMPARISON_REPORT(400), INVALID_HAR_HTTP_COMPARISON_SCOPE(400), INVALID_HAR_HTTP_COMPARISON_FORMAT(400),
        INVALID_HAR_HTTP_COMPARISON_CONFIRMATION(400), INVALID_HAR_HTTP_COMPARISON_HEADERS(400),
        HAR_HTTP_COMPARISON_PREVIEW_NOT_FOUND(404), HAR_HTTP_COMPARISON_IMPORT_NOT_FOUND(404), PROJECT_NOT_FOUND(404),
        HAR_HTTP_COMPARISON_CONFIG_STALE(409), HAR_HTTP_COMPARISON_PREVIEW_EXPIRED(409), HAR_HTTP_COMPARISON_PREVIEW_MISMATCH(409),
        HAR_HTTP_COMPARISON_PREVIEW_USED(409), HAR_HTTP_COMPARISON_DUPLICATE_REPORT(409), HAR_HTTP_COMPARISON_PREVIEW_LIMIT(409),
        HAR_HTTP_COMPARISON_IMPORT_LIMIT(409), IDEMPOTENCY_CONFLICT(409), HAR_HTTP_COMPARISON_FILE_LIMIT(413),
        HAR_HTTP_COMPARISON_MEDIA_UNSUPPORTED(415), HAR_HTTP_COMPARISON_PREVIEW_RATE_LIMIT(429), INVALID_STORED_HAR_HTTP_COMPARISON_SOURCE(500),
        SERVICE_UNAVAILABLE(503);
        final int status;
        Code(int status){this.status=status;}
    }
    private final Code code;
    private final Integer ordinal;
    HarHttpComparisonProblem(Code code){this(code,null);}
    HarHttpComparisonProblem(Code code,Integer ordinal){
        super(code.name(),null,false,false);this.code=code;
        this.ordinal=(code==Code.INVALID_HAR_HTTP_COMPARISON_REPORT||code==Code.INVALID_HAR_HTTP_COMPARISON_FORMAT)&&ordinal!=null&&ordinal>=1&&ordinal<=50?ordinal:null;
    }
    Code code(){return code;}
    int status(){return code.status;}
    @JsonInclude(JsonInclude.Include.ALWAYS) @com.fasterxml.jackson.annotation.JsonPropertyOrder({"type","title","status","detail","code","ordinal"})
    record Dto(String type,String title,int status,String detail,String code,Integer ordinal){}
    Dto dto(){
        String title=switch(status()){
            case 400->"Bad Request";case 404->"Not Found";case 409->"Conflict";
            case 413->"Payload Too Large";case 415->"Unsupported Media Type";case 429->"Too Many Requests";
            case 500->"Internal Server Error";case 503->"Service Unavailable";default->throw new IllegalStateException();
        };
        String detail=switch(status()){
            case 400->"HAR HTTP comparison import request rejected";
            case 404->"HAR HTTP comparison import resource not found";
            case 409->"HAR HTTP comparison import conflict";
            case 413->"HAR HTTP comparison file size limit exceeded";
            case 415->"HAR HTTP comparison import media unsupported";
            case 429->"HAR HTTP comparison preview rate limit exceeded";
            case 500->"HAR HTTP comparison import integrity error";
            case 503->"HAR HTTP comparison import temporarily unavailable";
            default->throw new IllegalStateException();
        };
        return new Dto("about:blank",title,status(),detail,code.name(),ordinal);
    }
    ResponseEntity<Dto> response(){
        return ResponseEntity.status(status()).cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(dto());
    }
    static ResponseEntity<?> ownerDenied(){return ResponseEntity.status(403).cacheControl(CacheControl.noStore()).build();}
    static HarHttpComparisonProblem unavailable(){return new HarHttpComparisonProblem(Code.SERVICE_UNAVAILABLE);}
    static HarHttpComparisonProblem allowed(int status,String code){
        try{Code known=Code.valueOf(code);if(known.status==status)return new HarHttpComparisonProblem(known);}
        catch(IllegalArgumentException|NullPointerException ignored){}
        return unavailable();
    }
}
