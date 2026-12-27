package edu.capstone.authservice;

import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
   @ExceptionHandler(AuthException.class)
   ResponseEntity<ApiExceptionHandler.ApiError> handleAuth(AuthException exception, HttpServletRequest request) {
      return this.error(exception.getStatus(), exception.getMessage(), request, Map.of());
   }

   @ExceptionHandler(MethodArgumentNotValidException.class)
   ResponseEntity<ApiExceptionHandler.ApiError> handleValidation(MethodArgumentNotValidException exception, HttpServletRequest request) {
      LinkedHashMap<String, String> fieldErrors = new LinkedHashMap<>();
      exception.getBindingResult().getFieldErrors().forEach(error -> fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));
      return this.error(HttpStatus.BAD_REQUEST, "Request validation failed", request, fieldErrors);
   }

   @ExceptionHandler(HttpMessageNotReadableException.class)
   ResponseEntity<ApiExceptionHandler.ApiError> handleUnreadable(HttpMessageNotReadableException exception, HttpServletRequest request) {
      return this.error(HttpStatus.BAD_REQUEST, "Request body is invalid", request, Map.of());
   }

   private ResponseEntity<ApiExceptionHandler.ApiError> error(HttpStatus status, String message, HttpServletRequest request, Map<String, String> fieldErrors) {
      return ResponseEntity.status(status)
         .body(new ApiExceptionHandler.ApiError(OffsetDateTime.now(), status.value(), message, request.getRequestURI(), fieldErrors));
   }

   public record ApiError(OffsetDateTime timestamp, int status, String message, String path, Map<String, String> fieldErrors) {
   }
}
