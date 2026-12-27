package edu.capstone.orderservice;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderLineRepository extends JpaRepository<OrderLine, UUID> {
   List<OrderLine> findByOrderIdIn(List<UUID> var1);

   List<OrderLine> findByOrderId(UUID var1);
}
