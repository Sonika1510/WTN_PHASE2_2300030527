package edu.capstone.farmerservice;

import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/farmers/me")
public class FarmerProfileController {
   private final FarmerProfileService service;

   public FarmerProfileController(FarmerProfileService service) {
      this.service = service;
   }

   @PostMapping
   @ResponseStatus(HttpStatus.CREATED)
   public FarmerResponses.Profile create(
      @RequestHeader("X-User-Id") UUID farmerId, @RequestHeader("X-User-Role") String role, @Valid @RequestBody FarmerRequests.Profile request
   ) {
      this.requireFarmer(role);
      return this.service.create(farmerId, request);
   }

   @GetMapping
   public FarmerResponses.Profile get(@RequestHeader("X-User-Id") UUID farmerId, @RequestHeader("X-User-Role") String role) {
      this.requireFarmer(role);
      return this.service.get(farmerId);
   }

   @PutMapping
   public FarmerResponses.Profile update(
      @RequestHeader("X-User-Id") UUID farmerId, @RequestHeader("X-User-Role") String role, @Valid @RequestBody FarmerRequests.Profile request
   ) {
      this.requireFarmer(role);
      return this.service.update(farmerId, request);
   }

   private void requireFarmer(String role) {
      if (!"FARMER".equals(role)) {
         throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Farmer role is required");
      }
   }
}
