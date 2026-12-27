package edu.capstone.orderservice;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseEntity.BodyBuilder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping
public class OrderController {
   private final OrderService service;

   public OrderController(OrderService service) {
      this.service = service;
   }

   @GetMapping("/cart")
   @PreAuthorize("hasAnyRole('CUSTOMER', 'RETAILER', 'WHOLESALER')")
   public List<OrderResponses.CartLine> cart(@RequestHeader("X-User-Id") UUID buyerId, @RequestHeader("X-User-Role") String role) {
      this.requireBuyer(role);
      return this.service.cart(buyerId);
   }

   @PostMapping("/cart/items")
   @PreAuthorize("hasAnyRole('CUSTOMER', 'RETAILER', 'WHOLESALER')")
   public List<OrderResponses.CartLine> add(
      @RequestHeader("X-User-Id") UUID buyerId, @RequestHeader("X-User-Role") String role, @Valid @RequestBody OrderRequests.AddCartItem request
   ) {
      this.requireBuyer(role);
      return this.service.add(buyerId, request.productId(), request.quantityKg());
   }

   @PutMapping("/cart/items/{productId}")
   @PreAuthorize("hasAnyRole('CUSTOMER', 'RETAILER', 'WHOLESALER')")
   public List<OrderResponses.CartLine> update(
      @RequestHeader("X-User-Id") UUID buyerId,
      @RequestHeader("X-User-Role") String role,
      @PathVariable("productId") UUID productId,
      @Valid @RequestBody OrderRequests.Quantity request
   ) {
      this.requireBuyer(role);
      return this.service.update(buyerId, productId, request.quantityKg());
   }

   @DeleteMapping("/cart/items/{productId}")
   @PreAuthorize("hasAnyRole('CUSTOMER', 'RETAILER', 'WHOLESALER')")
   public List<OrderResponses.CartLine> remove(
      @RequestHeader("X-User-Id") UUID buyerId, @RequestHeader("X-User-Role") String role, @PathVariable("productId") UUID productId
   ) {
      this.requireBuyer(role);
      return this.service.remove(buyerId, productId);
   }

   @PostMapping("/orders/checkout")
   @PreAuthorize("hasAnyRole('CUSTOMER', 'RETAILER', 'WHOLESALER')")
   public List<OrderResponses.Order> checkout(@RequestHeader("X-User-Id") UUID buyerId, @RequestHeader("X-User-Role") String role) {
      this.requireBuyer(role);
      return this.service.checkout(buyerId, role);
   }

   @GetMapping("/orders")
   @PreAuthorize("hasAnyRole('CUSTOMER', 'RETAILER', 'WHOLESALER', 'FARMER')")
   public List<OrderResponses.Order> orders(@RequestHeader("X-User-Id") UUID userId, @RequestHeader("X-User-Role") String role) {
      if ("FARMER".equals(role)) {
         throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use the farmer report or order detail endpoints");
      } else {
         return this.service.buyerOrders(userId);
      }
   }

   @GetMapping("/orders/farmer")
   @PreAuthorize("hasRole('FARMER')")
   public List<OrderResponses.Order> farmerOrders(@RequestHeader("X-User-Id") UUID farmerId, @RequestHeader("X-User-Role") String role) {
      this.requireFarmer(role);
      return this.service.farmerOrders(farmerId);
   }

   @GetMapping("/orders/{orderId}")
   @PreAuthorize("hasAnyRole('CUSTOMER', 'RETAILER', 'WHOLESALER', 'FARMER')")
   public OrderResponses.Order get(@RequestHeader("X-User-Id") UUID userId, @RequestHeader("X-User-Role") String role, @PathVariable("orderId") UUID orderId) {
      return this.service.get(orderId, userId, role);
   }

   @PostMapping("/orders/{orderId}/cancel")
   @PreAuthorize("hasAnyRole('CUSTOMER', 'RETAILER', 'WHOLESALER')")
   public OrderResponses.Order cancel(@RequestHeader("X-User-Id") UUID buyerId,
         @RequestHeader("X-User-Role") String role, @PathVariable("orderId") UUID orderId) {
      this.requireBuyer(role);
      return this.service.buyerCancel(orderId, buyerId);
   }

   @PutMapping("/orders/{orderId}/status")
   @PreAuthorize("hasRole('FARMER')")
   public OrderResponses.Order status(
      @RequestHeader("X-User-Id") UUID farmerId,
      @RequestHeader("X-User-Role") String role,
      @PathVariable("orderId") UUID orderId,
      @RequestParam(name = "status") OrderStatus status
   ) {
      this.requireFarmer(role);
      return this.service.farmerStatus(orderId, farmerId, status);
   }

   @GetMapping("/orders/farmer/reports")
   @PreAuthorize("hasRole('FARMER')")
   public OrderResponses.FarmerReport report(@RequestHeader("X-User-Id") UUID farmerId, @RequestHeader("X-User-Role") String role) {
      this.requireFarmer(role);
      return this.service.report(farmerId);
   }

   @GetMapping(value = "/orders/farmer/reports.csv", produces = "text/csv")
   @PreAuthorize("hasRole('FARMER')")
   public ResponseEntity<String> reportCsv(@RequestHeader("X-User-Id") UUID farmerId, @RequestHeader("X-User-Role") String role) {
      this.requireFarmer(role);
      return ((BodyBuilder)ResponseEntity.ok().header("Content-Disposition", new String[]{"attachment; filename=farmer-report.csv"}))
         .contentType(new MediaType("text", "csv"))
         .body(this.service.reportCsv(farmerId));
   }

   private void requireBuyer(String role) {
      if (!List.of("CUSTOMER", "RETAILER", "WHOLESALER").contains(role)) {
         throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Buyer role is required");
      }
   }

   private void requireFarmer(String role) {
      if (!"FARMER".equals(role)) {
         throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Farmer role is required");
      }
   }
}
