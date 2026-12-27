package edu.capstone.inventoryservice;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservationExpiryJob {
    private final StockReservationRepository reservations;
    private final InventoryEventHandler handler;

    public ReservationExpiryJob(StockReservationRepository reservations, InventoryEventHandler handler) {
        this.reservations = reservations;
        this.handler = handler;
    }

    @Scheduled(fixedDelayString = "${inventory.expiry-check-ms:1000}")
    public void releaseExpiredReservations() {
        for (var reservation : reservations.findByStatusAndExpiresAtLessThanEqual(
                ReservationStatus.RESERVED, java.time.Instant.now())) {
            handler.expire(reservation.getOrderId());
        }
    }
}
