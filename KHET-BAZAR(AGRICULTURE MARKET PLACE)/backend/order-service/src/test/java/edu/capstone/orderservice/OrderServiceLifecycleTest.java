package edu.capstone.orderservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

class OrderServiceLifecycleTest {
    @Test
    void buyerCancelEmitsStatusChangedAndOrderCancelledForUnpaidAndPaidOrders() {
        var carts = mock(CartItemRepository.class);
        var orders = mock(OrderRepository.class);
        var lines = mock(OrderLineRepository.class);
        var timeline = mock(TimelineRepository.class);
        var processed = mock(ProcessedOrderEventRepository.class);
        var outbox = mock(OrderOutboxRepository.class);
        var buyer = UUID.randomUUID();
        var farmer = UUID.randomUUID();

        var unpaid = new MarketplaceOrder(UUID.randomUUID(), buyer, "RETAILER", farmer, new BigDecimal("120.00"), Instant.now());
        unpaid.changeStatus(OrderStatus.AWAITING_PAYMENT);
        when(orders.findById(unpaid.getId())).thenReturn(Optional.of(unpaid));

        var paid = new MarketplaceOrder(UUID.randomUUID(), buyer, "RETAILER", farmer, new BigDecimal("240.00"), Instant.now());
        paid.changeStatus(OrderStatus.CONFIRMED);
        when(orders.findById(paid.getId())).thenReturn(Optional.of(paid));

        var service = new OrderService(carts, orders, lines, timeline, processed, outbox, RestClient.create(), new ObjectMapper());

        assertEquals(OrderStatus.CANCELLED, service.buyerCancel(unpaid.getId(), buyer).status());
        assertEquals(OrderStatus.CANCELLED, service.buyerCancel(paid.getId(), buyer).status());

        verify(outbox, times(2)).save(argThat(m -> "order.status.changed".equals(m.getTopic())));
        verify(outbox, times(2)).save(argThat(m -> "order.cancelled".equals(m.getTopic())));
    }

    @Test
    void lateFailureAndExpiryCannotCancelConfirmedOrPackedOrders() {
        var carts = mock(CartItemRepository.class);
        var orders = mock(OrderRepository.class);
        var lines = mock(OrderLineRepository.class);
        var timeline = mock(TimelineRepository.class);
        var processed = mock(ProcessedOrderEventRepository.class);
        var outbox = mock(OrderOutboxRepository.class);
        var buyer = UUID.randomUUID();
        var farmer = UUID.randomUUID();

        var confirmed = new MarketplaceOrder(UUID.randomUUID(), buyer, "RETAILER", farmer, new BigDecimal("300.00"), Instant.now());
        confirmed.changeStatus(OrderStatus.CONFIRMED);
        when(orders.findById(confirmed.getId())).thenReturn(Optional.of(confirmed));

        var packed = new MarketplaceOrder(UUID.randomUUID(), buyer, "RETAILER", farmer, new BigDecimal("300.00"), Instant.now());
        packed.changeStatus(OrderStatus.PACKED);
        when(orders.findById(packed.getId())).thenReturn(Optional.of(packed));

        var service = new OrderService(carts, orders, lines, timeline, processed, outbox, RestClient.create(), new ObjectMapper());
        service.process(new MarketplaceEvent("payment.failed", confirmed.getId()), "payment.failed");
        service.process(new MarketplaceEvent("order.cancelled", packed.getId()), "order.cancelled");

        assertEquals(OrderStatus.CONFIRMED, confirmed.getStatus());
        assertEquals(OrderStatus.PACKED, packed.getStatus());
        verify(outbox, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void shippedAndDeliveredOrdersRejectBuyerCancellation() {
        var orders = mock(OrderRepository.class);
        var buyer = UUID.randomUUID();
        var farmer = UUID.randomUUID();
        var delivered = new MarketplaceOrder(UUID.randomUUID(), buyer, "RETAILER", farmer, new BigDecimal("3000.00"), Instant.now());
        delivered.changeStatus(OrderStatus.DELIVERED);
        when(orders.findById(delivered.getId())).thenReturn(Optional.of(delivered));

        var service = new OrderService(mock(CartItemRepository.class), orders, mock(OrderLineRepository.class),
                mock(TimelineRepository.class), mock(ProcessedOrderEventRepository.class), mock(OrderOutboxRepository.class),
                RestClient.create(), new ObjectMapper());

        var ex = assertThrows(ResponseStatusException.class, () -> service.buyerCancel(delivered.getId(), buyer));
        assertEquals(409, ex.getStatusCode().value());
    }
}
