package com.allianz.companies.paymentdata.post;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.constants.ContractType;
import com.allianz.data.PostCompanyData;
import com.allianz.data.PostPersonData;
import com.allianz.model.CompanyRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.companies.PostCompaniesPaymentDataRequest;
import com.allianz.requests.companies.PostCompaniesRequest;
import com.allianz.utils.JsonUtils;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

public class PostPaymentDataNonFunctionalTest {
  PostCompaniesPaymentDataRequest api = new PartyMgmtApiProvider().getCompaniesPaymentDataRequest();
  PostCompaniesRequest apiCompanies = new PartyMgmtApiProvider().getCreateCompaniesRequest();
  String companyId;

  @BeforeTest
  public void createCompanyForTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    companyId =
        apiCompanies
            .builder()
            .contractNumber(PostPersonData.INT_CONTRACT)
            .contractNumberType(ContractType.INT.toString())
            .body(JsonUtils.serialize(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .getCompanyId();
  }

  @Test(description = "Check error with empty body in the request")
  public void emptyBodyInRequestTest() {
    api.builder()
        .companyId(companyId)
        .body("")
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE002));
  }

  @Test(description = "Check error when unsupported content type in the request")
  public void unsupportedContentTypeTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    api.builder()
        .setContentType(ContentType.TEXT)
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is415WithErrorScheme()
        .containsError(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }
}
