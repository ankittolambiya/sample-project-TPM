package com.allianz.persons.paymentdata.patch;

import static com.allianz.constants.ContractType.EXT;
import static com.allianz.constants.PartyValidationRule.VR_MAX_LENGTH;
import static com.allianz.constants.PartyValidationRule.VR_MIN_ARRAY_SIZE;
import static com.allianz.constants.PartyValidationRule.WRONG_DATA_FORMAT_BOOLEAN_VR;
import static com.allianz.constants.PartyValidationRule.WRONG_PAYMENT_METHOD_VR;
import static com.allianz.constants.PatchPaymentDataParameters.OP;
import static com.allianz.constants.PatchPaymentDataParameters.PATH;
import static com.allianz.constants.PatchPaymentDataParameters.PAYMENT_DATA_ID;
import static com.allianz.constants.PatchPaymentDataParameters.PERSON_ID;
import static com.allianz.constants.PatchPaymentDataParameters.VALUE;
import static com.allianz.constants.PersonIdType.INT;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE022;
import static com.allianz.constants.requestenums.ErrorCode.CE033;
import static com.allianz.constants.requestenums.PatchOperation.REPLACE;
import static com.allianz.data.GetPersonData.MORE_THEN_ONE_PERSON_FOUND_EXT_ID;
import static com.allianz.data.PatchPaymentData.AVAILABLE_PATH;
import static com.allianz.data.PatchPaymentData.COMPANY_ID;
import static com.allianz.data.PatchPaymentData.NON_EXISTENT_PERSON_ID;
import static com.allianz.data.PatchPaymentData.PERSON_WITH_UNSUPPORTED_PAYMENT_METHOD;
import static com.allianz.data.PatchPaymentData.getValidPatchRequestModel;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.constants.ContractType;
import com.allianz.constants.PaymentCreationType;
import com.allianz.constants.PersonIdType;
import com.allianz.data.PatchPaymentData;
import com.allianz.data.PostPaymentData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.PatchPaymentDataRequest;
import com.allianz.requests.persons.PostPersonsPaymentDataRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.ListUtils;
import com.allianz.utils.StringUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import java.util.Arrays;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PatchPaymentDataNegativeTest {

  private final PatchPaymentDataRequest api =
      new PartyMgmtApiProvider().getModifyPaymentDataRequest();
  private final PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
  private final PostPersonsPaymentDataRequest apiPaymentData =
      new PartyMgmtApiProvider().getPersonsPaymentDataRequest();
  private PostPersonsVerification personResponse;
  private String paymentDataId;
  private final PaymentCreationType paymentMethod =
      ListUtils.getRandomObject(Arrays.asList(PaymentCreationType.IBAN));

  @BeforeClass
  public void createPersonWithPaymentData() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelPRAddress();
    personResponse =
        apiPerson
            .builder()
            .contractNumber(PostPersonData.INT_CONTRACT)
            .contractNumberType(ContractType.INT.toString())
            .body(JsonUtils.serialize(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .checkLocationHeader();
    paymentDataId =
        apiPaymentData
            .builder()
            .personId(personResponse.getIntPersonId())
            .personIdType(INT.name())
            .body(PostPaymentData.getPaymentDataRequestBodyAllFields(paymentMethod))
            .performRequest()
            .getPaymentDataId();
  }

  @Test(
      description = "Modify payment data with missing required parameter",
      dataProvider = "getModelsWithMissingRequiredParameter",
      dataProviderClass = PatchPaymentData.class)
  public void missingRequiredParameterTest(JsonPatchRequestModel model, String missingParameter) {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(String.format(missingParameter, 0)));
  }

  @Test(description = "Modify payment data when [].path has empty value")
  public void emptyRequiredParameterTest() {
    JsonPatchRequestModel model = new JsonPatchRequestModel("", REPLACE, false);
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(String.format(PATH, 0)));
  }

  @Test(description = "Modify payment data when person Id has exceeded length")
  public void exceededLengthPersonIdTest() {
    api.builder()
        .personId(StringUtils.generateRandomString(255))
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(getValidPatchRequestModel())
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("personId")
                .validationRule(String.format(VR_MAX_LENGTH, 254)));
  }

  @Test(description = "Modify payment data with empty PATCH operations array")
  public void emptyPatchOpsArrayTest() {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation()
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("[]")
                .validationRule(String.format(VR_MIN_ARRAY_SIZE, 1)));
  }

  @Test(
      description = "Modify payment data when [].value has invalid data format.",
      dataProvider = "getModelsWithInvalidDataFormat",
      dataProviderClass = PatchPaymentData.class)
  public void invalidDataFormatTest(JsonPatchRequestModel model) {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(String.format(VALUE, 0))
                .validationRule(WRONG_DATA_FORMAT_BOOLEAN_VR));
  }

  @Test(
      description = "Modify payment data with unsupported [].path value",
      dataProvider = "getModelsWithUnsupportedPath",
      dataProviderClass = PatchPaymentData.class)
  public void unsupportedPatchPathTest(JsonPatchRequestModel model) {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014).invalidParameter(String.format(PATH, 0)).supportedValues(AVAILABLE_PATH));
  }

  @Test(
      description = "Modify payment data with unsupported [].op value",
      dataProvider = "getModelsWithUnsupportedPatchOp",
      dataProviderClass = PatchPaymentData.class)
  public void unsupportedPatchOpTest(JsonPatchRequestModel model) {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014)
                .invalidParameter(String.format(OP, 0))
                .supportedValues(REPLACE.toString().toLowerCase()));
  }

  @Test(description = "Modify payment data when personIdType has unsupported value")
  public void unsupportedPersonIdTypeTest() {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType("internal")
        .paymentDataId(paymentDataId)
        .addPatchOperation(getValidPatchRequestModel())
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014).invalidParameter("personIdType").supportedValues(PersonIdType.values()));
  }

  @Test(description = "Modify payment data with non-existent personId")
  public void nonExistentPersonIdTest() {
    api.builder()
        .personId(NON_EXISTENT_PERSON_ID)
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(getValidPatchRequestModel())
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("personId"));
  }

  @Test(
      description =
          "Modify payment data when provided personId has blank value (contains only spaces)")
  public void personIdHasBlankValueTest() {
    api.builder()
        .personId("  ")
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(getValidPatchRequestModel())
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE033).invalidParameter("personId"));
  }

  @Test(description = "Modify payment data when personId is NOT a person")
  public void personIdNotPersonTest() {
    api.builder()
        .personId(COMPANY_ID)
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(getValidPatchRequestModel())
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(PERSON_ID));
  }

  @Test(description = "Modify payment data with non-existent paymentDataId")
  public void nonExistentPaymentDataIdTest() {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId + 1)
        .addPatchOperation(getValidPatchRequestModel())
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(PAYMENT_DATA_ID));
  }

  @Test(description = "Modify payment data when payment method is NOT Bank Account")
  public void paymentMethodIsNotBankAccountTest() {
    api.builder()
        .personId(PERSON_WITH_UNSUPPORTED_PAYMENT_METHOD.first())
        .personIdType(INT.toString())
        .paymentDataId(PERSON_WITH_UNSUPPORTED_PAYMENT_METHOD.second())
        .addPatchOperation(getValidPatchRequestModel())
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005).invalidParameter(PAYMENT_DATA_ID).validationRule(WRONG_PAYMENT_METHOD_VR));
  }

  @Test(description = "Modify payment data when more then one person found")
  public void moreThenOnePersonFoundTest() {
    api.builder()
        .personId(MORE_THEN_ONE_PERSON_FOUND_EXT_ID)
        .personIdType(EXT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(getValidPatchRequestModel())
        .performRequest()
        .is409WithErrorScheme()
        .consistOfError(error(CE022).invalidParameter("personId"));
  }
}
