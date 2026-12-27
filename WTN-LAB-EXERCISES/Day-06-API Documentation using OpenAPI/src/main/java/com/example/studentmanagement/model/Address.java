package com.example.studentmanagement.model;

import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "addresses")
@Schema(name = "Address", description = "Postal address associated with a student.")
public class Address {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Generated address ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long addressId;
    @Schema(description = "Street and building", example = "MG Road")
    private String street;
    @Schema(description = "City", example = "Vijayawada")
    private String city;
    @Schema(description = "Postal code", example = "520001")
    private String pincode;

    public Long getAddressId() { return addressId; }
    public void setAddressId(Long addressId) { this.addressId = addressId; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
}
