package com.allianz.persons.post;

import static com.allianz.constants.ContractType.INT;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.data.PostPersonData.INT_CONTRACT;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

public class PostPersonsNonFunctionalTest {

  private final PostPersonsRequest api = new PartyMgmtApiProvider().getCreatePersonsRequest();

  @Test(description = "Check error when no body in the request")
  public void noBodyInRequestTest() {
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
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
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
