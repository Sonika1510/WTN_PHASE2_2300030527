package edu.capstone.inventoryservice;

import edu.capstone.events.MarketplaceEvent;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryService {
    private static final BigDecimal CAPACITY_KG = new BigDecimal(InventoryRequests.MAX_KG);
    private static final String ORDER_CREATED = "order.created";
    private static final String PAYMENT_FAILED = "payment.failed";
    private static final String PAYMENT_COMPLETED = "payment.completed";
    private static final String PAYMENT_REFUNDED = "payment.refunded";
    private static final String ORDER_CANCELLED = "order.cancelled";
    private static final String ORDER_STATUS_CHANGED = "order.status.changed";

    private final ProductStockRepository stocks;
    private final StockReservationRepository reservations;
    private final ReservationItemRepository items;
    private final ProcessedEventRepository processedEvents;
    private final OutboxRepository outbox;
    private final RestClient productService;
    private final tools.jackson.databind.ObjectMapper objectMapper;
    private final Duration reservationDuration;
    private final OrderFinalityRepository finalities;

    public InventoryService(ProductStockRepository stocks, StockReservationRepository reservations,
            ReservationItemRepository items, ProcessedEventRepository processedEvents, OutboxRepository outbox,
            RestClient productService, tools.jackson.databind.ObjectMapper objectMapper,
            @Value("${inventory.reservation-minutes:15}") long reservationMinutes) {
        this.stocks = stocks;
        this.reservations = reservations;
        this.items = items;
        this.processedEvents = processedEvents;
        this.outbox = outbox;
        this.productService = productService;
        this.objectMapper = objectMapper;
        this.reservationDuration = Duration.ofMinutes(reservationMinutes);
        this.finalities = null;
    }

    @Autowired
    public InventoryService(ProductStockRepository stocks, StockReservationRepository reservations,
            ReservationItemRepository items, ProcessedEventRepository processedEvents, OutboxRepository outbox,
            RestClient productService, tools.jackson.databind.ObjectMapper objectMapper,
            @Value("${inventory.reservation-minutes:15}") long reservationMinutes,
            OrderFinalityRepository finalities) {
        this.stocks = stocks;
        this.reservations = reservations;
        this.items = items;
        this.processedEvents = processedEvents;
        this.outbox = outbox;
        this.productService = productService;
        this.objectMapper = objectMapper;
        this.reservationDuration = Duration.ofMinutes(reservationMinutes);
        this.finalities = finalities;
    }

    @Transactional
    public InventoryResponses.Stock correctStock(UUID farmerId, UUID productId, BigDecimal availableKg) {
        InventoryResponses.ProductOwner product;
        try {
            product = productService.get().uri("/products/{id}", productId)
                    .retrieve().body(InventoryResponses.ProductOwner.class);
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Active product not found");
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }
        if (product == null || !farmerId.equals(product.farmerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owning farmer can change stock");
        }
        var stock = stocks.findById(productId).orElseGet(() -> new ProductStock(productId, farmerId, BigDecimal.ZERO));
        if (!farmerId.equals(stock.getFarmerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owning farmer can change stock");
        }
        if (availableKg == null || availableKg.signum() < 0 || availableKg.compareTo(CAPACITY_KG) > 0
                || availableKg.stripTrailingZeros().scale() > 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "availableKg must be between 0 and " + InventoryRequests.MAX_KG + " in increments of 0.001 kg");
        }
        BigDecimal exactKg = availableKg.setScale(3);
        // Leave room for every outstanding reservation to be released into this versioned row.
        if (exactKg.add(stock.getReservedKg()).compareTo(CAPACITY_KG) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Available and reserved stock together exceed " + InventoryRequests.MAX_KG + " kg");
        }
        stock.correctAvailable(exactKg);
        return InventoryResponses.Stock.from(stocks.save(stock));
    }

    @Transactional(readOnly = true)
    public InventoryResponses.Stock getStock(UUID farmerId, UUID productId) {
        var stock = stocks.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock not found"));
        if (!farmerId.equals(stock.getFarmerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owning farmer can view this stock");
        }
        return InventoryResponses.Stock.from(stock);
    }

    @Transactional(readOnly = true)
    public InventoryResponses.BuyerStock getBuyerStock(UUID productId) {
        try {
            var product = productService.get().uri("/products/{id}", productId)
                    .retrieve().body(InventoryResponses.ProductOwner.class);
            if (product == null || !productId.equals(product.id())) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Active product not found");
            }
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Active product not found");
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }
        var stock = stocks.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock not found"));
        return new InventoryResponses.BuyerStock(stock.getProductId(), stock.getAvailableKg());
    }

    @Transactional
    public void process(MarketplaceEvent event, String topic) {
        if (event.eventId() == null || event.orderId() == null) {
            throw new IllegalArgumentException("Inventory events require eventId and orderId");
        }
        if (processedEvents.existsById(event.eventId())) return;
        processedEvents.save(new ProcessedEvent(event.eventId(), topic, Instant.now()));
        switch (topic) {
            case ORDER_CREATED -> reserve(event);
            case PAYMENT_FAILED -> releaseUnpaid(event.orderId());
            case ORDER_CANCELLED -> {
                markCancelledIfAbsent(event.orderId());
                releaseUnpaid(event.orderId());
            }
            case PAYMENT_COMPLETED -> capture(event.orderId());
            case PAYMENT_REFUNDED -> refundCaptured(event.orderId());
            case ORDER_STATUS_CHANGED -> markFinality(event);
            default -> throw new IllegalArgumentException("Unsupported inventory event: " + topic);
        }
    }

    @Transactional
    public void expire(UUID orderId, Instant now) {
        var reservation = reservations.findById(orderId).orElse(null);
        if (reservation == null || reservation.getStatus() != ReservationStatus.RESERVED
                || reservation.getExpiresAt().isAfter(now)) return;
        releaseItems(orderId);
        reservation.release();
        append(new MarketplaceEvent(UUID.randomUUID(), orderId, ORDER_CANCELLED, now,
                new ArrayList<>(), "Payment was not completed within 15 minutes", reservation.getBuyerId(), reservation.getFarmerId()));
    }

    private void reserve(MarketplaceEvent event) {
        if (finalities != null && finalities.existsById(event.orderId())) return;
        if (reservations.existsById(event.orderId())) return;
        var requested = aggregateItems(event.items());
        if (requested.isEmpty()) {
            append(new MarketplaceEvent(UUID.randomUUID(), event.orderId(), "stock.rejected", Instant.now(), event.items(),
                    "Order contains no valid stock items", event.buyerId(), event.farmerId()));
            return;
        }
        for (var entry : requested.entrySet()) {
            var stock = stocks.findById(entry.getKey()).orElse(null);
            if (stock == null || stock.getAvailableKg().compareTo(entry.getValue()) < 0) {
                append(new MarketplaceEvent(UUID.randomUUID(), event.orderId(), "stock.rejected", Instant.now(), event.items(),
                        "Insufficient stock", event.buyerId(), event.farmerId()));
                return;
            }
        }
        for (var entry : requested.entrySet()) {
            var stock = stocks.findById(entry.getKey()).orElseThrow();
            stock.reserve(entry.getValue());
        }
        var now = Instant.now();
        reservations.save(new StockReservation(event.orderId(), now, now.plus(reservationDuration), event.buyerId(), event.farmerId()));
        requested.forEach((productId, quantity) -> items.save(new ReservationItem(event.orderId(), productId, quantity)));
        append(new MarketplaceEvent(UUID.randomUUID(), event.orderId(), "stock.reserved", now, event.items(),
                null, event.buyerId(), event.farmerId()));
    }

    private Map<UUID, BigDecimal> aggregateItems(java.util.List<MarketplaceEvent.Item> orderItems) {
        var requested = new TreeMap<UUID, BigDecimal>();
        for (var item : orderItems) {
            if (item.productId() == null || item.quantityKg() == null || item.quantityKg().signum() <= 0) {
                return Map.of();
            }
            requested.merge(item.productId(), item.quantityKg(), BigDecimal::add);
        }
        return requested;
    }

    private void releaseUnpaid(UUID orderId) {
        var reservation = reservations.findById(orderId).orElse(null);
        if (reservation == null || reservation.getStatus() == ReservationStatus.RELEASED) return;
        if (reservation.getStatus() == ReservationStatus.RESERVED) {
            releaseItems(orderId);
            reservation.release();
        }
    }

    private void refundCaptured(UUID orderId) {
        if (finalities != null) {
            var finality = finalities.findById(orderId).orElse(null);
            if (finality != null && ("SHIPPED".equals(finality.getStatus()) || "DELIVERED".equals(finality.getStatus()))) {
                return;
            }
        }
        var reservation = reservations.findById(orderId).orElse(null);
        if (reservation == null || reservation.getStatus() != ReservationStatus.CAPTURED) return;
        restoreCapturedItems(orderId);
        reservation.release();
    }

    private void restoreCapturedItems(UUID orderId) {
        var reservationItems = items.findByOrderIdOrderByProductId(orderId);
        var loaded = new TreeMap<UUID, ProductStock>();
        for (var item : reservationItems) {
            var stock = stocks.findById(item.getProductId()).orElse(null);
            if (stock != null) {
                if (stock.getAvailableKg().add(stock.getReservedKg()).add(item.getQuantityKg()).compareTo(CAPACITY_KG) > 0) {
                    throw new IllegalStateException(
                            "Restoring captured stock for order " + orderId + " exceeds " + InventoryRequests.MAX_KG + " kg");
                }
                loaded.put(item.getProductId(), stock);
            }
        }
        for (var item : reservationItems) {
            var stock = loaded.get(item.getProductId());
            if (stock != null) {
                stock.restoreCaptured(item.getQuantityKg());
            }
        }
    }

    private void releaseItems(UUID orderId) {
        for (var item : items.findByOrderIdOrderByProductId(orderId)) {
            stocks.findById(item.getProductId()).ifPresent(stock -> stock.release(item.getQuantityKg()));
        }
    }

    private void capture(UUID orderId) {
        var reservation = reservations.findById(orderId).orElse(null);
        if (reservation == null || reservation.getStatus() != ReservationStatus.RESERVED) return;
        for (var item : items.findByOrderIdOrderByProductId(orderId)) {
            stocks.findById(item.getProductId()).ifPresent(stock -> stock.capture(item.getQuantityKg()));
        }
        reservation.capture();
    }

    private void markFinality(MarketplaceEvent event) {
        if (finalities == null || event.reason() == null) return;
        if ("CANCELLED".equals(event.reason())) {
            markCancelledIfAbsent(event.orderId());
            return;
        }
        if (!"SHIPPED".equals(event.reason()) && !"DELIVERED".equals(event.reason())) return;
        if (finalities.findById(event.orderId()).isEmpty()) {
            finalities.save(new OrderFinality(event.orderId(), event.reason(), Instant.now()));
        }
    }

    private void markCancelledIfAbsent(UUID orderId) {
        if (finalities != null && finalities.findById(orderId).isEmpty()) {
            finalities.save(new OrderFinality(orderId, "CANCELLED", Instant.now()));
        }
    }

    private void append(MarketplaceEvent event) {
        outbox.save(new OutboxMessage(event.eventId(), event.type(), objectMapper.writeValueAsString(event), Instant.now()));
    }
}
