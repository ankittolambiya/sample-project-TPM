package com.allianz.persons.paymentdata.post;

import static com.allianz.constants.PartyValidationRule.BIC_IS_REQUIRED_VR;
import static com.allianz.constants.PartyValidationRule.FIRST_CHARACTERS_IBAN_MUST_MATCH_COUNTRY_CODE_VR;
import static com.allianz.constants.PartyValidationRule.MUST_MATCH_SUBMITTED_IBAN_VR;
import static com.allianz.constants.PartyValidationRule.PROVIDED_ACCOUNT_NUMBER_EXIST_VR;
import static com.allianz.constants.PartyValidationRule.VR_MAX_LENGTH;
import static com.allianz.constants.PaymentCreationType.IBAN;
import static com.allianz.constants.PaymentCreationType.LOCAL_BANK_ACCOUNT;
import static com.allianz.constants.PostPaymentDataRequestFields.IbanFields;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.COUNTRY_CODE;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.LOCAL_ACCOUNT_NUMBER;
import static com.allianz.constants.PostPaymentDataRequestFields.TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE022;
import static com.allianz.constants.requestenums.ErrorCode.CE029;
import static com.allianz.constants.requestenums.ErrorCode.CE033;
import static com.allianz.data.GetPersonData.MORE_THEN_ONE_PERSON_FOUND_EXT_ID;
import static com.allianz.data.PostPaymentData.COMPANY_ID;
import static com.allianz.data.PostPaymentData.IBAN_MISMATCH_BIC;
import static com.allianz.data.PostPaymentData.IBAN_WHICH_REQUIRED_BIC;
import static com.allianz.data.PostPaymentData.MISMATCH_COUNTRY_CODE_IBAN;
import static com.allianz.data.PostPaymentData.NON_EXISTENT_PERSON_ID;
import static com.allianz.data.PostPaymentData.PERSON_WITH_EXISTENT_BANK_ACCOUNT;
import static com.allianz.data.PostPaymentData.PERSON_WITH_EXISTENT_IBAN;
import static com.allianz.data.PostPaymentData.PERSON_WITH_INVALID_IBAN_PROVIDED;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.constants.ContractType;
import com.allianz.constants.PaymentCreationType;
import com.allianz.constants.PersonIdType;
import com.allianz.data.PostPaymentData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.PostPersonsPaymentDataRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.StringUtils;
import java.util.Map;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

public class PostPaymentDataNegativeTest {
  PostPersonsPaymentDataRequest api = new PartyMgmtApiProvider().getPersonsPaymentDataRequest();
  PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
  String personId;

  @BeforeTest
  public void createPersonForTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelPRAddress();
    personId =
        apiPerson
            .builder()
            .contractNumber(PostPersonData.INT_CONTRACT)
            .contractNumberType(ContractType.INT.toString())
            .body(JsonUtils.serialize(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .checkLocationHeader()
            .getIntPersonId();
  }

  @Test(
      description = "Check error when parameters has invalid length",
      dataProvider = "getParametersWithInvalidLengthByPaymentType",
      dataProviderClass = PostPaymentData.class)
  public void parameterHasInvalidLengthTest(
      PaymentCreationType paymentType, String parameter, String value, String validationRule) {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(paymentType);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, parameter, value);

    api.builder()
        .personId(personId)
        .personIdType(PersonIdType.INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE004).invalidParameter(parameter).validationRule(validationRule));
  }

  @Test(description = "Check error when person Id has exceeded length")
  public void personIdHasExceededLengthTest() {
    api.builder()
        .personId(StringUtils.generateRandomString(255))
        .personIdType(PersonIdType.INT.toString())
        .body(PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN))
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("personId")
                .validationRule(String.format(VR_MAX_LENGTH, 254)));
  }

  @Test(description = "Check error when personIdType has unsupported value")
  public void unsupportedPersonIdTypeTest() {
    api.builder()
        .personId(personId)
        .personIdType("internal")
        .body(PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN))
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014).invalidParameter("personIdType").supportedValues(PersonIdType.values()));
  }

  @Test(description = "Check error when personId has blank value (contains only spaces)")
  public void personIdHasBlankValueTest() {
    api.builder()
        .personId("  ")
        .personIdType(PersonIdType.INT.name())
        .body(PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN))
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE033).invalidParameter("personId"));
  }

  @Test(
      description =
          "Check error when person not found by EXT person Id (during retrieving internal id)")
  public void personNotFoundByExtIdTest() {
    api.builder()
        .personId(StringUtils.generateRandomString(254))
        .personIdType(PersonIdType.EXT.name())
        .body(PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN))
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("personId"));
  }

  @Test(
      description =
          "Check error when more then one person found by EXT person Id (during retrieving internal id)")
  public void moreThenOnePersonFoundTest() {
    api.builder()
        .personId(MORE_THEN_ONE_PERSON_FOUND_EXT_ID)
        .personIdType(PersonIdType.EXT.name())
        .body(PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN))
        .performRequest()
        .is409WithErrorScheme()
        .consistOfError(error(CE022).invalidParameter("personId"));
  }

  @Test(
      description = "Check error when missing required parameter",
      dataProvider = "getRequiredParametersByPaymentType",
      dataProviderClass = PostPaymentData.class)
  public void missingRequiredParameterTest(PaymentCreationType paymentType, String parameter) {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(paymentType);
    String modifiedBody = JsonUtils.removeFieldByJsonPath(requestBody, parameter);

    api.builder()
        .personId(personId)
        .personIdType(PersonIdType.INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(parameter));
  }

  @Test(
      description = "Check error when required parameter has empty value",
      dataProvider = "getRequiredParametersByPaymentType",
      dataProviderClass = PostPaymentData.class)
  public void requiredParameterHasEmptyValueTest(
      PaymentCreationType paymentType, String parameter) {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(paymentType);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, parameter, "");

    api.builder()
        .personId(personId)
        .personIdType(PersonIdType.INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(parameter));
  }

  @Test(description = "Check error when payment type has unsupported value")
  public void paymentDataTypeHasUnsupportedValueTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, TYPE, "QQ");

    api.builder()
        .personId(personId)
        .personIdType(PersonIdType.INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014).invalidParameter(TYPE).supportedValues(PaymentCreationType.values()));
  }

  @Test(
      description =
          "Check error during IBAN payments creation request when 'IBAN' mismatch country code (first validation)")
  public void ibanMismatchCountryCodeTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, IbanFields.IBAN, MISMATCH_COUNTRY_CODE_IBAN);

    api.builder()
        .personId(personId)
        .personIdType(PersonIdType.INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005)
                .invalidParameter(IbanFields.IBAN)
                .validationRule(FIRST_CHARACTERS_IBAN_MUST_MATCH_COUNTRY_CODE_VR));
  }

  @Test(description = "Check error when provided nonexistent person id")
  public void nonexistentPersonIdTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);

    api.builder()
        .personId(NON_EXISTENT_PERSON_ID)
        .personIdType(PersonIdType.INT.toString())
        .body(requestBody)
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("personId"));
  }

  @Test(description = "Check error when provided person id is NOT a person")
  public void partyIsNotPersonTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);

    api.builder()
        .personId(COMPANY_ID)
        .personIdType(PersonIdType.INT.toString())
        .body(requestBody)
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("personId"));
  }

  @Test(description = "Check error when provided IBAN already exist on a person")
  public void providedIbanAlreadyExistOnPersonTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, IbanFields.IBAN, PERSON_WITH_EXISTENT_IBAN.second());

    api.builder()
        .personId(PERSON_WITH_EXISTENT_IBAN.first())
        .personIdType(PersonIdType.INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE005).validationRule(PROVIDED_ACCOUNT_NUMBER_EXIST_VR));
  }

  @Test(description = "Check error when provided IBAN is invalid during creation payment data")
  public void invalidIbanProvidedTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, IbanFields.IBAN, PERSON_WITH_INVALID_IBAN_PROVIDED.second());

    api.builder()
        .personId(PERSON_WITH_INVALID_IBAN_PROVIDED.first())
        .personIdType(PersonIdType.INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE005).invalidParameter(IbanFields.IBAN));
  }

  // The test is disabled because the IBAN with required BIC is no longer throwing an error in ABS
  @Test(description = "Check error when BIC is required for provided IBAN", enabled = false)
  public void bicIsRequiredForIbanTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyOnlyRequiredFields(IBAN);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, IbanFields.IBAN, IBAN_WHICH_REQUIRED_BIC);

    api.builder()
        .personId(personId)
        .personIdType(PersonIdType.INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005).invalidParameter(IbanFields.BIC).validationRule(BIC_IS_REQUIRED_VR));
  }

  @Test(description = "Check error when provided BIC is not match to specified IBAN")
  public void bicMismatchProvidedIbanTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody,
            Map.ofEntries(
                Map.entry(IbanFields.IBAN, IBAN_MISMATCH_BIC.first()),
                Map.entry(IbanFields.BIC, IBAN_MISMATCH_BIC.second())));

    api.builder()
        .personId(personId)
        .personIdType(PersonIdType.INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005)
                .invalidParameter(IbanFields.BIC)
                .validationRule(MUST_MATCH_SUBMITTED_IBAN_VR));
  }

  @Test(
      description =
          "Check error during LocalBankAccount payments creation when specified country code not found in datalist")
  public void countryCodeMismatchDataListLocalBankAccountTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(LOCAL_BANK_ACCOUNT);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, COUNTRY_CODE, "QQ");

    api.builder()
        .personId(personId)
        .personIdType(PersonIdType.INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE029).invalidParameter(COUNTRY_CODE));
  }

  @Test(
      description =
          "Check error during LocalBankAccount payments creation when specified accountNumber exist on a person")
  public void accountAlreadyExistLocalBankAccountTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(LOCAL_BANK_ACCOUNT);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, LOCAL_ACCOUNT_NUMBER, PERSON_WITH_EXISTENT_BANK_ACCOUNT.second());

    api.builder()
        .personId(PERSON_WITH_EXISTENT_BANK_ACCOUNT.first())
        .personIdType(PersonIdType.INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE005).validationRule(PROVIDED_ACCOUNT_NUMBER_EXIST_VR));
  }
}
