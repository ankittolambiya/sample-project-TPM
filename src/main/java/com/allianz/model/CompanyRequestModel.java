package com.allianz.model;

import com.allianz.model.common.Email;
import com.allianz.model.common.PhoneNumber;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.With;

@EqualsAndHashCode
@Builder
@Data
@With
public class CompanyRequestModel {

  private String name;
  private String language;
  private AddressModel[] addresses;
  private Email[] emails;
  private PhoneNumber[] phoneNumbers;
}
