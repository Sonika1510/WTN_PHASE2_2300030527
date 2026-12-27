package edu.capstone.paymentservice;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class PaymentApiExceptionHandler {
    public record Error(Instant timestamp, int status, String message, String path, Map<String, String> fieldErrors) {}
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Error> status(ResponseStatusException ex, HttpServletRequest req) {
        var code=ex.getStatusCode().value(); return ResponseEntity.status(code).body(new Error(Instant.now(), code, ex.getReason(), req.getRequestURI(), Map.of()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Error> invalid(MethodArgumentNotValidException ex, HttpServletRequest req) {
        var fields=new java.util.LinkedHashMap<String,String>(); ex.getBindingResult().getFieldErrors().forEach(e -> fields.put(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new Error(Instant.now(), 400, "Validation failed", req.getRequestURI(), fields));
    }
    @ExceptionHandler(MissingRequestHeaderException.class)
    ResponseEntity<Error> missing(MissingRequestHeaderException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new Error(Instant.now(), 400, "Required user header is missing", req.getRequestURI(), Map.of(ex.getHeaderName(), "required")));
    }
}
