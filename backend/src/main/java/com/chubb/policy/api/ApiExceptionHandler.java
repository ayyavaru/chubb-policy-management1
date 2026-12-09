package com.chubb.policy.api;
import com.chubb.policy.application.PolicyNotFoundException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(PolicyNotFoundException.class) ResponseEntity<Map<String,Object>> notFound(RuntimeException ex){return response(HttpStatus.NOT_FOUND,ex.getMessage());}
 @ExceptionHandler({IllegalArgumentException.class,MethodArgumentNotValidException.class}) ResponseEntity<Map<String,Object>> badRequest(Exception ex){return response(HttpStatus.BAD_REQUEST,ex.getMessage());}
 @ExceptionHandler(Exception.class) ResponseEntity<Map<String,Object>> internal(Exception ex){return response(HttpStatus.INTERNAL_SERVER_ERROR,"An unexpected error occurred");}
 private ResponseEntity<Map<String,Object>> response(HttpStatus status,String message){return ResponseEntity.status(status).body(Map.of("timestamp",Instant.now(),"status",status.value(),"error",status.getReasonPhrase(),"message",message));}
}
