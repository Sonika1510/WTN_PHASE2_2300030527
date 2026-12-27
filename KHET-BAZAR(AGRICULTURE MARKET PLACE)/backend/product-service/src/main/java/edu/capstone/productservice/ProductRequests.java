package edu.capstone.productservice;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class ProductRequests {
    private ProductRequests() {}

    public record Save(
            @NotBlank @Size(max = 120) String name,
            @NotNull ProductCategory category,
            @NotBlank @Size(max = 2000) String description,
            @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal pricePerKg,
            @NotNull @DecimalMin(value = "0.000", inclusive = false) BigDecimal minimumOrderQuantityKg,
            boolean organic,
            @NotNull LocalDate harvestDate,
            @Size(max = 2048) @Pattern(regexp = "^$|https?://.*|/api/products/images/[A-Za-z0-9._-]+|/products/images/[A-Za-z0-9._-]+", message = "Image reference must be a safe URL or stored product photo") String image,
            @NotBlank @Size(max = 100) String farmerDistrict) {}
}
