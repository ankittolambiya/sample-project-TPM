package com.allianz.model.responses.persons;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
public class PostPersonsPaymentDataResponseModel {
  private String paymentDataId;
  private String intPersonId;
  private String extPersonId;
}
