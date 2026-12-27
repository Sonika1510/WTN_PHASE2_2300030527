package edu.capstone.inventoryservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.capstone.events.MarketplaceEvent;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class LifecycleCompatibilityTest {
    @Test
    void failureAndCancellationDoNotRestoreCapturedReservation() {
        UUID orderId=UUID.randomUUID(), productId=UUID.randomUUID(), buyerId=UUID.randomUUID(), farmerId=UUID.randomUUID();
        var stocks=mock(ProductStockRepository.class);
        var reservations=mock(StockReservationRepository.class);
        var items=mock(ReservationItemRepository.class);
        var processed=mock(ProcessedEventRepository.class);
        var outbox=mock(OutboxRepository.class);
        var stock=new ProductStock(productId,farmerId,new BigDecimal("50.000"));
        stock.reserve(new BigDecimal("50.000"));
        stock.capture(new BigDecimal("50.000"));
        var reservation=new StockReservation(orderId,Instant.now(),Instant.now().plusSeconds(900),buyerId,farmerId);
        reservation.capture();
        when(reservations.findById(orderId)).thenReturn(Optional.of(reservation));
        when(items.findByOrderIdOrderByProductId(orderId)).thenReturn(List.of(
                new ReservationItem(orderId,productId,new BigDecimal("50.000"))));
        when(stocks.findById(productId)).thenReturn(Optional.of(stock));
        var service=new InventoryService(stocks,reservations,items,processed,outbox,RestClient.create(),
                mock(tools.jackson.databind.ObjectMapper.class),15);
        var event=new MarketplaceEvent(UUID.randomUUID(),orderId,"payment.failed",Instant.now(),List.of(),
                "late failure",buyerId,farmerId);

        service.process(event,"payment.failed");
        assertEquals(new BigDecimal("0.000"),stock.getAvailableKg());
        assertEquals(ReservationStatus.CAPTURED,reservation.getStatus());
        verify(stocks,never()).save(any());

        var cancel=new MarketplaceEvent(UUID.randomUUID(),orderId,"order.cancelled",Instant.now(),List.of(),
                "late cancellation",buyerId,farmerId);
        service.process(cancel,"order.cancelled");
        assertEquals(ReservationStatus.CAPTURED,reservation.getStatus());
    }

    @Test
    void authorizedRefundRestoresCapturedReservationOnce() {
        UUID orderId=UUID.randomUUID(), productId=UUID.randomUUID(), buyerId=UUID.randomUUID(), farmerId=UUID.randomUUID();
        var stocks=mock(ProductStockRepository.class);
        var reservations=mock(StockReservationRepository.class);
        var items=mock(ReservationItemRepository.class);
        var processed=mock(ProcessedEventRepository.class);
        var stock=new ProductStock(productId,farmerId,new BigDecimal("50.000"));
        stock.reserve(new BigDecimal("50.000"));
        stock.capture(new BigDecimal("50.000"));
        var reservation=new StockReservation(orderId,Instant.now(),Instant.now().plusSeconds(900),buyerId,farmerId);
        reservation.capture();
        when(reservations.findById(orderId)).thenReturn(Optional.of(reservation));
        when(items.findByOrderIdOrderByProductId(orderId)).thenReturn(List.of(
                new ReservationItem(orderId,productId,new BigDecimal("50.000"))));
        when(stocks.findById(productId)).thenReturn(Optional.of(stock));
        var service=new InventoryService(stocks,reservations,items,processed,mock(OutboxRepository.class),
                RestClient.create(),mock(tools.jackson.databind.ObjectMapper.class),15);
        var event=new MarketplaceEvent(UUID.randomUUID(),orderId,"payment.refunded",Instant.now(),List.of(),
                "simulated refund",buyerId,farmerId);

        service.process(event,"payment.refunded");
        assertEquals(ReservationStatus.RELEASED,reservation.getStatus());
        assertEquals(new BigDecimal("50.000"),stock.getAvailableKg());
    }

    @Test
    void shippedAndDeliveredFinalityIsLatched() {
        UUID orderId=UUID.randomUUID();
        var finalities=mock(OrderFinalityRepository.class);
        var reservations=mock(StockReservationRepository.class);
        var service=new InventoryService(mock(ProductStockRepository.class),reservations,
                mock(ReservationItemRepository.class),mock(ProcessedEventRepository.class),mock(OutboxRepository.class),
                RestClient.create(),mock(tools.jackson.databind.ObjectMapper.class),15,finalities);
        when(finalities.findById(orderId)).thenReturn(Optional.empty());
        var event=new MarketplaceEvent(UUID.randomUUID(),orderId,"order.status.changed",Instant.now(),List.of(),
                "SHIPPED",null,null);

        service.process(event,"order.status.changed");
        verify(finalities).save(any(OrderFinality.class));
    }
}
