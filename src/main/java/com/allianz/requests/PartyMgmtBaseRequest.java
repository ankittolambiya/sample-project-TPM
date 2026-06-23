package com.allianz.requests;

import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PartyMgmtBaseRequest extends BFIRequest {

  private static final String CLIENT_ID_PROPERTY = "travel_party_username";
  private static final String CLIENT_PASSWORD_PROPERTY = "travel_party_password";

  protected PartyMgmtBaseRequest() {
    super(CLIENT_ID_PROPERTY, CLIENT_PASSWORD_PROPERTY);
  }

  public static class Endpoints {

    private static final String RESOURCE_PATH = "/Travel/Contracts/Parties/2.0";
    public static final String COMPANIES = RESOURCE_PATH + "/companies";
    public static final String PERSONS = RESOURCE_PATH + "/persons";
    public static final String PERSON = PERSONS + "/%s";
    public static final String COMPANY = COMPANIES + "/%s";
    public static final String PERSONS_PAYMENT_DATA = PERSON + "/payment-data";
    public static final String PERSONS_PATCH_PAYMENT_DATA = PERSONS_PAYMENT_DATA + "/%s";
    public static final String COMPANIES_PAYMENT_DATA = COMPANY + "/payment-data";
    public static final String PERSONS_EMAILS = PERSON + "/emails";
    public static final String PERSONS_PATCH_EMAIL = PERSONS_EMAILS + "/%s";
    public static final String PERSONS_SMS = PERSON + "/sms";
    public static final String PERSONS_PATCH_SMS = PERSONS_SMS + "/%s";
    public static final String PERSONS_PHONE_NUMBERS = PERSON + "/phonenumbers";
    public static final String PERSONS_PATCH_PHONE_NUMBERS = PERSONS_PHONE_NUMBERS + "/%s";
    public static final String PERSONS_POST = PERSON + "/post";
    public static final String PERSONS_PATCH_POST = PERSONS_POST + "/%s";

    private Endpoints() {}
  }
}
