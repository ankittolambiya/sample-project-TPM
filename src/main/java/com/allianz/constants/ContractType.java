package com.allianz.constants;

public enum ContractType {
  EXT("externalContractNumber"),
  INT("contractNumber");

  private final String fullName;

  ContractType(String fullName) {
    this.fullName = fullName;
  }

  public String getFullName() {
    return fullName;
  }
}
