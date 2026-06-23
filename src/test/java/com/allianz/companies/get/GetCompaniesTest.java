package com.allianz.companies.get;

import com.allianz.data.GetCompaniesData;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.companies.GetCompaniesRequest;
import com.allianz.utils.StringUtils;
import org.testng.annotations.Test;

public class GetCompaniesTest {

  private final GetCompaniesRequest api = new PartyMgmtApiProvider().getCompaniesRequest();

  private final GetCompaniesData data = new GetCompaniesData();

  @Test(description = "Check response when there is only one Company in Parties")
  public void getCompaniesPositiveTest() {
    api.builder()
        .customerNumber(data.getPositiveCustomerNumber())
        .performRequest()
        .is200WithSuccessScheme()
        .checkFieldPresent("$[*].companyId")
        .checkFieldPresent("$[*].companyName")
        .checkFieldPresent("$[*].customerNumber");
  }

  @Test(description = "Customer Number does not exist")
  public void getContractWithOtherClassIDsTest() {
    api.builder()
        .customerNumber(StringUtils.generateRandomString(10))
        .performRequest()
        .is200WithSuccessScheme()
        .checkResponseBody("[]");
  }
}
