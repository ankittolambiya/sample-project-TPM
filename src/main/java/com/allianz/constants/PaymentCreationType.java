package com.allianz.constants;

public enum PaymentCreationType {
  IBAN("IBAN"),
  LOCAL_BANK_ACCOUNT("LocalBankAccount");

  private final String value;

  PaymentCreationType(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return this.value;
  }
}
