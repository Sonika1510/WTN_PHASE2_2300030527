package edu.capstone.productservice;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {
    long countByFarmerId(UUID farmerId);
    long countByFarmerIdAndActiveTrue(UUID farmerId);
    long countByFarmerIdAndActiveFalse(UUID farmerId);
    List<Product> findByFarmerIdAndActiveTrueOrderByNameAsc(UUID farmerId);
    java.util.Optional<Product> findByFarmerIdAndCreationKey(UUID farmerId, String creationKey);
}
