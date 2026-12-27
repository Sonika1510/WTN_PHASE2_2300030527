package edu.capstone.events;

import java.time.Instant;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record MarketplaceEvent(UUID eventId, UUID orderId, String type, Instant occurredAt,
        List<Item> items, String reason, UUID buyerId, UUID farmerId) {
    public MarketplaceEvent(String type, UUID orderId) {
        this(UUID.randomUUID(), orderId, type, Instant.now(), List.of(), null, null, null);
    }

    public MarketplaceEvent(String type, UUID orderId, List<Item> items, String reason) {
        this(UUID.randomUUID(), orderId, type, Instant.now(), items, reason, null, null);
    }

    public MarketplaceEvent(UUID eventId, UUID orderId, String type, Instant occurredAt, List<Item> items, String reason) {
        this(eventId, orderId, type, occurredAt, items, reason, null, null);
    }

    public record Item(UUID productId, BigDecimal quantityKg) {}

    public MarketplaceEvent {
        items = items == null ? List.of() : List.copyOf(items);
    }
}
