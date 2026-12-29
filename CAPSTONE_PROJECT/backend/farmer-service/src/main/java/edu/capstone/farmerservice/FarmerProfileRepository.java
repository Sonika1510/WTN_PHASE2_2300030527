package edu.capstone.farmerservice;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FarmerProfileRepository extends JpaRepository<FarmerProfile, UUID> {
}
