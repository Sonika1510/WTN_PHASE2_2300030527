package edu.capstone.inventoryservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import edu.capstone.events.MarketplaceEvent;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

class InventoryLifecycleAndVisibilityTest {
    @Test
    void shippedFinalityBlocksLateRefundRestoration() {
        UUID orderId = UUID.randomUUID(), productId = UUID.randomUUID(), buyerId = UUID.randomUUID(), farmerId = UUID.randomUUID();
        var stocks = mock(ProductStockRepository.class);
        var reservations = mock(StockReservationRepository.class);
        var items = mock(ReservationItemRepository.class);
        var processed = mock(ProcessedEventRepository.class);
        var finalities = mock(OrderFinalityRepository.class);
        var stock = new ProductStock(productId, farmerId, new BigDecimal("50.000"));
        stock.reserve(new BigDecimal("10.000"));
        stock.capture(new BigDecimal("10.000"));
        var reservation = new StockReservation(orderId, Instant.now(), Instant.now().plusSeconds(900), buyerId, farmerId);
        reservation.capture();

        when(finalities.findById(orderId)).thenReturn(Optional.of(new OrderFinality(orderId, "SHIPPED", Instant.now())));
        when(reservations.findById(orderId)).thenReturn(Optional.of(reservation));

        var service = new InventoryService(stocks, reservations, items, processed, mock(OutboxRepository.class),
                RestClient.create(), new ObjectMapper(), 15, finalities);

        service.process(new MarketplaceEvent(UUID.randomUUID(), orderId, "payment.refunded", Instant.now(), List.of(),
                "late refund", buyerId, farmerId), "payment.refunded");

        assertEquals(ReservationStatus.CAPTURED, reservation.getStatus());
        assertEquals(new BigDecimal("40.000"), stock.getAvailableKg());
        verify(stocks, never()).findById(any());
    }

    @Test
    void refundRestorationExceedingCapacityThrowsAndLeavesStateUnchanged() {
        UUID orderId = UUID.randomUUID(), productId = UUID.randomUUID(), buyerId = UUID.randomUUID(), farmerId = UUID.randomUUID();
        var stocks = mock(ProductStockRepository.class);
        var reservations = mock(StockReservationRepository.class);
        var items = mock(ReservationItemRepository.class);
        var processed = mock(ProcessedEventRepository.class);
        var finalities = mock(OrderFinalityRepository.class);

        var stock = new ProductStock(productId, farmerId, new BigDecimal("999999999.998"));
        var reservation = new StockReservation(orderId, Instant.now(), Instant.now().plusSeconds(900), buyerId, farmerId);
        reservation.capture();

        when(finalities.findById(orderId)).thenReturn(Optional.empty());
        when(reservations.findById(orderId)).thenReturn(Optional.of(reservation));
        when(items.findByOrderIdOrderByProductId(orderId)).thenReturn(List.of(
                new ReservationItem(orderId, productId, new BigDecimal("3.000"))));
        when(stocks.findById(productId)).thenReturn(Optional.of(stock));

        var service = new InventoryService(stocks, reservations, items, processed, mock(OutboxRepository.class),
                RestClient.create(), new ObjectMapper(), 15, finalities);

        assertThrows(IllegalStateException.class, () -> service.process(
                new MarketplaceEvent(UUID.randomUUID(), orderId, "payment.refunded", Instant.now(), List.of(),
                        "refund overflow", buyerId, farmerId),
                "payment.refunded"));

        assertEquals(new BigDecimal("999999999.998"), stock.getAvailableKg());
        assertEquals(ReservationStatus.CAPTURED, reservation.getStatus());
    }

    @Test
    void earlyCancellationPreventsDelayedOrderCreatedFromReservingStock() {
        UUID orderId = UUID.randomUUID(), productId = UUID.randomUUID(), buyerId = UUID.randomUUID(), farmerId = UUID.randomUUID();
        var stocks = mock(ProductStockRepository.class);
        var reservations = mock(StockReservationRepository.class);
        var items = mock(ReservationItemRepository.class);
        var processed = mock(ProcessedEventRepository.class);
        var outbox = mock(OutboxRepository.class);
        var finalities = mock(OrderFinalityRepository.class);

        when(finalities.findById(orderId)).thenReturn(Optional.empty());
        when(finalities.existsById(orderId)).thenReturn(true);

        var service = new InventoryService(stocks, reservations, items, processed, outbox,
                RestClient.create(), new ObjectMapper(), 15, finalities);

        service.process(new MarketplaceEvent(UUID.randomUUID(), orderId, "order.cancelled", Instant.now(), List.of(),
                "Buyer cancelled unpaid order", buyerId, farmerId), "order.cancelled");
        verify(finalities).save(any(OrderFinality.class));

        service.process(new MarketplaceEvent(UUID.randomUUID(), orderId, "order.created", Instant.now(),
                List.of(new MarketplaceEvent.Item(productId, new BigDecimal("5.000"))),
                null, buyerId, farmerId), "order.created");
        verify(reservations, never()).save(any());
        verify(outbox, never()).save(any());
    }

    @Test
    void buyerVisibilityReturnsAvailableKgOnlyForActiveProduct() {
        UUID productId = UUID.randomUUID(), farmerId = UUID.randomUUID();
        var stocks = mock(ProductStockRepository.class);
        var stock = new ProductStock(productId, farmerId, new BigDecimal("42.500"));
        when(stocks.findById(productId)).thenReturn(Optional.of(stock));

        var builder = RestClient.builder().baseUrl("http://product.invalid");
        var server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://product.invalid/products/" + productId)).andRespond(withSuccess(
                "{\"id\":\"" + productId + "\",\"farmerId\":\"" + farmerId + "\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://product.invalid/products/" + productId)).andRespond(withStatus(HttpStatus.NOT_FOUND));

        var service = new InventoryService(stocks, mock(StockReservationRepository.class),
                mock(ReservationItemRepository.class), mock(ProcessedEventRepository.class), mock(OutboxRepository.class),
                builder.build(), new ObjectMapper(), 15, mock(OrderFinalityRepository.class));

        var buyerStock = service.getBuyerStock(productId);
        assertEquals(productId, buyerStock.productId());
        assertEquals(new BigDecimal("42.500"), buyerStock.availableKg());

        var ex = assertThrows(ResponseStatusException.class, () -> service.getBuyerStock(productId));
        assertEquals(404, ex.getStatusCode().value());
        server.verify();
    }
}
