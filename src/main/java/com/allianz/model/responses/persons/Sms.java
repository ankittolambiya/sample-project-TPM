package com.allianz.model.responses.persons;

import lombok.Data;

@Data
public class Sms {
  private String phoneNumber;
  private String contactChannelId;
  private boolean allowedForAdvertisement;
}
