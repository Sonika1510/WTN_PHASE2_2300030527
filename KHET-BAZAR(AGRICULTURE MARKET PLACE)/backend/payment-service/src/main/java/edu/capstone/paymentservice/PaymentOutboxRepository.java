package edu.capstone.paymentservice;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentOutboxRepository extends JpaRepository<PaymentOutboxMessage, UUID> {
    List<PaymentOutboxMessage> findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();
}
