package edu.capstone.farmerservice;

import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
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
public class FarmerApiExceptionHandler {
   @ExceptionHandler(ResponseStatusException.class)
   ResponseEntity<FarmerApiExceptionHandler.ApiError> handleStatus(ResponseStatusException exception, HttpServletRequest request) {
      return this.error(HttpStatus.valueOf(exception.getStatusCode().value()), exception.getReason(), request, Map.of());
   }

   @ExceptionHandler(MethodArgumentNotValidException.class)
   ResponseEntity<FarmerApiExceptionHandler.ApiError> handleValidation(MethodArgumentNotValidException exception, HttpServletRequest request) {
      LinkedHashMap<String, String> fields = new LinkedHashMap<>();
      exception.getBindingResult().getFieldErrors().forEach(field -> fields.putIfAbsent(field.getField(), field.getDefaultMessage()));
      return this.error(HttpStatus.BAD_REQUEST, "Request validation failed", request, fields);
   }

   @ExceptionHandler(MissingRequestHeaderException.class)
   ResponseEntity<FarmerApiExceptionHandler.ApiError> handleHeader(MissingRequestHeaderException exception, HttpServletRequest request) {
      return this.error(HttpStatus.UNAUTHORIZED, "Authenticated farmer identity is required", request, Map.of());
   }

   private ResponseEntity<FarmerApiExceptionHandler.ApiError> error(HttpStatus status, String message, HttpServletRequest request, Map<String, String> fields) {
      return ResponseEntity.status(status)
         .body(new FarmerApiExceptionHandler.ApiError(OffsetDateTime.now(), status.value(), message, request.getRequestURI(), fields));
   }

   public record ApiError(OffsetDateTime timestamp, int status, String message, String path, Map<String, String> fieldErrors) {
   }
}
