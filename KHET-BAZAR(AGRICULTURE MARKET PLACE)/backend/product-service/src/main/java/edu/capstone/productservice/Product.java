package edu.capstone.productservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "products")
public class Product {
    @Id
    private UUID id;
    @Column(name = "farmer_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID farmerId;
    @Column(nullable = false, length = 120)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProductCategory category;
    @Column(nullable = false, length = 2000)
    private String description;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerKg;
    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal minimumOrderQuantityKg;
    @Column(nullable = false)
    private boolean organic;
    @Column(nullable = false)
    private LocalDate harvestDate;
    @Column(length = 2048)
    private String image;
    @Column(name = "farmer_district", nullable = false, length = 100)
    private String farmerDistrict;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "creation_key", length = 100)
    private String creationKey;

    protected Product() {}

    public Product(UUID farmerId, ProductRequests.Save request) {
        id = UUID.randomUUID();
        this.farmerId = farmerId;
        update(request);
    }

    public void update(ProductRequests.Save request) {
        name = request.name().trim();
        category = request.category();
        description = request.description().trim();
        pricePerKg = request.pricePerKg();
        minimumOrderQuantityKg = request.minimumOrderQuantityKg();
        organic = request.organic();
        harvestDate = request.harvestDate();
        image = request.image();
        farmerDistrict = request.farmerDistrict().trim();
    }

    public void deactivate() { active = false; }
    public void setCreationKey(String key) { this.creationKey = key; }
    public String getCreationKey() { return creationKey; }
    public void setImage(String image) { this.image = image; }
    public UUID getId() { return id; }
    public UUID getFarmerId() { return farmerId; }
    public String getName() { return name; }
    public ProductCategory getCategory() { return category; }
    public String getDescription() { return description; }
    public BigDecimal getPricePerKg() { return pricePerKg; }
    public BigDecimal getMinimumOrderQuantityKg() { return minimumOrderQuantityKg; }
    public boolean isOrganic() { return organic; }
    public LocalDate getHarvestDate() { return harvestDate; }
    public String getImage() { return image; }
    public String getFarmerDistrict() { return farmerDistrict; }
    public boolean isActive() { return active; }
}
