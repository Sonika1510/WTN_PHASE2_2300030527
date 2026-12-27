package edu.capstone.notificationservice;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<InAppNotification, UUID> {
   List<InAppNotification> findByRecipientIdOrderByCreatedAtDesc(UUID var1);

   Optional<InAppNotification> findByIdAndRecipientId(UUID var1, UUID var2);
}
