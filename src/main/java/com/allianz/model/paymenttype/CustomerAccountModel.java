package com.allianz.model.paymenttype;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
public class CustomerAccountModel extends PaymentTypeModel {
  private String accountNumber;
}
