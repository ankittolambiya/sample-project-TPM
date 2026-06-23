package com.allianz.model.responses.companies;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
public class CompanyResponseModel {
  private String companyId;
  private String companyName;
  private String customerNumber;
}
