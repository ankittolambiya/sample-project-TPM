package com.allianz.model.paymenttype;

import com.allianz.model.AddressModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
public class PaymentSlipModel extends PaymentTypeModel {
  private AddressModel address;
}
