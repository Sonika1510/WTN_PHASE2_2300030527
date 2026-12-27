package edu.capstone.inventoryservice;

import jakarta.validation.Valid;
import java.util.UUID;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory/products")
public class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService service) { this.service = service; }

    @GetMapping("/{productId}")
    @PreAuthorize("hasAnyRole('FARMER','CUSTOMER','RETAILER','WHOLESALER')")
    public Object getStock(@PathVariable("productId") UUID productId,
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-User-Role") String role) {
        if ("FARMER".equals(role)) {
            return service.getStock(userId, productId);
        }
        if (!List.of("CUSTOMER", "RETAILER", "WHOLESALER").contains(role)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "Unsupported inventory role");
        }
        return service.getBuyerStock(productId);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasRole('FARMER')")
    @ResponseStatus(HttpStatus.OK)
    public InventoryResponses.Stock correctStock(@PathVariable("productId") UUID productId,
            @RequestHeader("X-User-Id") UUID farmerId, @RequestHeader("X-User-Role") String role,
            @Valid @RequestBody InventoryRequests.Stock request) {
        if (!"FARMER".equals(role)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Farmer role is required to change stock");
        }
        return service.correctStock(farmerId, productId, request.availableKg());
    }
}
