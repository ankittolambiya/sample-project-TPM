package com.allianz.persons.post;

import static com.allianz.constants.ContractType.INT;
import static com.allianz.constants.PartyValidationRule.BENEFICIARY_IS_ALREADY_CONNECTED_TO_PERSON;
import static com.allianz.constants.PartyValidationRule.BENEFICIARY_IS_NOT_MATCHED;
import static com.allianz.constants.PartyValidationRule.MIN_ONE_ARRAY_ITEM_VR;
import static com.allianz.constants.PartyValidationRule.VR_CANNOT_CONTAIN_MORE_ONE_OBJECTS;
import static com.allianz.constants.PartyValidationRule.VR_MAX_LENGTH;
import static com.allianz.constants.PartyValidationRule.VR_MIN_LENGTH;
import static com.allianz.constants.PartyValidationRule.VR_MUST_HAVE_UNIQUE_VALUE;
import static com.allianz.constants.PartyValidationRule.VR_MUST_NOT_CONTAIN_NULL_ITEMS;
import static com.allianz.constants.PartyValidationRule.VR_POST_NOT_ALLOWED_WITH_MULTIPLE_ADDRESSES;
import static com.allianz.constants.PostPersonsParameters.ADDRESS_COUNTRY_CODE;
import static com.allianz.constants.PostPersonsParameters.ADDRESS_TYPE;
import static com.allianz.constants.PostPersonsParameters.BENEFICIARY_SYNCHRONIZATION_BENEFICIARY_NUMBER;
import static com.allianz.constants.PostPersonsParameters.BENEFICIARY_SYNCHRONIZATION_BP_CONTRACT_NUMBER;
import static com.allianz.constants.PostPersonsParameters.BIRTH_DATE;
import static com.allianz.constants.PostPersonsParameters.CONTRACT_NUMBER;
import static com.allianz.constants.PostPersonsParameters.CONTRACT_NUMBER_TYPE;
import static com.allianz.constants.PostPersonsParameters.DATA_CONSENT_AGREEMENTS_TYPE;
import static com.allianz.constants.PostPersonsParameters.DATA_CONSENT_AGREEMENTS_TYPE_UNIQUE;
import static com.allianz.constants.PostPersonsParameters.EMAIL;
import static com.allianz.constants.PostPersonsParameters.EMAILS;
import static com.allianz.constants.PostPersonsParameters.EXT_PERSON_ID;
import static com.allianz.constants.PostPersonsParameters.GENDER;
import static com.allianz.constants.PostPersonsParameters.PHONE_NUMBERS;
import static com.allianz.constants.PostPersonsParameters.PHONE_NUMBER_TYPE;
import static com.allianz.constants.PostPersonsParameters.POST;
import static com.allianz.constants.PostPersonsParameters.SMS;
import static com.allianz.constants.PostPersonsParameters.VULNERABILITY_TYPE;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_CANNOT_BE_LATER_THAN_CURRENT_DATE;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_COUNTRY_CODE_ISO;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_EMAIL;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_MATCH_PATTERN;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_WRONG_FORMAT_DATE;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE029;
import static com.allianz.constants.requestenums.ErrorCode.CE031;
import static com.allianz.constants.requestenums.ErrorCode.CE033;
import static com.allianz.data.PostPersonData.ALREADY_CONNECTED_BENEFICIARY;
import static com.allianz.data.PostPersonData.INT_CONTRACT;
import static com.allianz.data.PostPersonData.INT_CONTRACT_MISMATCH_PATTERN;
import static com.allianz.data.PostPersonData.SUPPORTED_ADDRESS_TYPE;
import static com.allianz.data.PostPersonData.getBooleanField;
import static com.allianz.data.PostPersonData.getRandomAddressAllFields;
import static com.allianz.data.PostPersonData.getRandomPost;
import static com.allianz.data.PostPersonData.getRequestModelAllFields;
import static com.allianz.data.PostPersonData.getRequestModelAllFieldsBeneficiarySynchronization;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.constants.ContractType;
import com.allianz.constants.VulnerabilityType;
import com.allianz.constants.requestenums.Genders;
import com.allianz.constants.requestenums.PhoneTypes;
import com.allianz.data.PostPersonData;
import com.allianz.model.*;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.StringUtils;
import java.time.LocalDate;
import java.util.Arrays;
import org.testng.annotations.Test;

public class PostPersonsNegativeTest {

  private final PostPersonsRequest api = new PartyMgmtApiProvider().getCreatePersonsRequest();

  @Test(description = "Check error when INT contract number mismatches pattern")
  public void misMatchPatternContractNumberTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelOnlyRequiredFields();

    api.builder()
        .contractNumber(INT_CONTRACT_MISMATCH_PATTERN)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004)
                .invalidParameter(CONTRACT_NUMBER)
                .validationRule(VALIDATION_RULE_MATCH_PATTERN));
  }

  @Test(description = "Check error when EXT contract number has exceeded length")
  public void contractNumberHasExceededLengthTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelOnlyRequiredFields();

    api.builder()
        .contractNumber(generateRandomString(21))
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004)
                .invalidParameter(CONTRACT_NUMBER)
                .validationRule(String.format(VR_MAX_LENGTH, 20)));
  }

  @Test(description = "Check error when contract number type has unsupported value")
  public void unsupportedValueContractNumberTypeTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelOnlyRequiredFields();

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType("QQ")
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE014)
                .invalidParameter(CONTRACT_NUMBER_TYPE)
                .supportedValues(ContractType.values()));
  }

  @Test(description = "Check error when phoneNumberType has unsupported value")
  public void unsupportedPhoneNumberTypeTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    String requestBody = JsonUtils.serialize(requestModel);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, String.format(PHONE_NUMBER_TYPE, 0), "QQ");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE014)
                .invalidParameter(String.format(PHONE_NUMBER_TYPE, 0))
                .supportedValues(PhoneTypes.values()));
  }

  @Test(description = "Check error when missing contract number")
  public void missingContractNumberTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelOnlyRequiredFields();

    api.builder()
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE003).requiredParameter("contractNumber"));
  }

  @Test(description = "Check error when contract number has empty value")
  public void contractNumberHasEmptyValueTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelOnlyRequiredFields();

    api.builder()
        .contractNumber("")
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE003).requiredParameter("contractNumber"));
  }

  @Test(
      description = "Check error when missing required parameter",
      dataProvider = "getRequiredFields",
      dataProviderClass = PostPersonData.class)
  public void missingRequiredParameterTest(String requiredField) {
    PersonRequestModel requestModel =
        PostPersonData.getRequestModelAllFieldsBeneficiarySynchronization();
    String requestBody = JsonUtils.serialize(requestModel);
    String modifiedBody = JsonUtils.removeFieldByJsonPath(requestBody, requiredField);

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE003).requiredParameter(requiredField));
  }

  @Test(
      description = "Check error when required parameter has empty value",
      dataProvider = "getOnlyStringRequiredFields",
      dataProviderClass = PostPersonData.class)
  public void requiredParameterHasEmptyValueTest(String requiredField) {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    String requestBody = JsonUtils.serialize(requestModel);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, requiredField, "");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE003).requiredParameter(requiredField));
  }

  @Test(description = "Check error when Addresses array is empty")
  public void emptyAddressesArrayTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelOnlyRequiredFields();
    requestModel.setAddresses(new AddressModel[] {});

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004).invalidParameter("addresses[]").validationRule(MIN_ONE_ARRAY_ITEM_VR));
  }

  @Test(
      description = "Check error when parameter has exceeded length",
      dataProvider = "getFieldsWithExceededLength",
      dataProviderClass = PostPersonData.class)
  public void fieldHasExceededLengthTest(String field, String value) {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    String requestBody = JsonUtils.serialize(requestModel);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, field, value);

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004)
                .invalidParameter(field)
                .validationRule(String.format(VR_MAX_LENGTH, value.length() - 1)));
  }

  @Test(
      description = "Check error when parameter under min. length",
      dataProvider = "getFieldsWithUnderMinLength",
      dataProviderClass = PostPersonData.class)
  public void fieldUnderMinLengthTest(String field) {
    PersonRequestModel requestModel =
        PostPersonData.getRequestModelAllFieldsBeneficiarySynchronization();
    String requestBody = JsonUtils.serialize(requestModel);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, field, "");
    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(modifiedBody)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004).invalidParameter(field).validationRule(String.format(VR_MIN_LENGTH, 1)));
  }

  @Test(
      description = "Check error response when parameter has mismatch the datalist value",
      dataProvider = "getMismatchDataListValues",
      dataProviderClass = PostPersonData.class)
  public void invalidDataListValueTest(String field) {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    String requestBody = JsonUtils.serialize(requestModel);
    requestBody = JsonUtils.changeFieldValueJsonPath(requestBody, field, "QQ");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(requestBody)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE029).invalidParameter(field));
  }

  @Test(description = "Check error when misformatted birthDate")
  public void invalidDateFormatTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    requestModel.setBirthDate("1985/01/31");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(BIRTH_DATE)
                .validationRule(VALIDATION_RULE_WRONG_FORMAT_DATE));
  }

  @Test(
      description = "Check error when business rule violation (birthDate later then current date)")
  public void birthdateBusinessRuleViolationTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    requestModel.setBirthDate(LocalDate.now().plusDays(1).toString());

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE005)
                .invalidParameter(BIRTH_DATE)
                .validationRule(VALIDATION_RULE_CANNOT_BE_LATER_THAN_CURRENT_DATE));
  }

  @Test(description = "Check error when unsupported value (genderIdentity)")
  public void unsupportedValueGenderIdentityTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    requestModel.setGenderIdentity("woman");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(GENDER)
                .supportedValues(
                    Arrays.stream(Genders.values()).map(Genders::getBfiName).toArray()));
  }

  @Test(description = "Check error when unsupported value (address type)")
  public void unsupportedValueAddressTypeTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    requestModel.getAddresses()[0].setAddressType("QQ");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(String.format(ADDRESS_TYPE, 0))
                .supportedValues(SUPPORTED_ADDRESS_TYPE.toArray()));
  }

  @Test(description = "Check error when unsupported value (dataConsentAgreements type)")
  public void unsupportedValueDataConsentAgreementsTypeTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    requestModel.getDataConsentAgreements()[0].setType("QQ");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE029).invalidParameter(String.format(DATA_CONSENT_AGREEMENTS_TYPE, 0)));
  }

  @Test(description = "Check error when unsupported value (vulnerability type)")
  public void unsupportedValueVulnerabilityTypeTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    requestModel.getVulnerability().setType("QQQ");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(VULNERABILITY_TYPE)
                .supportedValues(VulnerabilityType.values()));
  }

  @Test(description = "Check error when country code mismatches datalist")
  public void countryCodeMisMatchDataListTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    requestModel.getAddresses()[0].setCountryCode("QQ");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE029)
                .invalidParameter(String.format(ADDRESS_COUNTRY_CODE, 0))
                .validationRule(VALIDATION_RULE_COUNTRY_CODE_ISO));
  }

  @Test(description = "Check error when contract NOT found")
  public void contractNotFoundTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    String nonExistentContract = "DS" + StringUtils.generateRandomStringOnlyDigits(9);

    api.builder()
        .contractNumber(nonExistentContract)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE033).invalidParameter(CONTRACT_NUMBER));
  }

  @Test(
      description = "Check error when extPersonId has invalid value",
      dataProvider = "getInvalidExtPersonId",
      dataProviderClass = PostPersonData.class)
  public void invalidExtPersonId(String extPersonId) {
    PersonRequestModel requestModel =
        PostPersonData.getRequestModelAllFields().withExtPersonId(extPersonId);

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE033).invalidParameter(EXT_PERSON_ID));
  }

  @Test(
      description = "Check error when phoneNumber not match pattern",
      dataProvider = "getPhoneNumberFields",
      dataProviderClass = PostPersonData.class)
  public void phoneNumberMismatchPattern(String field) {
    PersonRequestModel requestModel = getRequestModelAllFields();
    String requestBody = JsonUtils.serialize(requestModel);
    requestBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, field, StringUtils.generateRandomStringOnlyDigits(10));

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(requestBody)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004).invalidParameter(field).validationRule(VALIDATION_RULE_MATCH_PATTERN));
  }

  @Test(description = "Check error when email not match format")
  public void emailMismatchFormat() {
    PersonRequestModel requestModel = getRequestModelAllFields();
    String requestBody = JsonUtils.serialize(requestModel);
    requestBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, String.format(EMAIL, 0), StringUtils.generateRandomString(100));

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(requestBody)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(String.format(EMAIL, 0))
                .validationRule(VALIDATION_RULE_EMAIL));
  }

  @Test(description = "Check error when provided 2 equal emails (not unique)")
  public void emailsNotUnique() {
    PersonRequestModel requestModel = getRequestModelAllFields();
    requestModel.setEmails(new Email[] {requestModel.getEmails()[0], requestModel.getEmails()[0]});

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE005).invalidParameter(EMAILS).validationRule(VR_MUST_HAVE_UNIQUE_VALUE));
  }

  @Test(description = "Check error when provided 2 equal phone numbers (not unique)")
  public void phoneNumbersNotUnique() {
    PersonRequestModel requestModel = getRequestModelAllFields();
    requestModel.setPhoneNumbers(
        new PhoneNumber[] {requestModel.getPhoneNumbers()[0], requestModel.getPhoneNumbers()[0]});

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE005).invalidParameter(PHONE_NUMBERS).validationRule(VR_MUST_HAVE_UNIQUE_VALUE));
  }

  @Test(description = "Check error when provided 2 equal sms (not unique)")
  public void smsNotUnique() {
    PersonRequestModel requestModel = getRequestModelAllFields();
    requestModel.setSms(new Sms[] {requestModel.getSms()[0], requestModel.getSms()[0]});

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE005).invalidParameter(SMS).validationRule(VR_MUST_HAVE_UNIQUE_VALUE));
  }

  @Test(description = "Check error when provided 2 equal data consent agreements (not unique)")
  public void dataConsentAgreementsNotUnique() {
    PersonRequestModel requestModel = getRequestModelAllFields();
    requestModel.setDataConsentAgreements(
        new DataConsentAgreements[] {
          requestModel.getDataConsentAgreements()[0], requestModel.getDataConsentAgreements()[0]
        });

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE005)
                .invalidParameter(DATA_CONSENT_AGREEMENTS_TYPE_UNIQUE)
                .validationRule(VR_MUST_HAVE_UNIQUE_VALUE));
  }

  @Test(
      description = "Check error when null items are provided in the arrays",
      dataProvider = "getPersonArrayNullItemsFields",
      dataProviderClass = PostPersonData.class)
  public void nullItemsProvidedInArrays(String field, String invalidParameter) {
    PersonRequestModel requestModel = getRequestModelAllFields();
    String requestBody = JsonUtils.serialize(requestModel);
    requestBody = JsonUtils.changeFieldValueJsonPath(requestBody, field, null);

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(requestBody)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(invalidParameter)
                .validationRule(VR_MUST_NOT_CONTAIN_NULL_ITEMS));
  }

  @Test(
      description =
          "Check error response when isPersonContractHolder = true and beneficiaryNumber is missing")
  public void beneficiaryNumberMissingTest() {
    PersonRequestModel requestModel = getRequestModelAllFieldsBeneficiarySynchronization();
    requestModel.getBeneficiarySynchronization().setPersonIsContractHolder(true);
    String requestBody = JsonUtils.serialize(requestModel);
    requestBody =
        JsonUtils.removeFieldByJsonPath(
            requestBody, BENEFICIARY_SYNCHRONIZATION_BENEFICIARY_NUMBER);

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(requestBody)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE003).requiredParameter(BENEFICIARY_SYNCHRONIZATION_BENEFICIARY_NUMBER));
  }

  @Test(description = "Check error response when contract is found but beneficiary is not matched")
  public void beneficiaryNotMatchedTest() {
    PersonRequestModel requestModel = getRequestModelAllFieldsBeneficiarySynchronization();
    requestModel.getBeneficiarySynchronization().setPersonIsContractHolder(true);

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE005).validationRule(BENEFICIARY_IS_NOT_MATCHED));
  }

  @Test(description = "Check error response when beneficiary is already connected to the person")
  public void beneficiaryAlreadyConnectedTest() {
    PersonRequestModel requestModel = getRequestModelAllFieldsBeneficiarySynchronization();
    requestModel.getBeneficiarySynchronization().setPersonIsContractHolder(true);
    requestModel
        .getBeneficiarySynchronization()
        .setBeneficiaryNumber(ALREADY_CONNECTED_BENEFICIARY);

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE005).validationRule(BENEFICIARY_IS_ALREADY_CONNECTED_TO_PERSON));
  }

  @Test(description = "Check error response when bpContractNumber not found in BIOS")
  public void bpContractNumberNotFoundTest() {
    PersonRequestModel requestModel = getRequestModelAllFieldsBeneficiarySynchronization();
    requestModel.getBeneficiarySynchronization().setPersonIsContractHolder(true);
    requestModel.getBeneficiarySynchronization().setBpContractNumber("000000000000");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE033).invalidParameter(BENEFICIARY_SYNCHRONIZATION_BP_CONTRACT_NUMBER));
  }

  @Test(description = "Check error when post has more than one objects inside")
  public void postHasMoreThanOneObjectTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    requestModel.setPost(new Post[] {getRandomPost(), getRandomPost()});

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE005).invalidParameter(POST).validationRule(VR_CANNOT_CONTAIN_MORE_ONE_OBJECTS));
  }

  @Test(description = "Check error response when more than one addresses provided and post is true")
  public void postWithMultipleAddressesTest() {
    PersonRequestModel requestModel =
        PostPersonData.getRequestModelAllFields()
            .withAddresses(
                new AddressModel[] {
                  getRandomAddressAllFields().withAddressType(PostPersonData.ADDRESS_TYPE_PR),
                  getRandomAddressAllFields().withAddressType(PostPersonData.ADDRESS_TYPE_SR)
                });
    requestModel.setPost(new Post[] {new Post(true)});

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .containsError(
            error(CE005)
                .invalidParameter(POST)
                .validationRule(VR_POST_NOT_ALLOWED_WITH_MULTIPLE_ADDRESSES));
  }

  @Test(description = "Check error when allowedForAdvertisement has non-boolean value")
  public void allowedForAdvertisementHasNonBooleanValueTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    String body = JsonUtils.serialize(requestModel);
    String field = getBooleanField();
    body = JsonUtils.changeFieldValueJsonPath(body, field, "QQ");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(body)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE031));
  }
}
