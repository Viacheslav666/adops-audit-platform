package ru.adops.app;

import org.springframework.http.*;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.TransactionException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice(assignableTypes=StoredImportController.class)
class StoredImportAdvice {
    @ExceptionHandler(PlanOnlyProblem.class)
    ResponseEntity<ProblemDetail> problem(PlanOnlyProblem e){return make(e.status,e.code,e.getMessage());}
    @ExceptionHandler(StoredImportRepository.Problem.class)
    ResponseEntity<ProblemDetail> repository(StoredImportRepository.Problem e){return make(HttpStatus.valueOf(e.status()),e.code(),"Stored import evaluation rejected");}
    @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class})
    ResponseEntity<ProblemDetail> invalid(){return make(HttpStatus.BAD_REQUEST,"INVALID_REQUEST","Malformed request");}
    @ExceptionHandler({DataAccessException.class,IllegalStateException.class,IllegalArgumentException.class,TransactionException.class})
    // DIAGNOSTIC-ONLY exception taxonomy; never print exception messages, SQL or values.
    ResponseEntity<ProblemDetail> unavailable(Exception failure){
        java.util.Set<Throwable> visited=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for(Throwable cause=failure;cause!=null&&visited.size()<12&&visited.add(cause);){
            String state=cause instanceof java.sql.SQLException sql?sql.getSQLState():null;
            System.out.printf("V080 QA ex=%s%s%n",cause.getClass().getName(),state!=null&&state.matches("[0-9A-Z]{5}")?" state="+state:"");
            int frames=0;for(StackTraceElement frame:cause.getStackTrace()){
                if(frame.getClassName().equals("ru.adops.app.StoredImportRepository")&&frame.getMethodName().matches("[A-Za-z0-9_$<>]+")&&frame.getLineNumber()>=0&&frames++<10)
                    System.out.printf("V080 QA frame=%s.%s:%d%n",frame.getClassName(),frame.getMethodName(),frame.getLineNumber());
            }
            Throwable next=cause.getCause();if(next==null&&cause instanceof java.sql.SQLException sql)next=sql.getNextException();cause=next;
        }
        return make(HttpStatus.SERVICE_UNAVAILABLE,"STORED_IMPORT_SERVICE_UNAVAILABLE","Stored import evaluation temporarily unavailable");
    }
    private ResponseEntity<ProblemDetail> make(HttpStatus status,String code,String message){
        var p=ProblemDetail.forStatusAndDetail(status,message);p.setProperty("code",code);return ResponseEntity.status(status).body(p);}
}
