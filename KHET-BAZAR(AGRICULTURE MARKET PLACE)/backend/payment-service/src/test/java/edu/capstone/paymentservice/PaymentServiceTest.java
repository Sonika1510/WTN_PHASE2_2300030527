package edu.capstone.paymentservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class PaymentServiceTest {
    @Test
    void successfulCaptureCanBeRefundedOnceAndIsIdempotent() {
        UUID buyerId=UUID.randomUUID(), farmerId=UUID.randomUUID(), orderId=UUID.randomUUID();
        var payments=mock(PaymentRepository.class);
        var record=new PaymentRecord(orderId,buyerId,new BigDecimal("3000.00"),PaymentMethod.UPI,DemoOutcome.SUCCESS);
        when(payments.findByOrderId(orderId)).thenReturn(Optional.of(record));
        var outbox=mock(PaymentOutboxRepository.class);
        var json=mock(tools.jackson.databind.ObjectMapper.class);
        when(json.writeValueAsString(any())).thenReturn("{}");
        var builder=RestClient.builder().baseUrl("http://order-service");
        var server=MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://order-service/orders/" + orderId))
                .andRespond(withSuccess("{\"id\":\""+orderId+"\",\"buyerId\":\""+buyerId+"\",\"farmerId\":\""+farmerId+"\",\"total\":\"3000.00\",\"status\":\"CANCELLED\"}", MediaType.APPLICATION_JSON));
        var service=new PaymentService(payments,outbox,builder.build(),json);

        var first=service.refund(orderId,buyerId,"RETAILER","Bearer test-token");
        assertTrue(first.testMode());
        assertEquals(PaymentSettlementStatus.REFUNDED,record.getSettlementStatus());
        verify(payments).save(record);
        verify(outbox).save(any());

        var second=service.refund(orderId,buyerId,"RETAILER","Bearer test-token");
        assertEquals("SIMULATED REFUND ALREADY COMPLETE",second.label());
        server.verify();
    }
    @Test
    void amountComesFromOwnedOrderSnapshotAndResultIsMarkedTestMode() {
        UUID buyerId=UUID.randomUUID(), farmerId=UUID.randomUUID(), orderId=UUID.randomUUID();
        var builder=RestClient.builder().baseUrl("http://order-service");
        var server=MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://order-service/orders/" + orderId))
                .andExpect(header("X-User-Id", buyerId.toString()))
                .andExpect(header("Authorization", "Bearer test-token"))
                .andRespond(withSuccess("{\"id\":\""+orderId+"\",\"buyerId\":\""+buyerId+"\",\"farmerId\":\""+farmerId+"\",\"total\":\"37.50\",\"status\":\"AWAITING_PAYMENT\"}", MediaType.APPLICATION_JSON));
        var payments=mock(PaymentRepository.class);
        when(payments.findByOrderId(orderId)).thenReturn(Optional.empty());
        when(payments.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var outbox=mock(PaymentOutboxRepository.class);
        var json=mock(tools.jackson.databind.ObjectMapper.class);
        when(json.writeValueAsString(any())).thenReturn("{}");
        var service=new PaymentService(payments, outbox, builder.build(), json);

        var result=service.pay(orderId, buyerId, "CUSTOMER", "Bearer test-token",
                new PaymentRequest(PaymentMethod.UPI, DemoOutcome.SUCCESS));

        assertEquals(new BigDecimal("37.50"), result.amount());
        assertEquals(true, result.testMode());
        assertEquals("TEST MODE — simulated payments only", result.label());
        verify(payments).saveAndFlush(any());
        server.verify();
    }

    @Test
    void rejectsSecondPaymentAttemptForAnOrder() {
        UUID orderId=UUID.randomUUID();
        var payments=mock(PaymentRepository.class);
        when(payments.findByOrderId(orderId)).thenReturn(Optional.of(mock(PaymentRecord.class)));
        var service=new PaymentService(payments, mock(PaymentOutboxRepository.class), mock(RestClient.class),
                mock(tools.jackson.databind.ObjectMapper.class));
        assertThrows(ResponseStatusException.class, () -> service.pay(orderId, UUID.randomUUID(), "CUSTOMER",
                "Bearer test-token", new PaymentRequest(PaymentMethod.CARD, DemoOutcome.SUCCESS)));
    }

    @Test
    void rejectsPaymentWhenOrderBelongsToAnotherBuyer() {
        UUID buyerId=UUID.randomUUID(), otherBuyerId=UUID.randomUUID(), farmerId=UUID.randomUUID(), orderId=UUID.randomUUID();
        var builder=RestClient.builder().baseUrl("http://order-service");
        var server=MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://order-service/orders/" + orderId))
                .andExpect(header("X-User-Id", buyerId.toString()))
                .andExpect(header("Authorization", "Bearer test-token"))
                .andRespond(withSuccess("{\"id\":\""+orderId+"\",\"buyerId\":\""+otherBuyerId+"\",\"farmerId\":\""
                        +farmerId+"\",\"total\":\"37.50\",\"status\":\"AWAITING_PAYMENT\"}", MediaType.APPLICATION_JSON));
        var payments=mock(PaymentRepository.class);
        when(payments.findByOrderId(orderId)).thenReturn(Optional.empty());
        var outbox=mock(PaymentOutboxRepository.class);
        var service=new PaymentService(payments, outbox, builder.build(),
                mock(tools.jackson.databind.ObjectMapper.class));

        var exception=assertThrows(ResponseStatusException.class, () -> service.pay(orderId, buyerId, "RETAILER",
                "Bearer test-token", new PaymentRequest(PaymentMethod.UPI, DemoOutcome.SUCCESS)));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(payments, never()).saveAndFlush(any());
        verify(outbox, never()).save(any());
        server.verify();
    }
}
