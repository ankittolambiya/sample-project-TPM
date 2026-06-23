package com.allianz.model.responses.companies;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
public class PostCompaniesPaymentDataResponseModel {
  private String paymentDataId;
  private String companyId;
}
