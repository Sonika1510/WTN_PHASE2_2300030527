package edu.capstone.productservice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import java.nio.file.Path;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) { this.service = service; }

    @GetMapping("/categories")
    public List<String> categories() {
        return java.util.Arrays.stream(ProductCategory.values()).map(ProductCategory::label).toList();
    }

    @GetMapping
    public ProductResponses.Page search(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "category", required = false) ProductCategory category,
            @RequestParam(name = "minPrice", required = false) @DecimalMin("0.00") BigDecimal minPrice,
            @RequestParam(name = "maxPrice", required = false) @DecimalMin("0.00") BigDecimal maxPrice,
            @RequestParam(name = "organic", required = false) Boolean organic,
            @RequestParam(name = "district", required = false) String district,
            @RequestParam(name = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(name = "direction", defaultValue = "asc") String direction,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.search(keyword, category, minPrice, maxPrice, organic, district, sortBy, direction, page, size);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('FARMER')")
    public ProductResponses.FarmerSummary mine(@RequestHeader("X-User-Id") UUID farmerId,
            @RequestHeader("X-User-Role") String role) {
        requireFarmer(role);
        return service.farmerSummary(farmerId);
    }

    @GetMapping("/{productId}")
    public ProductResponses.Item get(@PathVariable("productId") UUID productId) { return service.get(productId); }

    @PostMapping
    @PreAuthorize("hasRole('FARMER')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponses.Item create(@RequestHeader("X-User-Id") UUID farmerId,
            @RequestHeader("X-User-Role") String role, @RequestHeader(value = "Idempotency-Key", required = false) String creationKey,
            @Valid @RequestBody ProductRequests.Save request) {
        requireFarmer(role);
        return service.create(farmerId, request, creationKey);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasRole('FARMER')")
    public ProductResponses.Item update(@PathVariable("productId") UUID productId, @RequestHeader("X-User-Id") UUID farmerId,
            @RequestHeader("X-User-Role") String role, @Valid @RequestBody ProductRequests.Save request) {
        requireFarmer(role);
        return service.update(productId, farmerId, request);
    }

    @PatchMapping("/{productId}/deactivate")
    @PreAuthorize("hasRole('FARMER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable("productId") UUID productId, @RequestHeader("X-User-Id") UUID farmerId,
            @RequestHeader("X-User-Role") String role) {
        requireFarmer(role);
        service.deactivate(productId, farmerId);
    }

    @PostMapping(value = "/{productId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('FARMER')")
    public ProductResponses.Item uploadImage(@PathVariable("productId") UUID productId, @RequestHeader("X-User-Id") UUID farmerId,
            @RequestHeader("X-User-Role") String role, @RequestPart("photo") org.springframework.web.multipart.MultipartFile photo) {
        requireFarmer(role); return service.uploadImage(productId, farmerId, photo);
    }

    @DeleteMapping("/{productId}/image")
    @PreAuthorize("hasRole('FARMER')")
    public ProductResponses.Item removeImage(@PathVariable("productId") UUID productId, @RequestHeader("X-User-Id") UUID farmerId,
            @RequestHeader("X-User-Role") String role) { requireFarmer(role); return service.removeImage(productId, farmerId); }

    @GetMapping("/images/{filename}")
    public ResponseEntity<Resource> image(@PathVariable("filename") String filename) {
        if (!filename.matches("[A-Za-z0-9-]+\\.(jpg|png|webp)")) return ResponseEntity.badRequest().build();
        var resource = new FileSystemResource(Path.of(System.getProperty("product.image.dir", "data/product-images"), filename));
        return resource.exists() ? ResponseEntity.ok().body(resource) : ResponseEntity.notFound().build();
    }

    private void requireFarmer(String role) {
        if (!"FARMER".equals(role)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "Farmer role is required");
        }
    }
}
