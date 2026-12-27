package edu.capstone.orderservice;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class OrderApiExceptionHandler {
   @ExceptionHandler(ResponseStatusException.class)
   ResponseEntity<OrderApiExceptionHandler.Error> status(ResponseStatusException ex, HttpServletRequest request) {
      int code = ex.getStatusCode().value();
      return ResponseEntity.status(code).body(new OrderApiExceptionHandler.Error(Instant.now(), code, ex.getReason(), request.getRequestURI(), Map.of()));
   }

   @ExceptionHandler(MethodArgumentNotValidException.class)
   ResponseEntity<OrderApiExceptionHandler.Error> invalid(MethodArgumentNotValidException ex, HttpServletRequest request) {
      LinkedHashMap<String, String> fields = new LinkedHashMap<>();
      ex.getBindingResult().getFieldErrors().forEach(error -> fields.put(error.getField(), error.getDefaultMessage()));
      return ResponseEntity.badRequest().body(new OrderApiExceptionHandler.Error(Instant.now(), 400, "Validation failed", request.getRequestURI(), fields));
   }

   @ExceptionHandler(MissingRequestHeaderException.class)
   ResponseEntity<OrderApiExceptionHandler.Error> missing(MissingRequestHeaderException ex, HttpServletRequest request) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
         .body(
            new OrderApiExceptionHandler.Error(
               Instant.now(), 400, "Required user header is missing", request.getRequestURI(), Map.of(ex.getHeaderName(), "required")
            )
         );
   }

   public record Error(Instant timestamp, int status, String message, String path, Map<String, String> fieldErrors) {
   }
}
