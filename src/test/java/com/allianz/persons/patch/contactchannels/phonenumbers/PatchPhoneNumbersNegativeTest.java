package com.allianz.persons.patch.contactchannels.phonenumbers;

import static com.allianz.constants.ContactChannelPatchPatchParameters.CONTACT_CHANNEL_ID;
import static com.allianz.constants.ContactChannelPatchPatchParameters.OP;
import static com.allianz.constants.ContactChannelPatchPatchParameters.PATH;
import static com.allianz.constants.ContactChannelPatchPatchParameters.PERSON_ID;
import static com.allianz.constants.ContactChannelPatchPatchParameters.PERSON_ID_TYPE;
import static com.allianz.constants.ContactChannelPatchPatchParameters.VALUE;
import static com.allianz.constants.ContactChannelsPatchPath.ALLOWED_FOR_ADVERTISEMENT;
import static com.allianz.constants.ContractType.EXT;
import static com.allianz.constants.PartyValidationRule.VR_MAX_LENGTH;
import static com.allianz.constants.PartyValidationRule.VR_MIN_ARRAY_SIZE;
import static com.allianz.constants.PartyValidationRule.WRONG_DATA_FORMAT_BOOLEAN_VR;
import static com.allianz.constants.PatchPersonParameters.MAX_ALLOWED_PERSON_TYPE_ID_LENGTH;
import static com.allianz.constants.PersonIdType.INT;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE022;
import static com.allianz.constants.requestenums.PatchOperation.REPLACE;
import static com.allianz.data.GetPersonData.MORE_THEN_ONE_PERSON_FOUND_EXT_ID;
import static com.allianz.data.PatchPaymentData.COMPANY_ID;
import static com.allianz.data.PatchPaymentData.NON_EXISTENT_PERSON_ID;
import static com.allianz.data.PatchPhoneNumbersData.MAX_ALLOWED_CONTACT_CHANNEL_ID_LENGTH;
import static com.allianz.data.PatchPhoneNumbersData.NON_EXISTING_CONTACT_CHANNEL_ID;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.constants.ContractType;
import com.allianz.constants.PersonIdType;
import com.allianz.data.PatchPhoneNumbersData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.model.jsonpatch.JsonPatchReplaceRequestModel;
import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.model.responses.persons.PhoneNumber;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.requests.persons.PatchPersonPhoneNumbersRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.StringUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PatchPhoneNumbersNegativeTest {
  private PhoneNumber phoneNumber;
  private final PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
  private final PatchPersonPhoneNumbersRequest apiPhoneNumbers =
      new PartyMgmtApiProvider().getModifyPersonPhoneNumbersRequest();
  private final GetPersonsRequest apiGetPerson = new PartyMgmtApiProvider().getPersonsRequest();
  private PostPersonsVerification personResponse;

  @BeforeMethod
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

    phoneNumber =
        apiGetPerson
            .getPerson(personResponse.getIntPersonId(), PersonIdType.INT.toString())
            .is200()
            .getResponseModel()
            .getPhoneNumbers()[0];
  }

  @Test(
      description = "Check error message when missing required parameter",
      dataProvider = "getModelsWithMissingRequiredParameter",
      dataProviderClass = PatchPhoneNumbersData.class)
  public void missingRequiredParameterTest(JsonPatchRequestModel model, String missingParameter) {
    apiPhoneNumbers
        .builder()
        .personId(personResponse.getExtPersonId())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(String.format(missingParameter, 0)));
  }

  @Test(description = "Check error message when person Id has exceeded length")
  public void exceededLengthPersonIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getPhoneNumbersAllowedFoAdvertisementPatchRequestModel(
            !phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(StringUtils.generateRandomString(MAX_ALLOWED_PERSON_TYPE_ID_LENGTH + 1))
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(PERSON_ID)
                .validationRule(String.format(VR_MAX_LENGTH, MAX_ALLOWED_PERSON_TYPE_ID_LENGTH)));
  }

  @Test(description = "Check error message when contact channel id has exceeded length")
  public void exceededLengthContactChannelIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getPhoneNumbersAllowedFoAdvertisementPatchRequestModel(
            !phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(personResponse.getIntPersonId())
        .contactChannelId(
            StringUtils.generateRandomString(MAX_ALLOWED_CONTACT_CHANNEL_ID_LENGTH + 1))
        .addPatchOperation(patchOperation)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(CONTACT_CHANNEL_ID)
                .validationRule(
                    String.format(VR_MAX_LENGTH, MAX_ALLOWED_CONTACT_CHANNEL_ID_LENGTH)));
  }

  @Test(description = "Check error message when empty PATCH operations array")
  public void emptyPatchOpsArrayTest() {
    apiPhoneNumbers
        .builder()
        .personId(personResponse.getIntPersonId())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation()
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("[]")
                .validationRule(String.format(VR_MIN_ARRAY_SIZE, 1)));
  }

  @Test(description = "Check error message when empty body")
  public void emptyBodyTest() {
    apiPhoneNumbers
        .builder()
        .body("")
        .personId(personResponse.getIntPersonId())
        .contactChannelId(phoneNumber.getContactChannelId())
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE002));
  }

  @Test(description = "Check error message when invalid contentType")
  public void invalidContentTypeTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getPhoneNumbersAllowedFoAdvertisementPatchRequestModel(
            !phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(personResponse.getExtPersonId())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation()
        .contentType(ContentType.HTML)
        .addPatchOperation(patchOperation)
        .performRequest()
        .is415WithErrorScheme()
        .consistOfError(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }

  @Test(description = "Check error message when unsupported [].path value")
  public void unsupportedPatchPathTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getIncorrectPathModel(!phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014)
                .invalidParameter(String.format(PATH, 0))
                .supportedValues(ALLOWED_FOR_ADVERTISEMENT.getPath()));
  }

  @Test(
      description = "Check error message when unsupported [].op value",
      dataProvider = "getModelsWithUnsupportedPatchOp",
      dataProviderClass = PatchPhoneNumbersData.class)
  public void unsupportedPatchOpTest(JsonPatchRequestModel model) {
    apiPhoneNumbers
        .builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014)
                .invalidParameter(String.format(OP, 0))
                .supportedValues(REPLACE.toString().toLowerCase()));
  }

  @Test(description = "Check error message when unsupported personIdType value")
  public void unsupportedPersonIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getPhoneNumbersAllowedFoAdvertisementPatchRequestModel(
            !phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(StringUtils.generateRandomStringSymbols(5))
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014).invalidParameter(PERSON_ID_TYPE).supportedValues(PersonIdType.values()));
  }

  @Test(
      description = "Check error message when [].value has invalid data format.",
      dataProvider = "getModelsWithInvalidDataFormat",
      dataProviderClass = PatchPhoneNumbersData.class)
  public void invalidDataFormatTest(JsonPatchRequestModel model) {
    apiPhoneNumbers
        .builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(String.format(VALUE, 0))
                .validationRule(WRONG_DATA_FORMAT_BOOLEAN_VR));
  }

  @Test(description = "Check error message when non-existing personId")
  public void nonExistentPersonIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getPhoneNumbersAllowedFoAdvertisementPatchRequestModel(
            !phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(NON_EXISTENT_PERSON_ID)
        .personIdType(INT.toString())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(PERSON_ID));
  }

  @Test(description = "Check error message when personId is NOT a person")
  public void personIdNotPersonTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getPhoneNumbersAllowedFoAdvertisementPatchRequestModel(
            !phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(COMPANY_ID)
        .personIdType(INT.toString())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(PERSON_ID));
  }

  @Test(description = "Check error message when more then one person found")
  public void moreThenOnePersonFoundTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getPhoneNumbersAllowedFoAdvertisementPatchRequestModel(
            !phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(MORE_THEN_ONE_PERSON_FOUND_EXT_ID)
        .personIdType(EXT.toString())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is409WithErrorScheme()
        .consistOfError(error(CE022).invalidParameter(PERSON_ID));
  }

  @Test(description = "Check error message when submit non-existing contact channel id ")
  public void nonExistingContactChannelIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getPhoneNumbersAllowedFoAdvertisementPatchRequestModel(
            !phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .contactChannelId(NON_EXISTING_CONTACT_CHANNEL_ID)
        .addPatchOperation(patchOperation)
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(CONTACT_CHANNEL_ID));
  }
}
