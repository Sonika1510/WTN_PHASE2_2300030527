package edu.capstone.orderservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(properties = {
        "services.product.url=http://127.0.0.1:1",
        "spring.kafka.listener.auto-startup=false",
        "orders.outbox.enabled=false"
})
class OrderDatabaseConsistencyTest {
    @Autowired OrderService service;
    @Autowired CartItemRepository carts;
    @Autowired OrderRepository orders;
    @Autowired OrderLineRepository lines;
    @Autowired TimelineRepository timeline;
    @Autowired ProcessedOrderEventRepository processed;
    @Autowired OrderOutboxRepository outbox;

    @BeforeEach
    void clear() {
        outbox.deleteAll();
        processed.deleteAll();
        timeline.deleteAll();
        lines.deleteAll();
        orders.deleteAll();
        carts.deleteAll();
    }

    @Test
    void emptyCheckoutDoesNotChangeDatabase() {
        UUID buyer = UUID.randomUUID();
        assertThrows(ResponseStatusException.class, () -> service.checkout(buyer, "RETAILER"));
        assertEquals(0, carts.count());
        assertEquals(0, orders.count());
        assertEquals(0, lines.count());
        assertEquals(0, timeline.count());
        assertEquals(0, outbox.count());
    }

    @Test
    void unavailableProductLeavesCartAndAllOrderTablesUnchanged() {
        UUID buyer = UUID.randomUUID();
        UUID product = UUID.randomUUID();
        carts.save(new CartItem(buyer, product, new BigDecimal("2.500")));

        assertThrows(ResponseStatusException.class, () -> service.checkout(buyer, "RETAILER"));

        assertEquals(1, carts.count());
        assertEquals(0, orders.count());
        assertEquals(0, lines.count());
        assertEquals(0, timeline.count());
        assertEquals(0, outbox.count());
    }
}
