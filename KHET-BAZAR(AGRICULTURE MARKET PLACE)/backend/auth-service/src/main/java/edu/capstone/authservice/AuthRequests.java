package edu.capstone.authservice;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AuthRequests {
   private AuthRequests() {
   }

   public record Login(@NotBlank @Email String email, @NotBlank String password) {
   }

   public record Register(
      @NotBlank @Email @Size(max = 254) String email,
      @NotBlank @Size(min = 8, max = 72) String password,
      @NotNull Role role,
      @NotBlank @Size(max = 120) String name,
      @Size(max = 30) String phone,
      @Size(max = 500) String deliveryAddress
   ) {
   }

   public record UpdateProfile(@NotBlank @Size(max = 120) String name, @Size(max = 30) String phone, @Size(max = 500) String deliveryAddress) {
   }
}
