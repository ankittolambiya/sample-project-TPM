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
public class Email {
  private String email;
  private Boolean allowedForAdvertisement;

  public Email(String email) {
    this.email = email;
  }
}
