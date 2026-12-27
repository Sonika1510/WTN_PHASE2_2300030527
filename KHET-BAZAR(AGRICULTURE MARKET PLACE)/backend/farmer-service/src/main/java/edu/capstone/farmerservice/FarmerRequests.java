package edu.capstone.farmerservice;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public final class FarmerRequests {
   private FarmerRequests() {
   }

   public record Profile(
      @NotBlank @Size(max = 120) String farmName,
      @NotBlank @Size(max = 100) String village,
      @NotBlank @Size(max = 100) String district,
      @NotBlank @Size(max = 100) String state,
      @NotEmpty List<@NotBlank @Size(max = 80) String> cropsGrown,
      @NotBlank @Size(max = 120) String bankName,
      @NotBlank @Size(max = 20) String bankIfsc,
      @NotBlank @Size(min = 6, max = 40) String bankAccountNumber
   ) {
   }
}
