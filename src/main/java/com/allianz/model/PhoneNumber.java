package com.allianz.model;

import lombok.*;

@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Data
public class PhoneNumber {
  private String phoneNumber;
  private String phoneNumberType;
  private Boolean allowedForAdvertisement;

  public PhoneNumber(String phoneNumber, String phoneNumberType) {
    this.phoneNumber = phoneNumber;
    this.phoneNumberType = phoneNumberType;
  }

  public PhoneNumber(String phoneNumber) {
    this.phoneNumber = phoneNumber;
  }
}
