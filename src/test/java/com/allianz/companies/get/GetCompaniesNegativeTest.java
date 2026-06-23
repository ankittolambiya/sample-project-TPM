package com.allianz.companies.get;

import static com.allianz.constants.PartyValidationRule.ONE_QUERY_PARAMETER_MUST_BE_PROVIDED_VR;
import static com.allianz.constants.PartyValidationRule.VR_MAX_LENGTH;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE006;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.companies.GetCompaniesRequest;
import com.allianz.utils.StringUtils;
import org.testng.annotations.Test;

public class GetCompaniesNegativeTest {

  private final GetCompaniesRequest api = new PartyMgmtApiProvider().getCompaniesRequest();

  @Test(description = "Check error when customer number is not set")
  public void getCompaniesNoCustomerNumberTest() {
    api.builder()
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE006).validationRule(ONE_QUERY_PARAMETER_MUST_BE_PROVIDED_VR));
  }

  @Test(description = "Check error when customer Number max length exceeded")
  public void getContractWithOtherClassIDsTest() {
    api.builder()
        .customerNumber(StringUtils.generateRandomString(21))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004).validationRule("customerNumber", String.format(VR_MAX_LENGTH, 20)));
  }
}
