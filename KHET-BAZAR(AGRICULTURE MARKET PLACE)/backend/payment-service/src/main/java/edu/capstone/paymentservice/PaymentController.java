package edu.capstone.paymentservice;

import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService service;
    public PaymentController(PaymentService service) { this.service=service; }

    @GetMapping("/test-mode")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'RETAILER', 'WHOLESALER')")
    public PaymentResponses.TestMode testMode() { return service.testMode(); }

    @PostMapping("/orders/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'RETAILER', 'WHOLESALER')")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponses.Result pay(@PathVariable("orderId") UUID orderId, @RequestHeader("X-User-Id") UUID buyerId,
            @RequestHeader("X-User-Role") String buyerRole, @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody PaymentRequest request) {
        if (!java.util.List.of("CUSTOMER", "RETAILER", "WHOLESALER").contains(buyerRole))
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "Buyer role is required");
        return service.pay(orderId, buyerId, buyerRole, authorization, request);
    }

    @PostMapping("/orders/{orderId}/refund")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'RETAILER', 'WHOLESALER')")
    @ResponseStatus(HttpStatus.OK)
    public PaymentResponses.Refund refund(@PathVariable("orderId") UUID orderId,
            @RequestHeader("X-User-Id") UUID buyerId, @RequestHeader("X-User-Role") String buyerRole,
            @RequestHeader("Authorization") String authorization) {
        if (!java.util.List.of("CUSTOMER", "RETAILER", "WHOLESALER").contains(buyerRole))
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "Buyer role is required");
        return service.refund(orderId, buyerId, buyerRole, authorization);
    }
}
