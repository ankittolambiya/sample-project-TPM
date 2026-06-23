package com.allianz.model.paymenttype;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
public class LocalBankAccountModel extends PaymentTypeModel {
  private String localAccountNumber;
  private String localBankCode;
  private String countryCode;
  private String bankAccountStatus;
  private boolean disbursement;
}
