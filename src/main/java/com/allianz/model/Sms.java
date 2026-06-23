package com.allianz.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Sms {
  private String phoneNumber;
  private Boolean allowedForAdvertisement;

  public Sms(String phoneNumber) {
    this.phoneNumber = phoneNumber;
  }
}
