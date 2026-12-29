package edu.capstone.farmerservice;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FarmerProfileService {
   private final FarmerProfileRepository profiles;

   public FarmerProfileService(FarmerProfileRepository profiles) {
      this.profiles = profiles;
   }

   @Transactional
   public FarmerResponses.Profile create(UUID farmerId, FarmerRequests.Profile request) {
      if (this.profiles.existsById(farmerId)) {
         throw new ResponseStatusException(HttpStatus.CONFLICT, "Farmer profile already exists");
      } else {
         return FarmerResponses.Profile.from((FarmerProfile)this.profiles.save(new FarmerProfile(farmerId, request)));
      }
   }

   @Transactional(readOnly = true)
   public FarmerResponses.Profile get(UUID farmerId) {
      return FarmerResponses.Profile.from(this.find(farmerId));
   }

   @Transactional
   public FarmerResponses.Profile update(UUID farmerId, FarmerRequests.Profile request) {
      FarmerProfile profile = this.find(farmerId);
      profile.update(request);
      return FarmerResponses.Profile.from(profile);
   }

   private FarmerProfile find(UUID farmerId) {
      return (FarmerProfile)this.profiles.findById(farmerId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer profile not found"));
   }
}
