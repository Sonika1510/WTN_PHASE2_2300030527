package edu.capstone.paymentservice;

import edu.capstone.events.MarketplaceEvent;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentService {
    private final PaymentRepository payments;
    private final PaymentOutboxRepository outbox;
    private final RestClient orderService;
    private final tools.jackson.databind.ObjectMapper json;

    public PaymentService(PaymentRepository payments, PaymentOutboxRepository outbox, RestClient orderService,
            tools.jackson.databind.ObjectMapper json) {
        this.payments=payments; this.outbox=outbox; this.orderService=orderService; this.json=json;
    }

    public PaymentResponses.TestMode testMode() {
        return new PaymentResponses.TestMode(true, "TEST MODE — simulated payments only",
                List.of(PaymentMethod.UPI, PaymentMethod.CARD, PaymentMethod.NET_BANKING),
                List.of(DemoOutcome.SUCCESS, DemoOutcome.FAILURE));
    }

    @Transactional
    public PaymentResponses.Refund refund(UUID orderId, UUID buyerId, String buyerRole, String authorization) {
        var payment = payments.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
        if (!buyerId.equals(payment.getBuyerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the payment buyer can request a refund");
        }
        if (payment.getOutcome() != DemoOutcome.SUCCESS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No successful simulated capture exists");
        }
        if (payment.getSettlementStatus() == PaymentSettlementStatus.REFUNDED) {
            return new PaymentResponses.Refund(orderId, payment.getAmount(), true, "SIMULATED REFUND ALREADY COMPLETE");
        }
        OrderSnapshot order;
        try {
            order = orderService.get().uri("/orders/{id}", orderId).header("X-User-Id", buyerId.toString())
                    .header("X-User-Role", buyerRole).header("Authorization", authorization)
                    .retrieve().body(OrderSnapshot.class);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found or is not owned by this buyer");
        }
        if (order == null || !buyerId.equals(order.buyerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the order buyer can request a refund");
        }
        if (order.status() != OrderStatusValue.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order must be cancelled before simulated refund");
        }
        if (!payment.refund()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Simulated refund is not eligible");
        }
        payments.save(payment);
        var event = new MarketplaceEvent(UUID.randomUUID(), orderId, "payment.refunded", Instant.now(), List.of(),
                "Simulated refund completed", payment.getBuyerId(), order.farmerId());
        outbox.save(new PaymentOutboxMessage(event.eventId(), event.type(), json.writeValueAsString(event), Instant.now()));
        return new PaymentResponses.Refund(orderId, payment.getAmount(), true, "SIMULATED REFUND COMPLETED");
    }

    @Transactional
    public void refundForCancellation(UUID orderId) {
        var payment = payments.findByOrderId(orderId).orElse(null);
        if (payment == null || payment.getOutcome() != DemoOutcome.SUCCESS
                || payment.getSettlementStatus() == PaymentSettlementStatus.REFUNDED) return;
        if (!payment.refund()) return;
        payments.save(payment);
        var event = new MarketplaceEvent(UUID.randomUUID(), orderId, "payment.refunded", Instant.now(), List.of(),
                "Simulated refund after buyer cancellation", payment.getBuyerId(), null);
        outbox.save(new PaymentOutboxMessage(event.eventId(), event.type(), json.writeValueAsString(event), Instant.now()));
    }

    @Transactional
    public PaymentResponses.Result pay(UUID orderId, UUID buyerId, String buyerRole, String authorization,
            PaymentRequest request) {
        if (payments.findByOrderId(orderId).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This order already has a payment attempt");
        OrderSnapshot order;
        try {
            order = orderService.get().uri("/orders/{id}", orderId).header("X-User-Id", buyerId.toString())
                    .header("X-User-Role", buyerRole).header("Authorization", authorization)
                    .retrieve().body(OrderSnapshot.class);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found or is not owned by this buyer");
        }
        if (order == null || !buyerId.equals(order.buyerId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the order buyer can pay");
        if (order.status() != OrderStatusValue.AWAITING_PAYMENT)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is not awaiting payment");
        PaymentRecord payment;
        try {
            payment = payments.saveAndFlush(new PaymentRecord(orderId, buyerId, order.total(), request.method(), request.outcome()));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This order already has a payment attempt");
        }
        String topic = request.outcome() == DemoOutcome.SUCCESS ? "payment.completed" : "payment.failed";
        var event = new MarketplaceEvent(UUID.randomUUID(), orderId, topic, Instant.now(), List.of(),
                "Demo payment " + request.outcome().name().toLowerCase(), order.buyerId(), order.farmerId());
        outbox.save(new PaymentOutboxMessage(event.eventId(), topic, json.writeValueAsString(event), Instant.now()));
        return new PaymentResponses.Result(orderId, order.total(), request.method(), request.outcome(),
                payment.getCreatedAt(), true, "TEST MODE — simulated payments only");
    }
}
