package com.allianz.companies.post;

import static com.allianz.constants.ContractType.INT;
import static com.allianz.constants.PartyValidationRule.MIN_ONE_ARRAY_ITEM_VR;
import static com.allianz.constants.PartyValidationRule.VR_MAX_LENGTH;
import static com.allianz.constants.PartyValidationRule.VR_MIN_LENGTH;
import static com.allianz.constants.PartyValidationRule.VR_MUST_HAVE_UNIQUE_VALUE;
import static com.allianz.constants.PartyValidationRule.VR_MUST_NOT_CONTAIN_NULL_ITEMS;
import static com.allianz.constants.PostCompanyParameters.ADDRESS_COUNTRY_CODE;
import static com.allianz.constants.PostCompanyParameters.ADDRESS_TYPE;
import static com.allianz.constants.PostCompanyParameters.CONTRACT_NUMBER;
import static com.allianz.constants.PostCompanyParameters.CONTRACT_NUMBER_TYPE;
import static com.allianz.constants.PostCompanyParameters.EMAIL;
import static com.allianz.constants.PostCompanyParameters.EMAILS;
import static com.allianz.constants.PostCompanyParameters.LANGUAGE;
import static com.allianz.constants.PostCompanyParameters.NAME;
import static com.allianz.constants.PostCompanyParameters.PHONE_NUMBER;
import static com.allianz.constants.PostCompanyParameters.PHONE_NUMBERS;
import static com.allianz.constants.PostCompanyParameters.PHONE_NUMBER_TYPE;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_COUNTRY_CODE_ISO;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_EMAIL;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_MATCH_PATTERN;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE029;
import static com.allianz.constants.requestenums.ErrorCode.CE033;
import static com.allianz.data.PostCompanyData.INT_CONTRACT;
import static com.allianz.data.PostCompanyData.INT_CONTRACT_MISMATCH_PATTERN;
import static com.allianz.data.PostCompanyData.SUPPORTED_ADDRESS_TYPE;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.constants.ContractType;
import com.allianz.constants.requestenums.PhoneTypes;
import com.allianz.data.PostCompanyData;
import com.allianz.model.AddressModel;
import com.allianz.model.CompanyRequestModel;
import com.allianz.model.common.Email;
import com.allianz.model.common.PhoneNumber;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.companies.PostCompaniesRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.StringUtils;
import org.testng.annotations.Test;

public class PostCompaniesNegativeTest {

  private final PostCompaniesRequest api = new PartyMgmtApiProvider().getCreateCompaniesRequest();

  @Test(description = "Check error when INT contract number mismatches pattern")
  public void misMatchPatternContractNumberTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelOnlyRequiredFields();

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
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelOnlyRequiredFields();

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
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelOnlyRequiredFields();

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
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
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
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelOnlyRequiredFields();

    api.builder()
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE003).requiredParameter("contractNumber"));
  }

  @Test(description = "Check error when contract number has empty value")
  public void contractNumberHasEmptyValueTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelOnlyRequiredFields();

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
      dataProviderClass = PostCompanyData.class)
  public void missingRequiredParameterTest(String requiredField) {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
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
      dataProvider = "getRequiredFields",
      dataProviderClass = PostCompanyData.class)
  public void requiredParameterHasEmptyValueTest(String requiredField) {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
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

  @Test(description = "Check error when name mismatch pattern")
  public void nameMismatchPatternTest() {
    CompanyRequestModel requestModel =
        PostCompanyData.getRequestModelAllFields().withName(" $_invalid_company_name");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004).invalidParameter(NAME).validationRule(VALIDATION_RULE_MATCH_PATTERN));
  }

  @Test(description = "Check error when Addresses array is empty")
  public void emptyAddressesArrayTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelOnlyRequiredFields();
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
      dataProviderClass = PostCompanyData.class)
  public void fieldHasExceededLengthTest(String field, String value) {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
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
      description = "Check error when parameter has less than min. length",
      dataProvider = "getFieldsWithLessThanMinLength",
      dataProviderClass = PostCompanyData.class)
  public void fieldHasLessThanMinLengthTest(String field, String value) {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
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
                .validationRule(String.format(VR_MIN_LENGTH, value.length() + 1)));
  }

  @Test(description = "Check error when unsupported value (addressType)")
  public void unsupportedValueAddressTypeTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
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

  @Test(description = "Check error when country code mismatches datalist")
  public void countryCodeMisMatchDataListTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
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

  @Test(description = "Check error when language mismatches datalist")
  public void languageMisMatchDataListTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    requestModel.setLanguage("Q");

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE029).invalidParameter(LANGUAGE));
  }

  @Test(description = "Check error when contract NOT found")
  public void contractNotFoundTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    String nonExistentContract = "DS" + StringUtils.generateRandomStringOnlyDigits(9);

    api.builder()
        .contractNumber(nonExistentContract)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE033).invalidParameter(CONTRACT_NUMBER));
  }

  @Test(description = "Check error when phoneNumber not match pattern")
  public void phoneNumberMismatchPatternTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    String requestBody = JsonUtils.serialize(requestModel);
    requestBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody,
            String.format(PHONE_NUMBER, 0),
            StringUtils.generateRandomStringOnlyDigits(10));

    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(requestBody)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(String.format(PHONE_NUMBER, 0))
                .validationRule(VALIDATION_RULE_MATCH_PATTERN));
  }

  @Test(description = "Check error when email not match format")
  public void emailMismatchFormatTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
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
  public void emailsNotUniqueTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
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
  public void phoneNumbersNotUniqueTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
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

  @Test(
      description = "Check error when null items are provided in the arrays",
      dataProvider = "getCompanyArrayNullItemsFields",
      dataProviderClass = PostCompanyData.class)
  public void nullItemsProvidedInArrays(String field, String invalidParameter) {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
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
}
