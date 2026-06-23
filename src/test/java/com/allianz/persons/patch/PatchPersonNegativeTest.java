package com.allianz.persons.patch;

import static com.allianz.constants.PartyValidationRule.VR_MAX_LENGTH;
import static com.allianz.constants.PartyValidationRule.VR_MIN_ARRAY_SIZE;
import static com.allianz.constants.PatchPersonParameters.OP;
import static com.allianz.constants.PatchPersonParameters.PATH;
import static com.allianz.constants.PatchPersonParameters.PERSON_ID;
import static com.allianz.constants.PatchPersonParameters.PERSON_ID_TYPE;
import static com.allianz.constants.PatchPersonParameters.VALUE;
import static com.allianz.constants.PatchPersonParameters.VALUE_COMMENT;
import static com.allianz.constants.PatchPersonParameters.VALUE_TYPE;
import static com.allianz.constants.PersonIdType.INT;
import static com.allianz.constants.PersonModPatchPath.VULNERABILITY;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.PatchOperation.ADD;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.constants.ContractType;
import com.allianz.constants.PersonIdType;
import com.allianz.constants.PersonModPatchPath;
import com.allianz.constants.VulnerabilityType;
import com.allianz.data.PatchPersonData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.model.VulnerabilityModel;
import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.PatchPersonRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.StringUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PatchPersonNegativeTest {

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

  @Test(
      description = "Check error response missing required parameter",
      dataProvider = "getModelsWithMissingRequiredParameter",
      dataProviderClass = PatchPersonData.class)
  public void missingRequiredParameterTest(JsonPatchRequestModel model, String missingParameter) {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(missingParameter));
  }

  @Test(description = "Check error response when empty array provided")
  public void emptyResponseArrayTest() {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("[]")
                .validationRule(String.format(VR_MIN_ARRAY_SIZE, 1)));
  }

  @Test(description = "Check error response when personId has invalid length")
  public void invalidPersonIdLengthTest() {
    api.builder()
        .personId(StringUtils.generateRandomString(255))
        .personIdType(INT.toString())
        .addPatchOperation(PatchPersonData.getValidVulnerabilityPatchRequestModel())
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(PERSON_ID)
                .validationRule(String.format(VR_MAX_LENGTH, 254)));
  }

  @Test(
      description = "Check error response when comment has invalid length",
      dataProvider = "getInvalidCommentLength",
      dataProviderClass = PatchPersonData.class)
  public void invalidCommentLengthTest(JsonPatchRequestModel model, String rule) {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004).invalidParameter(String.format(VALUE_COMMENT, 0)).validationRule(rule));
  }

  @Test(
      description = "Check error response when vatId value has invalid length",
      dataProvider = "getInvalidVatIdValueLength",
      dataProviderClass = PatchPersonData.class)
  public void invalidVatIdValueLengthTest(JsonPatchRequestModel model, String rule) {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004).invalidParameter(String.format(VALUE, 0)).validationRule(rule));
  }

  @Test(description = "Check error response when 'path' has unsupported value ")
  public void unsupportedPathValueTest() {
    JsonPatchRequestModel model =
        new JsonPatchRequestModel(
            "/vulnerability/type", ADD, PatchPersonData.generateValidVulnerability());
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014)
                .invalidParameter(String.format(PATH, 0))
                .supportedValues(PersonModPatchPath.getValues().toArray()));
  }

  @Test(
      description = "Check error response when 'op' has unsupported value",
      dataProvider = "getIncorrectPathModels",
      dataProviderClass = PatchPersonData.class)
  public void unsupportedOpValueTest(JsonPatchRequestModel model) {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014).invalidParameter(String.format(OP, 0)).supportedValues("replace", "add"));
  }

  @Test(description = "Check error response when 'personIdType' has unsupported value ")
  public void unsupportedPersonIdTypeTest() {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType("internal")
        .addPatchOperation(PatchPersonData.generateValidVulnerability())
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014).invalidParameter(PERSON_ID_TYPE).supportedValues(PersonIdType.values()));
  }

  @Test(description = "Check error response when 'value.type' has unsupported value ")
  public void unsupportedVulnerabilityTypeTest() {
    JsonPatchRequestModel model =
        new JsonPatchRequestModel(VULNERABILITY.getPath(), ADD, new VulnerabilityModel("", "1"));
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014)
                .invalidParameter(String.format(VALUE_TYPE, 0))
                .supportedValues(VulnerabilityType.values()));
  }

  @Test(description = "Check error response when person not found")
  public void personNotFoundTest() {
    api.builder()
        .personId(PatchPersonData.NON_EXISTENT_PERSON_ID)
        .personIdType(INT.toString())
        .addPatchOperation(PatchPersonData.getValidVulnerabilityPatchRequestModel())
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(PERSON_ID));
  }

  @Test(description = "Check error response when personId is not a person")
  public void companyIdProvidedTest() {
    api.builder()
        .personId(PatchPersonData.COMPANY_ID)
        .personIdType(INT.toString())
        .addPatchOperation(PatchPersonData.getValidVulnerabilityPatchRequestModel())
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(PERSON_ID));
  }
}
