package edu.capstone.inventoryservice;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderFinalityRepository extends JpaRepository<OrderFinality, UUID> {}
