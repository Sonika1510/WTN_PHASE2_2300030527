package edu.capstone.productservice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class ProductResponses {
    private ProductResponses() {}

    public record Item(UUID id, UUID farmerId, String name, ProductCategory category, String description,
            BigDecimal pricePerKg, BigDecimal minimumOrderQuantityKg, boolean organic, LocalDate harvestDate,
            String image, String farmerDistrict) {
        static Item from(Product product) {
            return new Item(product.getId(), product.getFarmerId(), product.getName(), product.getCategory(),
                    product.getDescription(), product.getPricePerKg(), product.getMinimumOrderQuantityKg(),
                    product.isOrganic(), product.getHarvestDate(), product.getImage(), product.getFarmerDistrict());
        }
    }

    public record Page(List<Item> content, int page, int size, long totalElements, int totalPages) {}

    public record FarmerSummary(long totalListings, long activeListings, long inactiveListings, List<Item> activeProducts) {}
}
