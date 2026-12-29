package com.example.studentmanagement.notification.controller;

import com.example.studentmanagement.notification.dto.NotificationResponse;
import com.example.studentmanagement.notification.service.NotificationService;
import com.example.studentmanagement.security.JwtTokenService;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public List<NotificationResponse> list(
            @RequestParam Long studentId, Authentication authentication) {
        requireOwnStudent(studentId, authentication);
        return notifications.list(studentId);
    }

    @PatchMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public NotificationResponse markRead(
            @PathVariable Long id,
            @RequestParam Long studentId,
            Authentication authentication) {
        requireOwnStudent(studentId, authentication);
        return notifications.markRead(id, studentId);
    }

    private void requireOwnStudent(Long studentId, Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_STUDENT"))) {
            Object details = authentication.getDetails();
            if (!(details instanceof JwtTokenService.TokenClaims claims)
                    || !studentId.equals(claims.studentId())) {
                throw new AccessDeniedException("Students can only view their own notifications.");
            }
        }
    }
}
