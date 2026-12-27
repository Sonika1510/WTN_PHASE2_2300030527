package edu.capstone.notificationservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.capstone.events.MarketplaceEvent;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class NotificationServiceTest {
    @Test
    void duplicateEventIdIsIgnoredAndRecipientOwnershipIsEnforced() {
        var notifications = mock(NotificationRepository.class);
        var receipts = mock(NotificationEventReceiptRepository.class);
        var eventId = UUID.randomUUID();
        var orderId = UUID.randomUUID();
        var buyerId = UUID.randomUUID();
        var farmerId = UUID.randomUUID();
        var otherId = UUID.randomUUID();

        var event = new MarketplaceEvent(eventId, orderId, "payment.completed", Instant.now(), List.of(), "success", buyerId, farmerId);
        when(receipts.existsById(eventId)).thenReturn(false).thenReturn(true);

        var service = new NotificationService(notifications, receipts);
        service.consume(event, "payment.completed");
        service.consume(event, "payment.completed");

        verify(receipts, times(1)).save(any(NotificationEventReceipt.class));
        verify(notifications, times(2)).save(any(InAppNotification.class));

        when(notifications.findByIdAndRecipientId(any(), any())).thenReturn(Optional.empty());
        var ex = assertThrows(ResponseStatusException.class, () -> service.markRead(otherId, UUID.randomUUID()));
        assertEquals(404, ex.getStatusCode().value());
    }
}
