package com.allianz.constants;

public class PostPaymentDataRequestFields {
  public static final String TYPE = "type";

  public static class IbanFields {
    public static final String IBAN = "iban";
    public static final String BIC = "bic";
  }

  public static class LocalBankAccountFields {
    public static final String LOCAL_ACCOUNT_NUMBER = "localAccountNumber";
    public static final String LOCAL_BANK_CODE = "localBankCode";
    public static final String COUNTRY_CODE = "countryCode";
  }
}
