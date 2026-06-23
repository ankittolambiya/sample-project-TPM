package com.allianz.constants;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum PaymentMethodType {
  @JsonProperty("IBAN")
  IBAN("IBAN"),
  @JsonProperty("LocalBankAccount")
  LOCAL_BANK_ACCOUNT("LocalBankAccount"),
  @JsonProperty("CustomerAccount")
  CUSTOMER_ACCOUNT("CustomerAccount"),
  @JsonProperty("CreditCard")
  CREDIT_CARD("CreditCard"),
  @JsonProperty("PaymentSlip")
  PAYMENT_SLIP("PaymentSlip");

  private final String value;

  PaymentMethodType(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return this.value;
  }
}
