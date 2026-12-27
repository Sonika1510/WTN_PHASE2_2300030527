package edu.capstone.orderservice;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
   List<CartItem> findByBuyerIdOrderById(UUID var1);

   Optional<CartItem> findByBuyerIdAndProductId(UUID var1, UUID var2);

   void deleteByBuyerId(UUID var1);
}
