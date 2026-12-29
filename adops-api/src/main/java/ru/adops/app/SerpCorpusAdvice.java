package ru.adops.app;

import org.springframework.http.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.*;

/** Corpus-only errors; no raw request, report, URI, SQL or exception messages. */
@RestControllerAdvice(assignableTypes=SerpCorpusController.class)
class SerpCorpusAdvice {
    @ExceptionHandler(SerpCorpusProblem.class)
    ResponseEntity<?> problem(SerpCorpusProblem e){return e.response();}
    @ExceptionHandler(PlanOnlyProblem.class)
    ResponseEntity<?> access(PlanOnlyProblem e){
        if(e.status==HttpStatus.FORBIDDEN)return new SerpCorpusProblem(SerpCorpusProblem.Code.WORKSPACE_ACCESS_DENIED).response();
        if(e.status==HttpStatus.NOT_FOUND)return new SerpCorpusProblem(SerpCorpusProblem.Code.PROJECT_NOT_FOUND).response();
        return SerpCorpusProblem.unavailable().response();
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<?> invalid(){return SerpCorpusBody.invalid().response();}
    @ExceptionHandler(RuntimeException.class)
    ResponseEntity<?> unavailable(){return SerpCorpusProblem.unavailable().response();}
}
