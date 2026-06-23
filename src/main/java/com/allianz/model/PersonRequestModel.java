package com.allianz.model;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.With;

@EqualsAndHashCode
@Builder
@Data
@With
public class PersonRequestModel {

  private String firstName;
  private String lastName;
  private String maidenName;
  private String language;
  private String degree;
  private String birthDate;
  private String genderIdentity;
  private String personalTitle;
  private AddressModel[] addresses;
  private Email[] emails;
  private PhoneNumber[] phoneNumbers;
  private Sms[] sms;
  private Post[] post;
  private VulnerabilityModel vulnerability;
  private DataConsentAgreements[] dataConsentAgreements;
  private String extPersonId;
  private BeneficiarySynchronization beneficiarySynchronization;
}
