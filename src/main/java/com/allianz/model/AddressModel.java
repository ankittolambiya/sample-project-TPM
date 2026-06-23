package com.allianz.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.With;

@Data
@Builder
@With
@AllArgsConstructor
@NoArgsConstructor
public class AddressModel {
  private String countryCode;
  private String postCode;
  private String city;
  private String street;
  private String streetNumber;
  private String addressType;
  private String stairwayNumber;
  private String doorNumber;
}
