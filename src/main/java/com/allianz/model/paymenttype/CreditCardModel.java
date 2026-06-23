package com.allianz.model.paymenttype;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
public class CreditCardModel extends PaymentTypeModel {
  private String cardHolder;
  private String cardNumber;
}
