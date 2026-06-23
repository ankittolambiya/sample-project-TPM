package com.allianz.model.responses.persons;

import lombok.Data;

@Data
public class PhoneNumber {
  private String phoneNumber;
  private String phoneNumberType;
  private String contactChannelId;
  private boolean allowedForAdvertisement;
}
