package edu.capstone.inventoryservice;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockReservationRepository extends JpaRepository<StockReservation, UUID> {
    List<StockReservation> findByStatusAndExpiresAtLessThanEqual(ReservationStatus status, Instant time);
}
