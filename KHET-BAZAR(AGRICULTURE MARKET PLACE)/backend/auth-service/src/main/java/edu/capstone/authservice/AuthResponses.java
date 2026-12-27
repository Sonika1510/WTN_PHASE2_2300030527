package edu.capstone.authservice;

import java.util.UUID;

public final class AuthResponses {
   private AuthResponses() {
   }

   public record Profile(UUID userId, String email, Role role, String name, String phone, String deliveryAddress) {
      static AuthResponses.Profile from(Account account) {
         return new AuthResponses.Profile(
            account.getId(), account.getEmail(), account.getRole(), account.getName(), account.getPhone(), account.getDeliveryAddress()
         );
      }
   }

   public record Token(String accessToken, String tokenType, UUID userId, Role role) {
   }
}
