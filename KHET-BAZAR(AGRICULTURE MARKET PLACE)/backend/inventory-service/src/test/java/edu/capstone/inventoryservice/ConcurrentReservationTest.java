package edu.capstone.inventoryservice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.capstone.events.MarketplaceEvent;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ConcurrentReservationTest {
    @Autowired InventoryEventHandler handler;
    @Autowired ProductStockRepository stocks;
    @Autowired StockReservationRepository reservations;
    @Autowired ReservationItemRepository items;
    @Autowired ProcessedEventRepository processedEvents;
    @Autowired OutboxRepository outbox;

    @BeforeEach
    void clearDatabase() {
        outbox.deleteAll();
        processedEvents.deleteAll();
        items.deleteAll();
        reservations.deleteAll();
        stocks.deleteAll();
    }

    @Test
    void concurrentOrdersCannotReserveMoreThanAvailableStock() throws Exception {
        var productId = UUID.randomUUID();
        stocks.saveAndFlush(new ProductStock(productId, UUID.randomUUID(), new BigDecimal("5.000")));
        var start = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var first = pool.submit(() -> reserveWhenStarted(start, productId));
            var second = pool.submit(() -> reserveWhenStarted(start, productId));
            start.countDown();
            first.get(20, TimeUnit.SECONDS);
            second.get(20, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }

        var stock = stocks.findById(productId).orElseThrow();
        assertEquals(new BigDecimal("1.000"), stock.getAvailableKg());
        assertEquals(new BigDecimal("4.000"), stock.getReservedKg());
        assertEquals(1, outbox.countByTopic("stock.reserved"));
        assertEquals(1, outbox.countByTopic("stock.rejected"));
    }

    private void reserveWhenStarted(CountDownLatch start, UUID productId) {
        try {
            start.await();
            var orderId = UUID.randomUUID();
            var event = new MarketplaceEvent(UUID.randomUUID(), orderId, "order.created", Instant.now(),
                    List.of(new MarketplaceEvent.Item(productId, new BigDecimal("4.000"))), null);
            handler.handle(event, "order.created");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        }
    }
}
