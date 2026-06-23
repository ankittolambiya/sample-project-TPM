package com.allianz.companies.post;

import static com.allianz.constants.ContractType.INT;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.data.PostCompanyData.INT_CONTRACT;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.data.PostCompanyData;
import com.allianz.model.CompanyRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.companies.PostCompaniesRequest;
import com.allianz.utils.JsonUtils;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

public class PostCompaniesNonFunctionalTest {

  private final PostCompaniesRequest api = new PartyMgmtApiProvider().getCreateCompaniesRequest();

  @Test(description = "Check error with empty body in the request")
  public void emptyBodyInRequestTest() {
    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body("")
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE002));
  }

  @Test(description = "Check error when unsupported content type in the request")
  public void unsupportedContentTypeTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    api.builder()
        .setContentType(ContentType.TEXT)
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is415WithErrorScheme()
        .containsError(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }
}
