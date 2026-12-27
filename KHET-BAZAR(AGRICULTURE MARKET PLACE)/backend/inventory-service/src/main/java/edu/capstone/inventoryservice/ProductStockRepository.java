package edu.capstone.inventoryservice;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductStockRepository extends JpaRepository<ProductStock, UUID> {}
