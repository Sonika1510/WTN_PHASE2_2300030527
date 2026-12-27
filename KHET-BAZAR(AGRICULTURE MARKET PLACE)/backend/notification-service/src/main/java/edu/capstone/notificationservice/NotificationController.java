package edu.capstone.notificationservice;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications")
public class NotificationController {
   private final NotificationService service;

   public NotificationController(NotificationService service) {
      this.service = service;
   }

   @GetMapping
   public List<NotificationResponses.Item> list(
      @RequestHeader("X-User-Id") UUID recipientId, @RequestParam(name = "unreadOnly", defaultValue = "false") boolean unreadOnly
   ) {
      return this.service.list(recipientId, unreadOnly);
   }

   @PatchMapping("/{notificationId}/read")
   public NotificationResponses.Item markRead(@RequestHeader("X-User-Id") UUID recipientId, @PathVariable("notificationId") UUID notificationId) {
      return this.service.markRead(recipientId, notificationId);
   }

   @PatchMapping("/read-all")
   @ResponseStatus(HttpStatus.NO_CONTENT)
   public void markAllRead(@RequestHeader("X-User-Id") UUID recipientId) {
      this.service.markAllRead(recipientId);
   }
}
