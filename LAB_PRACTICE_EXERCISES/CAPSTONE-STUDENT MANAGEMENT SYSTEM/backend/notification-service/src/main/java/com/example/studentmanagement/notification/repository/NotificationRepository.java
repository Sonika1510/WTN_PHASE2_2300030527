package com.example.studentmanagement.notification.repository;

import com.example.studentmanagement.notification.entity.Notification;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    boolean existsByEventId(String eventId);
    List<Notification> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    Optional<Notification> findByIdAndStudentId(Long id, Long studentId);
}
