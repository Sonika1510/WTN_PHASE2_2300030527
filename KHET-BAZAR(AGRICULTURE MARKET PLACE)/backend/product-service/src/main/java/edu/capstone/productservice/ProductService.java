package edu.capstone.productservice;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) { this.products = products; }

    @Transactional
    public ProductResponses.Item create(UUID farmerId, ProductRequests.Save request, String creationKey) {
        if (creationKey != null && !creationKey.isBlank()) {
            var existing = products.findByFarmerIdAndCreationKey(farmerId, creationKey);
            if (existing.isPresent()) return ProductResponses.Item.from(existing.get());
        }
        var product = new Product(farmerId, request); product.setCreationKey(creationKey);
        try { return ProductResponses.Item.from(products.saveAndFlush(product)); }
        catch (org.springframework.dao.DataIntegrityViolationException ex) {
            return products.findByFarmerIdAndCreationKey(farmerId, creationKey).map(ProductResponses.Item::from).orElseThrow(() -> ex);
        }
    }

    @Transactional
    public ProductResponses.Item update(UUID productId, UUID farmerId, ProductRequests.Save request) {
        var product = ownedProduct(productId, farmerId);
        product.update(request);
        return ProductResponses.Item.from(product);
    }

    @Transactional
    public void deactivate(UUID productId, UUID farmerId) {
        ownedProduct(productId, farmerId).deactivate();
    }

    @Transactional
    public ProductResponses.Item uploadImage(UUID productId, UUID farmerId, MultipartFile file) {
        var product = ownedProduct(productId, farmerId);
        if (file == null || file.isEmpty() || file.getSize() > 5 * 1024 * 1024L) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photo must be between 1 byte and 5 MB");
        var type = file.getContentType();
        if (!java.util.Set.of("image/jpeg", "image/png", "image/webp").contains(type)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only JPG, PNG, and WebP photos are supported");
        try {
            var dir = Path.of(System.getProperty("product.image.dir", "data/product-images")); Files.createDirectories(dir);
            var ext = type.equals("image/png") ? ".png" : type.equals("image/webp") ? ".webp" : ".jpg";
            var name = productId + ext; Files.copy(file.getInputStream(), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            product.setImage("/api/products/images/" + name);
            return ProductResponses.Item.from(product);
        } catch (IOException ex) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Photo storage is unavailable", ex); }
    }

    @Transactional
    public ProductResponses.Item removeImage(UUID productId, UUID farmerId) {
        var product = ownedProduct(productId, farmerId); product.setImage(null); return ProductResponses.Item.from(product);
    }

    @Transactional(readOnly = true)
    public ProductResponses.FarmerSummary farmerSummary(UUID farmerId) {
        long total = products.countByFarmerId(farmerId);
        long active = products.countByFarmerIdAndActiveTrue(farmerId);
        long inactive = products.countByFarmerIdAndActiveFalse(farmerId);
        var items = products.findByFarmerIdAndActiveTrueOrderByNameAsc(farmerId).stream()
                .map(ProductResponses.Item::from)
                .toList();
        return new ProductResponses.FarmerSummary(total, active, inactive, items);
    }

    @Transactional(readOnly = true)
    public ProductResponses.Item get(UUID productId) {
        var product = products.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        return ProductResponses.Item.from(product);
    }

    @Transactional(readOnly = true)
    public ProductResponses.Page search(String keyword, ProductCategory category, BigDecimal minPrice,
            BigDecimal maxPrice, Boolean organic, String district, String sortBy, String direction,
            int page, int size) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "minPrice must not exceed maxPrice");
        }
        var sorting = switch (sortBy) {
            case "price" -> "pricePerKg";
            case "harvestDate" -> "harvestDate";
            case "name" -> "name";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sortBy must be name, price, or harvestDate");
        };
        var sortDirection = Sort.Direction.fromOptionalString(direction)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "direction must be asc or desc"));
        Specification<Product> specification = (root, query, criteria) -> criteria.isTrue(root.get("active"));
        if (keyword != null && !keyword.isBlank()) {
            var pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
            specification = specification.and((root, query, criteria) -> criteria.or(
                    criteria.like(criteria.lower(root.get("name")), pattern),
                    criteria.like(criteria.lower(root.get("description")), pattern)));
        }
        if (category != null) {
            specification = specification.and((root, query, criteria) -> criteria.equal(root.get("category"), category));
        }
        if (minPrice != null) {
            specification = specification.and((root, query, criteria) -> criteria.greaterThanOrEqualTo(root.get("pricePerKg"), minPrice));
        }
        if (maxPrice != null) {
            specification = specification.and((root, query, criteria) -> criteria.lessThanOrEqualTo(root.get("pricePerKg"), maxPrice));
        }
        if (organic != null) {
            specification = specification.and((root, query, criteria) -> criteria.equal(root.get("organic"), organic));
        }
        if (district != null && !district.isBlank()) {
            var value = district.trim().toLowerCase(Locale.ROOT);
            specification = specification.and((root, query, criteria) -> criteria.equal(
                    criteria.lower(root.get("farmerDistrict")), value));
        }
        var result = products.findAll(specification,
                PageRequest.of(page, size, Sort.by(sortDirection, sorting)));
        return new ProductResponses.Page(result.getContent().stream().map(ProductResponses.Item::from).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    private Product ownedProduct(UUID productId, UUID farmerId) {
        var product = products.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        if (!product.getFarmerId().equals(farmerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owning farmer can change this product");
        }
        if (!product.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inactive products cannot be changed");
        }
        return product;
    }
}
