package edu.capstone.orderservice;

import edu.capstone.events.MarketplaceEvent;
import edu.capstone.events.MarketplaceEvent.Item;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

@Service
public class OrderService {
   private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyy-MM").withZone(ZoneOffset.UTC);
   private final CartItemRepository carts;
   private final OrderRepository orders;
   private final OrderLineRepository lines;
   private final TimelineRepository timeline;
   private final ProcessedOrderEventRepository processed;
   private final OrderOutboxRepository outbox;
   private final RestClient products;
   private final ObjectMapper json;

   public OrderService(
      CartItemRepository carts,
      OrderRepository orders,
      OrderLineRepository lines,
      TimelineRepository timeline,
      ProcessedOrderEventRepository processed,
      OrderOutboxRepository outbox,
      RestClient products,
      ObjectMapper json
   ) {
      this.carts = carts;
      this.orders = orders;
      this.lines = lines;
      this.timeline = timeline;
      this.processed = processed;
      this.outbox = outbox;
      this.products = products;
      this.json = json;
   }

   @Transactional
   public List<OrderResponses.CartLine> add(UUID buyerId, UUID productId, BigDecimal quantity) {
      CartItem item = this.carts.findByBuyerIdAndProductId(buyerId, productId).orElse(null);
      if (item == null) {
         this.carts.save(new CartItem(buyerId, productId, quantity));
      } else {
         item.setQuantity(item.getQuantityKg().add(quantity));
      }

      return this.cart(buyerId);
   }

   @Transactional
   public List<OrderResponses.CartLine> update(UUID buyerId, UUID productId, BigDecimal quantity) {
      CartItem item = this.carts
         .findByBuyerIdAndProductId(buyerId, productId)
         .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
      item.setQuantity(quantity);
      return this.cart(buyerId);
   }

   @Transactional
   public List<OrderResponses.CartLine> remove(UUID buyerId, UUID productId) {
      this.carts.findByBuyerIdAndProductId(buyerId, productId).ifPresent(this.carts::delete);
      return this.cart(buyerId);
   }

   @Transactional(readOnly = true)
   public List<OrderResponses.CartLine> cart(UUID buyerId) {
      return this.carts.findByBuyerIdOrderById(buyerId).stream().map(item -> new OrderResponses.CartLine(item.getProductId(), item.getQuantityKg())).toList();
   }

   @Transactional
   public List<OrderResponses.Order> checkout(UUID buyerId, String buyerRole) {
      List<CartItem> cartItems = this.carts.findByBuyerIdOrderById(buyerId);
      if (cartItems.isEmpty()) {
         throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
      }

      Map<UUID, List<OrderService.CheckoutLine>> byFarmer = new LinkedHashMap<>();

      for (CartItem cart : cartItems) {
         ProductSnapshot product;
         try {
            product = (ProductSnapshot)this.products.get().uri("/products/{id}", new Object[]{cart.getProductId()}).retrieve().body(ProductSnapshot.class);
         } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product " + cart.getProductId() + " is unavailable");
         }

         if (product == null || product.pricePerKg() == null || product.farmerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product details are incomplete");
         }

         if (cart.getQuantityKg().compareTo(product.minimumOrderQuantityKg()) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity is below product minimum for " + product.name());
         }

         byFarmer.computeIfAbsent(product.farmerId(), ignored -> new ArrayList<>()).add(new OrderService.CheckoutLine(product, cart.getQuantityKg()));
      }

      ArrayList<MarketplaceOrder> created = new ArrayList<>();
      Instant now = Instant.now();

      for (Entry<UUID, List<OrderService.CheckoutLine>> group : byFarmer.entrySet()) {
         UUID orderId = UUID.randomUUID();
         BigDecimal total = BigDecimal.ZERO;

         for (OrderService.CheckoutLine line : group.getValue()) {
            total = total.add(line.product.pricePerKg().multiply(line.quantity).setScale(2, RoundingMode.HALF_UP));
         }

         MarketplaceOrder order = (MarketplaceOrder)this.orders.save(new MarketplaceOrder(orderId, buyerId, buyerRole, group.getKey(), total, now));
         ArrayList<Item> eventItems = new ArrayList<>();

         for (OrderService.CheckoutLine line : group.getValue()) {
            this.lines.save(new OrderLine(orderId, line.product.id(), line.product.name(), line.quantity, line.product.pricePerKg()));
            eventItems.add(new Item(line.product.id(), line.quantity));
         }

         this.timeline.save(new OrderTimelineEntry(orderId, OrderStatus.PENDING_STOCK, now, "Order placed"));
         this.append(new MarketplaceEvent(UUID.randomUUID(), orderId, "order.created", now, eventItems, null, buyerId, group.getKey()));
         created.add(order);
      }

      this.carts.deleteByBuyerId(buyerId);
      return created.stream().map(this::response).toList();
   }

   @Transactional(readOnly = true)
   public List<OrderResponses.Order> buyerOrders(UUID buyerId) {
      return this.orders.findByBuyerIdOrderByCreatedAtDesc(buyerId).stream().map(this::response).toList();
   }

   @Transactional(readOnly = true)
   public List<OrderResponses.Order> farmerOrders(UUID farmerId) {
      return this.orders.findByFarmerIdOrderByCreatedAtDesc(farmerId).stream().map(this::response).toList();
   }

   @Transactional(readOnly = true)
   public OrderResponses.Order get(UUID orderId, UUID userId, String role) {
      MarketplaceOrder order = (MarketplaceOrder)this.orders
         .findById(orderId)
         .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
      if (order.getBuyerId().equals(userId) || "FARMER".equals(role) && order.getFarmerId().equals(userId)) {
         return this.response(order);
      } else {
         throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Order does not belong to this user");
      }
   }

   @Transactional
   public OrderResponses.Order farmerStatus(UUID orderId, UUID farmerId, OrderStatus next) {
      MarketplaceOrder order = (MarketplaceOrder)this.orders
         .findById(orderId)
         .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
      if (!order.getFarmerId().equals(farmerId)) {
         throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Order belongs to another farmer");
      }

      OrderStatus expected = switch (next) {
         case PACKED -> OrderStatus.CONFIRMED;
         case SHIPPED -> OrderStatus.PACKED;
         case DELIVERED -> OrderStatus.SHIPPED;
         default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Farmers can only set PACKED, SHIPPED, or DELIVERED");
      };
      if (order.getStatus() != expected) {
         throw new ResponseStatusException(HttpStatus.CONFLICT, "Order must be " + expected + " before " + next);
      }

      this.transition(order, next, "Farmer updated order status");
      return this.response(order);
   }

   @Transactional
   public OrderResponses.Order buyerCancel(UUID orderId, UUID buyerId) {
      MarketplaceOrder order = this.orders.findById(orderId)
         .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
      if (!order.getBuyerId().equals(buyerId)) {
         throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the order buyer can cancel");
      }
      if (order.getStatus() == OrderStatus.CANCELLED) {
         return this.response(order);
      }
      if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
         throw new ResponseStatusException(HttpStatus.CONFLICT, "Order can no longer be cancelled after shipment");
      }
      if (order.getStatus() != OrderStatus.PENDING_STOCK
            && order.getStatus() != OrderStatus.AWAITING_PAYMENT
            && order.getStatus() != OrderStatus.CONFIRMED
            && order.getStatus() != OrderStatus.PACKED) {
         throw new ResponseStatusException(HttpStatus.CONFLICT, "Order cannot be cancelled in its current state");
      }
      boolean wasPaid = this.paidStatus(order.getStatus());
      this.transition(order, OrderStatus.CANCELLED,
         wasPaid
            ? "Buyer cancellation accepted; simulated refund required"
            : "Buyer cancelled unpaid order");
      this.append(new MarketplaceEvent(UUID.randomUUID(), order.getId(), "order.cancelled", Instant.now(), List.of(),
         wasPaid ? "Buyer cancelled paid order" : "Buyer cancelled unpaid order", order.getBuyerId(), order.getFarmerId()));
      return this.response(order);
   }

   @Transactional
   public void process(MarketplaceEvent event, String topic) {
      if (event.eventId() != null && event.orderId() != null) {
         if (!this.processed.existsById(event.eventId())) {
            this.processed.save(new ProcessedOrderEvent(event.eventId(), topic, Instant.now()));
            MarketplaceOrder order = (MarketplaceOrder)this.orders.findById(event.orderId()).orElse(null);
            if (order != null) {
               switch (topic) {
                  case "stock.reserved":
                     if (order.getStatus() == OrderStatus.PENDING_STOCK) {
                        this.transition(order, OrderStatus.AWAITING_PAYMENT, "Stock reserved");
                     }
                     break;
                  case "stock.rejected":
                  case "payment.failed":
                  case "order.cancelled":
                     if (order.getStatus() == OrderStatus.PENDING_STOCK
                           || order.getStatus() == OrderStatus.AWAITING_PAYMENT) {
                        this.transition(order, OrderStatus.CANCELLED, event.reason() == null ? "Order cancelled" : event.reason());
                     }
                     break;
                  case "payment.completed":
                     if (order.getStatus() == OrderStatus.AWAITING_PAYMENT) {
                        this.transition(order, OrderStatus.CONFIRMED, "Payment completed");
                     }
                     break;
                  default:
                     throw new IllegalArgumentException("Unsupported order event: " + topic);
               }
            }
         }
      } else {
         throw new IllegalArgumentException("Order events require eventId and orderId");
      }
   }

   @Transactional(readOnly = true)
   public OrderResponses.FarmerReport report(UUID farmerId) {
      List<MarketplaceOrder> farmerOrders = this.orders.findByFarmerIdOrderByCreatedAtDesc(farmerId);
      EnumMap<OrderStatus, Long> byStatus = new EnumMap<>(OrderStatus.class);

      for (OrderStatus status : OrderStatus.values()) {
         byStatus.put(status, farmerOrders.stream().filter(o -> o.getStatus() == status).count());
      }

      BigDecimal revenue = BigDecimal.ZERO;
      TreeMap<String, BigDecimal> monthly = new TreeMap<>();
      LinkedHashMap<UUID, OrderService.ProductTotals> productTotals = new LinkedHashMap<>();
      List<UUID> ids = farmerOrders.stream().map(MarketplaceOrder::getId).toList();
      Map<UUID, List<OrderLine>> lineGroups = this.lines.findByOrderIdIn(ids).stream().collect(Collectors.groupingBy(OrderLine::getOrderId));

      for (MarketplaceOrder order : farmerOrders) {
         if (this.paidStatus(order.getStatus())) {
            revenue = revenue.add(order.getTotal());
            String month = MONTH.format(order.getCreatedAt());
            monthly.merge(month, order.getTotal(), BigDecimal::add);

            for (OrderLine line : lineGroups.getOrDefault(order.getId(), List.of())) {
               OrderService.ProductTotals total = productTotals.computeIfAbsent(
                  line.getProductId(), key -> new OrderService.ProductTotals(key, line.getProductName())
               );
               total.quantity = total.quantity.add(line.getQuantityKg());
               total.revenue = total.revenue.add(line.getSubtotal());
            }
         }
      }

      List<OrderResponses.TopProduct> top = productTotals.values()
         .stream()
         .sorted(Comparator.<OrderService.ProductTotals, BigDecimal>comparing(p -> p.revenue).reversed())
         .limit(10L)
         .map(p -> new OrderResponses.TopProduct(p.id, p.name, p.quantity, p.revenue))
         .toList();
      List<OrderResponses.MonthlySale> months = monthly.entrySet().stream().map(e -> new OrderResponses.MonthlySale(e.getKey(), e.getValue())).toList();
      return new OrderResponses.FarmerReport(revenue, byStatus, months, top);
   }

   @Transactional(readOnly = true)
   public String reportCsv(UUID farmerId) {
      OrderResponses.FarmerReport report = this.report(farmerId);
      StringBuilder csv = new StringBuilder("section,name,value,quantity_kg\r\n");
      csv.append("summary,totalRevenue,").append(report.totalRevenue()).append(",\r\n");
      report.ordersByStatus().forEach((status, count) -> csv.append("ordersByStatus,").append(status).append(',').append(count).append(",\r\n"));

      for (OrderResponses.MonthlySale month : report.monthlySales()) {
         csv.append("monthlySales,").append(month.month()).append(',').append(month.revenue()).append(",\r\n");
      }

      for (OrderResponses.TopProduct product : report.topProducts()) {
         csv.append("topProducts,")
            .append(this.csvEscape(product.productName()))
            .append(',')
            .append(product.revenue())
            .append(',')
            .append(product.quantityKg())
            .append("\r\n");
      }

      return csv.toString();
   }

   private void transition(MarketplaceOrder order, OrderStatus next, String note) {
      order.changeStatus(next);
      Instant now = Instant.now();
      this.timeline.save(new OrderTimelineEntry(order.getId(), next, now, note));
      this.append(
         new MarketplaceEvent(UUID.randomUUID(), order.getId(), "order.status.changed", now, List.of(), next.name(), order.getBuyerId(), order.getFarmerId())
      );
   }

   private void append(MarketplaceEvent event) {
      this.outbox.save(new OrderOutboxMessage(event.eventId(), event.type(), this.json.writeValueAsString(event), Instant.now()));
   }

   private OrderResponses.Order response(MarketplaceOrder order) {
      List<OrderResponses.Line> orderLines = this.lines
         .findByOrderId(order.getId())
         .stream()
         .map(line -> new OrderResponses.Line(line.getProductId(), line.getProductName(), line.getQuantityKg(), line.getPricePerKg(), line.getSubtotal()))
         .toList();
      List<OrderResponses.Timeline> events = this.timeline
         .findByOrderIdOrderByOccurredAt(order.getId())
         .stream()
         .map(e -> new OrderResponses.Timeline(e.getStatus(), e.getOccurredAt(), e.getNote()))
         .toList();
      return new OrderResponses.Order(
         order.getId(), order.getBuyerId(), order.getFarmerId(), order.getTotal(), order.getStatus(), order.getCreatedAt(), orderLines, events
      );
   }

   private boolean paidStatus(OrderStatus status) {
      return status == OrderStatus.CONFIRMED || status == OrderStatus.PACKED || status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED;
   }

   private String csvEscape(String value) {
      if (value.indexOf(',') < 0 && value.indexOf('"') < 0 && value.indexOf('\r') < 0 && value.indexOf('\n') < 0) {
         return value;
      }
      return "\"" + value.replace("\"", "\"\"") + "\"";
   }

   private record CheckoutLine(ProductSnapshot product, BigDecimal quantity) {
   }

   private static final class ProductTotals {
      private final UUID id;
      private final String name;
      private BigDecimal quantity = BigDecimal.ZERO;
      private BigDecimal revenue = BigDecimal.ZERO;

      private ProductTotals(UUID id, String name) {
         this.id = id;
         this.name = name;
      }
   }
}
