package com.allianz.model.responses.persons;

import com.allianz.model.*;
import com.allianz.model.paymenttype.PaymentTypeModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
@Data
public class GetPersonResponseModel {
  private String intPersonId;
  private String extPersonId;
  private String vatId;
  private String customerNumber;
  private String firstName;
  private String lastName;
  private String maidenName;
  private String birthDate;
  private String genderIdentity;
  private String personalTitle;
  private String degree;
  private String language;
  private Email[] emails;
  private PhoneNumber[] phoneNumbers;
  private Sms[] sms;
  private Post[] post;
  private AddressModel[] addresses;
  private PaymentTypeModel[] paymentData;
  private VulnerabilityModel vulnerability;
}
