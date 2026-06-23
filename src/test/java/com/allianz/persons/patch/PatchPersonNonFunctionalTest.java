package com.allianz.persons.patch;

import static com.allianz.constants.PersonIdType.INT;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.constants.requestenums.ErrorCode.CE031;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.constants.ContractType;
import com.allianz.data.PatchPersonData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.PatchPersonRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PatchPersonNonFunctionalTest {

  private final PatchPersonRequest api = new PartyMgmtApiProvider().getModifyPersonRequest();
  private final PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
  private PostPersonsVerification personResponse;

  @BeforeClass
  public void createPersonInTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelPRAddress();
    personResponse =
        apiPerson
            .builder()
            .contractNumber(PostPersonData.INT_CONTRACT)
            .contractNumberType(ContractType.INT.toString())
            .body(JsonUtils.serialize(requestModel))
            .performRequest()
            .is201WithSuccessScheme();
  }

  @Test(description = "Check error response when empty request body")
  public void emptyBodyTest() {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .body("")
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE002));
  }

  @Test(description = "Check error response when general syntax error in the response")
  public void generalSyntaxErrorTest() {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .body("[,]")
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE031));
  }

  @Test(description = "Check error response when invalid content-type")
  public void invalidContentTypeHeaderTest() {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .contentType(ContentType.TEXT.toString())
        .addPatchOperation(PatchPersonData.getValidVulnerabilityPatchRequestModel())
        .performRequest()
        .is415WithErrorScheme()
        .consistOfError(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }
}
