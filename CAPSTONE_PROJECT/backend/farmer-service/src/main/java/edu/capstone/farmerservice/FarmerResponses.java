package edu.capstone.farmerservice;

import java.util.List;
import java.util.UUID;

public final class FarmerResponses {
   private FarmerResponses() {
   }

   public record Profile(
      UUID farmerId,
      String farmName,
      String village,
      String district,
      String state,
      List<String> cropsGrown,
      String bankName,
      String bankIfsc,
      String bankAccountMasked
   ) {
      static FarmerResponses.Profile from(FarmerProfile profile) {
         String account = profile.getBankAccountNumber();
         String masked = "*".repeat(Math.max(0, account.length() - 4)) + account.substring(Math.max(0, account.length() - 4));
         return new FarmerResponses.Profile(
            profile.getId(),
            profile.getFarmName(),
            profile.getVillage(),
            profile.getDistrict(),
            profile.getState(),
            List.copyOf(profile.getCropsGrown()),
            profile.getBankName(),
            profile.getBankIfsc(),
            masked
         );
      }
   }
}
