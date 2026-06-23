package com.allianz.model.paymenttype;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
public class IbanModel extends PaymentTypeModel {
  private String iban;
  private String bic;
  private String bankAccountStatus;
  private boolean disbursement;
}
