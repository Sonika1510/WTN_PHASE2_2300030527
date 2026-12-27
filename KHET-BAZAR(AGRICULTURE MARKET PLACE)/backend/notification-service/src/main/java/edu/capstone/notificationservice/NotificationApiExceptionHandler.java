package edu.capstone.notificationservice;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class NotificationApiExceptionHandler {
   @ExceptionHandler(ResponseStatusException.class)
   ResponseEntity<NotificationApiExceptionHandler.Error> status(ResponseStatusException ex, HttpServletRequest req) {
      int code = ex.getStatusCode().value();
      return ResponseEntity.status(code).body(new NotificationApiExceptionHandler.Error(Instant.now(), code, ex.getReason(), req.getRequestURI(), Map.of()));
   }

   @ExceptionHandler(MissingRequestHeaderException.class)
   ResponseEntity<NotificationApiExceptionHandler.Error> missing(MissingRequestHeaderException ex, HttpServletRequest req) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
         .body(
            new NotificationApiExceptionHandler.Error(
               Instant.now(), 400, "Required user header is missing", req.getRequestURI(), Map.of(ex.getHeaderName(), "required")
            )
         );
   }

   public record Error(Instant timestamp, int status, String message, String path, Map<String, String> fieldErrors) {
   }
}
