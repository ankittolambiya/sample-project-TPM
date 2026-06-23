package com.allianz.model.responses.persons;

import lombok.Data;

@Data
public class Email {
  private String email;
  private String contactChannelId;
  private boolean allowedForAdvertisement;
}
