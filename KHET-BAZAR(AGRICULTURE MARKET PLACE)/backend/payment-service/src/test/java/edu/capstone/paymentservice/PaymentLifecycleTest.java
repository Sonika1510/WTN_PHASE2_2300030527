package edu.capstone.paymentservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

class PaymentLifecycleTest {
    @Test
    void refundRequiresCancelledOrderAndIsIdempotent() {
        var payments = mock(PaymentRepository.class);
        var outbox = mock(PaymentOutboxRepository.class);
        var orderId = UUID.randomUUID();
        var buyerId = UUID.randomUUID();
        var farmerId = UUID.randomUUID();
        var record = new PaymentRecord(orderId, buyerId, new BigDecimal("150.00"), PaymentMethod.UPI, DemoOutcome.SUCCESS);
        when(payments.findByOrderId(orderId)).thenReturn(Optional.of(record));

        var builder = RestClient.builder().baseUrl("http://order.invalid");
        var server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://order.invalid/orders/" + orderId)).andRespond(withSuccess(
                "{\"id\":\"" + orderId + "\",\"buyerId\":\"" + buyerId + "\",\"farmerId\":\"" + farmerId
                        + "\",\"total\":150.00,\"status\":\"CANCELLED\"}",
                MediaType.APPLICATION_JSON));

        var service = new PaymentService(payments, outbox, builder.build(), new ObjectMapper());
        var first = service.refund(orderId, buyerId, "RETAILER", "Bearer test");
        assertTrue(first.testMode());
        assertEquals(PaymentSettlementStatus.REFUNDED, record.getSettlementStatus());

        var second = service.refund(orderId, buyerId, "RETAILER", "Bearer test");
        assertEquals("SIMULATED REFUND ALREADY COMPLETE", second.label());
        verify(outbox, times(1)).save(argThat(m -> "payment.refunded".equals(m.getTopic())));
        server.verify();
    }

    @Test
    void refundRejectsShippedOrActiveOrder() {
        var payments = mock(PaymentRepository.class);
        var outbox = mock(PaymentOutboxRepository.class);
        var orderId = UUID.randomUUID();
        var buyerId = UUID.randomUUID();
        var farmerId = UUID.randomUUID();
        var record = new PaymentRecord(orderId, buyerId, new BigDecimal("150.00"), PaymentMethod.CARD, DemoOutcome.SUCCESS);
        when(payments.findByOrderId(orderId)).thenReturn(Optional.of(record));

        var builder = RestClient.builder().baseUrl("http://order.invalid");
        var server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://order.invalid/orders/" + orderId)).andRespond(withSuccess(
                "{\"id\":\"" + orderId + "\",\"buyerId\":\"" + buyerId + "\",\"farmerId\":\"" + farmerId
                        + "\",\"total\":150.00,\"status\":\"SHIPPED\"}",
                MediaType.APPLICATION_JSON));

        var service = new PaymentService(payments, outbox, builder.build(), new ObjectMapper());
        var ex = assertThrows(ResponseStatusException.class,
                () -> service.refund(orderId, buyerId, "RETAILER", "Bearer test"));
        assertEquals(409, ex.getStatusCode().value());
        assertEquals(PaymentSettlementStatus.CAPTURED, record.getSettlementStatus());
        verify(outbox, never()).save(any());
        server.verify();
    }

    @Test
    void cancellationListenerTriggersSingleRefundAndIgnoresFailedPayment() {
        var payments = mock(PaymentRepository.class);
        var outbox = mock(PaymentOutboxRepository.class);
        var orderId = UUID.randomUUID();
        var buyerId = UUID.randomUUID();
        var failedOrderId = UUID.randomUUID();

        var successRecord = new PaymentRecord(orderId, buyerId, new BigDecimal("200.00"), PaymentMethod.UPI, DemoOutcome.SUCCESS);
        var failedRecord = new PaymentRecord(failedOrderId, buyerId, new BigDecimal("200.00"), PaymentMethod.UPI, DemoOutcome.FAILURE);
        when(payments.findByOrderId(orderId)).thenReturn(Optional.of(successRecord));
        when(payments.findByOrderId(failedOrderId)).thenReturn(Optional.of(failedRecord));

        var service = new PaymentService(payments, outbox, RestClient.create(), new ObjectMapper());
        service.refundForCancellation(orderId);
        service.refundForCancellation(orderId);
        service.refundForCancellation(failedOrderId);

        assertEquals(PaymentSettlementStatus.REFUNDED, successRecord.getSettlementStatus());
        assertEquals(PaymentSettlementStatus.NONE, failedRecord.getSettlementStatus());
        verify(outbox, times(1)).save(argThat(m -> "payment.refunded".equals(m.getTopic())));
    }
}
