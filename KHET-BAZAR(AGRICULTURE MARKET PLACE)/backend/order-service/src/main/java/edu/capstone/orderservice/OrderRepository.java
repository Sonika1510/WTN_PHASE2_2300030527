package edu.capstone.orderservice;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<MarketplaceOrder, UUID> {
   List<MarketplaceOrder> findByBuyerIdOrderByCreatedAtDesc(UUID var1);

   List<MarketplaceOrder> findByFarmerIdOrderByCreatedAtDesc(UUID var1);
}
