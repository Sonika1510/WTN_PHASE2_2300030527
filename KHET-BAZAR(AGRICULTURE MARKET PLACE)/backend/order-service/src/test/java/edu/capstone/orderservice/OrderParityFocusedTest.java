package edu.capstone.orderservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import edu.capstone.events.MarketplaceEvent;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.client.RestClient;
import org.springframework.test.web.client.MockRestServiceServer;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

class OrderParityFocusedTest {
  @Test void checkoutGroupsByFarmerAndUsesExactScaledTotals() {
    var carts=mock(CartItemRepository.class); var orders=mock(OrderRepository.class);
    var lines=mock(OrderLineRepository.class); var timeline=mock(TimelineRepository.class);
    var processed=mock(ProcessedOrderEventRepository.class); var outbox=mock(OrderOutboxRepository.class);
    var buyer=UUID.randomUUID(); var farmerA=UUID.randomUUID(); var farmerB=UUID.randomUUID();
    var productA=UUID.randomUUID(); var productB=UUID.randomUUID();
    when(carts.findByBuyerIdOrderById(buyer)).thenReturn(List.of(
        new CartItem(buyer,productA,new BigDecimal("2.500")),
        new CartItem(buyer,productB,new BigDecimal("1.005"))));
    when(orders.save(any())).thenAnswer(i -> i.getArgument(0));
    var builder=RestClient.builder().baseUrl("http://product.invalid");
    var server=MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo("http://product.invalid/products/"+productA)).andRespond(withSuccess(
        "{\"id\":\""+productA+"\",\"farmerId\":\""+farmerA+"\",\"name\":\"Rice A\",\"pricePerKg\":60.00,\"minimumOrderQuantityKg\":1.000}",MediaType.APPLICATION_JSON));
    server.expect(requestTo("http://product.invalid/products/"+productB)).andRespond(withSuccess(
        "{\"id\":\""+productB+"\",\"farmerId\":\""+farmerB+"\",\"name\":\"Rice B\",\"pricePerKg\":19.995,\"minimumOrderQuantityKg\":1.000}",MediaType.APPLICATION_JSON));
    var service=new OrderService(carts,orders,lines,timeline,processed,outbox,builder.build(),new ObjectMapper());
    var result=service.checkout(buyer,"RETAILER");
    assertEquals(2,result.size());
    assertEquals(0,new BigDecimal("150.00").compareTo(result.stream()
        .filter(o -> o.farmerId().equals(farmerA)).findFirst().orElseThrow().total()));
    assertEquals(0,new BigDecimal("20.09").compareTo(result.stream()
        .filter(o -> o.farmerId().equals(farmerB)).findFirst().orElseThrow().total()));
    verify(lines).save(argThat(l -> l.getQuantityKg().compareTo(new BigDecimal("2.500"))==0
        && l.getSubtotal().compareTo(new BigDecimal("150.00"))==0));
    verify(lines).save(argThat(l -> l.getQuantityKg().compareTo(new BigDecimal("1.005"))==0
        && l.getSubtotal().compareTo(new BigDecimal("20.09"))==0));
    verify(carts).deleteByBuyerId(buyer);server.verify();
  }

  @Test void unavailableSecondProductPreventsEveryCheckoutWrite() {
    var carts=mock(CartItemRepository.class); var orders=mock(OrderRepository.class);
    var lines=mock(OrderLineRepository.class); var timeline=mock(TimelineRepository.class);
    var processed=mock(ProcessedOrderEventRepository.class); var outbox=mock(OrderOutboxRepository.class);
    var buyer=UUID.randomUUID(); var farmer=UUID.randomUUID();
    var productA=UUID.randomUUID(); var productB=UUID.randomUUID();
    when(carts.findByBuyerIdOrderById(buyer)).thenReturn(List.of(
        new CartItem(buyer,productA,new BigDecimal("2.500")),
        new CartItem(buyer,productB,new BigDecimal("1.000"))));
    var builder=RestClient.builder().baseUrl("http://product.invalid");
    var server=MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo("http://product.invalid/products/"+productA)).andRespond(withSuccess(
        "{\"id\":\""+productA+"\",\"farmerId\":\""+farmer+"\",\"name\":\"Rice A\",\"pricePerKg\":60.00,\"minimumOrderQuantityKg\":1.000}",MediaType.APPLICATION_JSON));
    server.expect(requestTo("http://product.invalid/products/"+productB)).andRespond(withSuccess(
        "{\"id\":\""+productB+"\",\"farmerId\":\""+farmer+"\",\"name\":\"\",\"pricePerKg\":null,\"minimumOrderQuantityKg\":1.000}",MediaType.APPLICATION_JSON));
    var service=new OrderService(carts,orders,lines,timeline,processed,outbox,builder.build(),new ObjectMapper());
    var failure=assertThrows(ResponseStatusException.class, () -> service.checkout(buyer,"RETAILER"));
    assertEquals(400,failure.getStatusCode().value());
    verifyNoInteractions(orders,lines,timeline,outbox);
    verify(carts,never()).deleteByBuyerId(any());
    server.verify();
  }

  @Test void orderDetailAndFarmerStatusEnforceResourceOwnership() {
    var carts=mock(CartItemRepository.class); var orders=mock(OrderRepository.class);
    var lines=mock(OrderLineRepository.class); var timeline=mock(TimelineRepository.class);
    var processed=mock(ProcessedOrderEventRepository.class); var outbox=mock(OrderOutboxRepository.class);
    var buyer=UUID.randomUUID(); var otherBuyer=UUID.randomUUID(); var farmer=UUID.randomUUID(); var otherFarmer=UUID.randomUUID();
    var order=new MarketplaceOrder(UUID.randomUUID(),buyer,"RETAILER",farmer,new BigDecimal("3000.00"),Instant.now());
    order.changeStatus(OrderStatus.CONFIRMED);
    when(orders.findById(order.getId())).thenReturn(Optional.of(order));
    var service=new OrderService(carts,orders,lines,timeline,processed,outbox,RestClient.create(),new ObjectMapper());

    assertThrows(ResponseStatusException.class, () -> service.get(order.getId(),otherBuyer,"RETAILER"));
    assertThrows(ResponseStatusException.class, () -> service.farmerStatus(order.getId(),otherFarmer,OrderStatus.PACKED));
    verify(lines,never()).findByOrderId(order.getId());
  }

  @Test void buyerCancellationIsOwnedIdempotentAndBlockedAfterShipment() {
    var carts=mock(CartItemRepository.class); var orders=mock(OrderRepository.class);
    var lines=mock(OrderLineRepository.class); var timeline=mock(TimelineRepository.class);
    var processed=mock(ProcessedOrderEventRepository.class); var outbox=mock(OrderOutboxRepository.class);
    var buyer=UUID.randomUUID(); var other=UUID.randomUUID(); var farmer=UUID.randomUUID();
    var unpaid=new MarketplaceOrder(UUID.randomUUID(),buyer,"RETAILER",farmer,new BigDecimal("60.00"),Instant.now());
    when(orders.findById(unpaid.getId())).thenReturn(Optional.of(unpaid));
    var service=new OrderService(carts,orders,lines,timeline,processed,outbox,RestClient.create(),new ObjectMapper());

    assertThrows(ResponseStatusException.class, () -> service.buyerCancel(unpaid.getId(),other));
    var cancelled=service.buyerCancel(unpaid.getId(),buyer);
    assertEquals(OrderStatus.CANCELLED,cancelled.status());
    assertEquals(OrderStatus.CANCELLED,service.buyerCancel(unpaid.getId(),buyer).status());

    unpaid.changeStatus(OrderStatus.SHIPPED);
    var shippedError=assertThrows(ResponseStatusException.class, () -> service.buyerCancel(unpaid.getId(),buyer));
    assertEquals(409,shippedError.getStatusCode().value());
  }

  @Test void adverseEventsCannotCancelShippedOrDeliveredOrders() {
    var carts=mock(CartItemRepository.class); var orders=mock(OrderRepository.class);
    var lines=mock(OrderLineRepository.class); var timeline=mock(TimelineRepository.class);
    var processed=mock(ProcessedOrderEventRepository.class); var outbox=mock(OrderOutboxRepository.class);
    var buyer=UUID.randomUUID(); var farmer=UUID.randomUUID(); var id=UUID.randomUUID();
    var order=new MarketplaceOrder(id,buyer,"RETAILER",farmer,new BigDecimal("3000.00"),Instant.now());
    order.changeStatus(OrderStatus.SHIPPED);
    when(orders.findById(id)).thenReturn(Optional.of(order));
    when(processed.existsById(any())).thenReturn(false);
    var event=new MarketplaceEvent("order.cancelled",id);
    var service=new OrderService(carts,orders,lines,timeline,processed,outbox,RestClient.create(),new ObjectMapper());
    service.process(event,"order.cancelled");
    assertEquals(OrderStatus.SHIPPED,order.getStatus());
  }
  @Test void checkoutUsesExactLineTotalsAndPublishesQuantities() {
    var carts=mock(CartItemRepository.class); var orders=mock(OrderRepository.class);
    var lines=mock(OrderLineRepository.class); var timeline=mock(TimelineRepository.class);
    var processed=mock(ProcessedOrderEventRepository.class); var outbox=mock(OrderOutboxRepository.class);
    var buyer=UUID.randomUUID(); var farmer=UUID.randomUUID(); var product=UUID.randomUUID();
    when(carts.findByBuyerIdOrderById(buyer)).thenReturn(List.of(new CartItem(buyer,product,new BigDecimal("2.500"))));
    when(orders.save(any())).thenAnswer(i -> i.getArgument(0));
    var builder=RestClient.builder().baseUrl("http://product.invalid");
    var server=MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo("http://product.invalid/products/"+product)).andRespond(withSuccess(
        "{\"id\":\""+product+"\",\"farmerId\":\""+farmer+"\",\"name\":\"Rice\",\"pricePerKg\":60.00,\"minimumOrderQuantityKg\":1.000}",MediaType.APPLICATION_JSON));
    var service=new OrderService(carts,orders,lines,timeline,processed,outbox,builder.build(),new ObjectMapper());
    var result=service.checkout(buyer,"RETAILER");
    assertEquals(1,result.size()); assertEquals(0,new BigDecimal("150.00").compareTo(result.getFirst().total()));
    assertEquals(OrderStatus.PENDING_STOCK,result.getFirst().status());
    verify(lines).save(argThat(l -> l.getQuantityKg().compareTo(new BigDecimal("2.500"))==0 && l.getSubtotal().compareTo(new BigDecimal("150.00"))==0));
    verify(outbox).save(argThat(m -> m.getTopic().equals("order.created") && m.getPayload().contains(product.toString())));
    verify(carts).deleteByBuyerId(buyer);server.verify();
  }

  @Test void reportExcludesCancelledAndRendersCsv() {
    var carts=mock(CartItemRepository.class); var orders=mock(OrderRepository.class);
    var lines=mock(OrderLineRepository.class); var timeline=mock(TimelineRepository.class);
    var processed=mock(ProcessedOrderEventRepository.class); var outbox=mock(OrderOutboxRepository.class);
    var farmer=UUID.randomUUID();var buyer=UUID.randomUUID();var product=UUID.randomUUID();
    var paid=new MarketplaceOrder(UUID.randomUUID(),buyer,"RETAILER",farmer,new BigDecimal("150.00"),Instant.parse("2026-12-01T00:00:00Z"));paid.changeStatus(OrderStatus.DELIVERED);
    var cancelled=new MarketplaceOrder(UUID.randomUUID(),buyer,"RETAILER",farmer,new BigDecimal("500.00"),Instant.parse("2026-12-02T00:00:00Z"));cancelled.changeStatus(OrderStatus.CANCELLED);
    when(orders.findByFarmerIdOrderByCreatedAtDesc(farmer)).thenReturn(List.of(cancelled,paid));
    when(lines.findByOrderIdIn(any())).thenReturn(List.of(new OrderLine(paid.getId(),product,"Rice",new BigDecimal("2.500"),new BigDecimal("60.00"))));
    var service=new OrderService(carts,orders,lines,timeline,processed,outbox,RestClient.create(),new ObjectMapper());
    var report=service.report(farmer);
    assertEquals(0,new BigDecimal("150.00").compareTo(report.totalRevenue()));
    assertEquals(1L,report.ordersByStatus().get(OrderStatus.CANCELLED));
    assertEquals(0,new BigDecimal("2.500").compareTo(report.topProducts().getFirst().quantityKg()));
    var csv=service.reportCsv(farmer);
    assertTrue(csv.contains("summary,totalRevenue,150.00"));assertTrue(csv.contains("topProducts,Rice,150.00,2.500"));
  }
  @Test void emptyCheckoutRejectsBeforeAnyWrite() {
    var carts=mock(CartItemRepository.class); var orders=mock(OrderRepository.class);
    var lines=mock(OrderLineRepository.class); var timeline=mock(TimelineRepository.class);
    var processed=mock(ProcessedOrderEventRepository.class); var outbox=mock(OrderOutboxRepository.class);
    var buyer=UUID.randomUUID(); when(carts.findByBuyerIdOrderById(buyer)).thenReturn(List.of());
    var service=new OrderService(carts,orders,lines,timeline,processed,outbox,
        RestClient.builder().baseUrl("http://invalid.local").build(),new ObjectMapper());
    var failure=assertThrows(org.springframework.web.server.ResponseStatusException.class,
        () -> service.checkout(buyer,"RETAILER"));
    assertEquals(400,failure.getStatusCode().value());
    verifyNoInteractions(orders,lines,timeline,outbox);
  }

  @Test void duplicateStockEventHasOneTransitionAndOutboxEntry() {
    var carts=mock(CartItemRepository.class); var orders=mock(OrderRepository.class);
    var lines=mock(OrderLineRepository.class); var timeline=mock(TimelineRepository.class);
    var processed=mock(ProcessedOrderEventRepository.class); var outbox=mock(OrderOutboxRepository.class);
    var buyer=UUID.randomUUID(); var farmer=UUID.randomUUID(); var id=UUID.randomUUID();
    var order=new MarketplaceOrder(id,buyer,"RETAILER",farmer,new BigDecimal("3000.00"),Instant.now());
    when(orders.findById(id)).thenReturn(Optional.of(order));
    var event=new MarketplaceEvent("stock.reserved",id);
    var service=new OrderService(carts,orders,lines,timeline,processed,outbox,
        RestClient.builder().baseUrl("http://invalid.local").build(),new ObjectMapper());
    service.process(event,"stock.reserved");
    assertEquals(OrderStatus.AWAITING_PAYMENT,order.getStatus());
    verify(outbox,times(1)).save(any());
    when(processed.existsById(event.eventId())).thenReturn(true);
    service.process(event,"stock.reserved");
    verify(outbox,times(1)).save(any());
  }

  @Test void outboxMarksOnlyAcknowledgedMessage() throws Exception {
    var repo=mock(OrderOutboxRepository.class);
    @SuppressWarnings("unchecked") KafkaTemplate<String,String> kafka=mock(KafkaTemplate.class);
    var msg=new OrderOutboxMessage(UUID.randomUUID(),"order.created","{}",Instant.now());
    when(repo.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc()).thenReturn(List.of(msg));
    when(kafka.send(anyString(),anyString(),anyString())).thenReturn(CompletableFuture.failedFuture(new IllegalStateException("fixture")),CompletableFuture.completedFuture(null));
    var publisher=new OrderOutboxPublisher(repo,kafka);
    publisher.publish(); assertNull(ReflectionTestUtils.getField(msg,"publishedAt"));
    publisher.publish(); assertNotNull(ReflectionTestUtils.getField(msg,"publishedAt"));
    verify(kafka,times(2)).send(eq("order.created"),eq(msg.getId().toString()),eq("{}"));
  }
}
