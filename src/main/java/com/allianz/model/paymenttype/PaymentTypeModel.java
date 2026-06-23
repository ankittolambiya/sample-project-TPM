package com.allianz.model.paymenttype;

import com.allianz.constants.PaymentMethodType;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.EXISTING_PROPERTY,
    property = "type",
    visible = true)
@JsonSubTypes({
  @JsonSubTypes.Type(value = IbanModel.class, name = "IBAN"),
  @JsonSubTypes.Type(value = LocalBankAccountModel.class, name = "LocalBankAccount"),
  @JsonSubTypes.Type(value = CustomerAccountModel.class, name = "CustomerAccount"),
  @JsonSubTypes.Type(value = CreditCardModel.class, name = "CreditCard"),
  @JsonSubTypes.Type(value = PaymentSlipModel.class, name = "PaymentSlip")
})
public class PaymentTypeModel {
  private String id;
  private PaymentMethodType type;
}
