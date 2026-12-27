package edu.capstone.authservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "users")
public class Account {
   @Id
   private UUID id;
   @Column(nullable = false, unique = true, length = 254)
   private String email;
   @Column(name = "password_hash", nullable = false, length = 100)
   private String passwordHash;
   @Enumerated(EnumType.STRING)
   @Column(nullable = false, length = 20)
   private Role role;
   @Column(nullable = false, length = 120)
   private String name;
   @Column(length = 30)
   private String phone;
   @Column(name = "delivery_address", length = 500)
   private String deliveryAddress;

   protected Account() {
   }

   public Account(String email, String passwordHash, Role role, String name, String phone, String deliveryAddress) {
      this.id = UUID.randomUUID();
      this.email = email;
      this.passwordHash = passwordHash;
      this.role = role;
      this.name = name;
      this.phone = phone;
      this.deliveryAddress = deliveryAddress;
   }

   public UUID getId() {
      return this.id;
   }

   public String getEmail() {
      return this.email;
   }

   public String getPasswordHash() {
      return this.passwordHash;
   }

   public Role getRole() {
      return this.role;
   }

   public String getName() {
      return this.name;
   }

   public String getPhone() {
      return this.phone;
   }

   public String getDeliveryAddress() {
      return this.deliveryAddress;
   }

   public void updateProfile(String name, String phone, String deliveryAddress) {
      this.name = name;
      this.phone = phone;
      this.deliveryAddress = deliveryAddress;
   }
}
