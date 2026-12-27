package edu.capstone.farmerservice;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "farmer_profiles")
public class FarmerProfile {
   @Id
   private UUID id;
   @Column(name = "farm_name", nullable = false, length = 120)
   private String farmName;
   @Column(nullable = false, length = 100)
   private String village;
   @Column(nullable = false, length = 100)
   private String district;
   @Column(nullable = false, length = 100)
   private String state;
   @ElementCollection(fetch = FetchType.EAGER)
   @CollectionTable(name = "farmer_crops", joinColumns = @JoinColumn(name = "farmer_id"))
   @Column(name = "crop", nullable = false, length = 80)
   private List<String> cropsGrown = new ArrayList<>();
   @Column(name = "bank_name", nullable = false, length = 120)
   private String bankName;
   @Column(name = "bank_ifsc", nullable = false, length = 20)
   private String bankIfsc;
   @Column(name = "bank_account_number", nullable = false, length = 40)
   private String bankAccountNumber;

   protected FarmerProfile() {
   }

   public FarmerProfile(UUID id, FarmerRequests.Profile request) {
      this.id = id;
      this.update(request);
   }

   public void update(FarmerRequests.Profile request) {
      this.farmName = request.farmName().trim();
      this.village = request.village().trim();
      this.district = request.district().trim();
      this.state = request.state().trim();
      this.cropsGrown.clear();
      request.cropsGrown().stream().map(String::trim).filter(crop -> !crop.isBlank()).forEach(this.cropsGrown::add);
      this.bankName = request.bankName().trim();
      this.bankIfsc = request.bankIfsc().trim().toUpperCase(Locale.ROOT);
      this.bankAccountNumber = request.bankAccountNumber().trim();
   }

   public UUID getId() {
      return this.id;
   }

   public String getFarmName() {
      return this.farmName;
   }

   public String getVillage() {
      return this.village;
   }

   public String getDistrict() {
      return this.district;
   }

   public String getState() {
      return this.state;
   }

   public List<String> getCropsGrown() {
      return this.cropsGrown;
   }

   public String getBankName() {
      return this.bankName;
   }

   public String getBankIfsc() {
      return this.bankIfsc;
   }

   public String getBankAccountNumber() {
      return this.bankAccountNumber;
   }
}
