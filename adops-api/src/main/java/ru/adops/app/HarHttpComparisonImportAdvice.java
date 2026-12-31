package ru.adops.app;

import org.springframework.http.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.*;
import ru.adops.app.connector.har.HarHttpComparisonReportParser;

/** Route-only redacted errors; no raw request, report, URI, SQL or exception messages. */
@RestControllerAdvice(assignableTypes=HarHttpComparisonImportController.class)
class HarHttpComparisonImportAdvice {
    @ExceptionHandler(HarHttpComparisonProblem.class)
    ResponseEntity<?> problem(HarHttpComparisonProblem e){return e.response();}
    @ExceptionHandler(PlanOnlyProblem.class)
    ResponseEntity<?> access(PlanOnlyProblem e){
        if(e.status==HttpStatus.FORBIDDEN)return HarHttpComparisonProblem.ownerDenied();
        if(e.status==HttpStatus.NOT_FOUND)return new HarHttpComparisonProblem(HarHttpComparisonProblem.Code.PROJECT_NOT_FOUND).response();
        return HarHttpComparisonProblem.unavailable().response();
    }
    @ExceptionHandler(HarHttpComparisonImportRepository.Problem.class)
    ResponseEntity<?> repository(HarHttpComparisonImportRepository.Problem e){
        if(e.status()==403)return HarHttpComparisonProblem.ownerDenied();
        return HarHttpComparisonProblem.allowed(e.status(),e.code()).response();
    }
    @ExceptionHandler(HarHttpComparisonReportParser.Problem.class)
    ResponseEntity<?> parse(HarHttpComparisonReportParser.Problem e){
        try{
            var code=HarHttpComparisonProblem.Code.valueOf(e.code());
            return new HarHttpComparisonProblem(code,e.ordinal()).response();
        }catch(IllegalArgumentException ex){return HarHttpComparisonProblem.unavailable().response();}
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<?> invalid(){return HarHttpComparisonUploadBody.invalid().response();}
    @ExceptionHandler(RuntimeException.class)
    ResponseEntity<?> unavailable(){return HarHttpComparisonProblem.unavailable().response();}
}
