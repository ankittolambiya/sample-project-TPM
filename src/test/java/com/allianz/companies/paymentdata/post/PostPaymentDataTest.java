package com.allianz.companies.paymentdata.post;

import static com.allianz.constants.PaymentCreationType.IBAN;
import static com.allianz.constants.PaymentCreationType.LOCAL_BANK_ACCOUNT;
import static com.allianz.constants.PostPaymentDataRequestFields.IbanFields;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.COUNTRY_CODE;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.LOCAL_ACCOUNT_NUMBER;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.LOCAL_BANK_CODE;
import static com.allianz.data.PostPaymentData.LIST_OF_COUNTRIES;

import com.allianz.constants.ContractType;
import com.allianz.data.PostCompanyData;
import com.allianz.data.PostPaymentData;
import com.allianz.data.PostPersonData;
import com.allianz.model.CompanyRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.companies.PostCompaniesPaymentDataRequest;
import com.allianz.requests.companies.PostCompaniesRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.ListUtils;
import com.allianz.utils.StringUtils;
import java.util.Map;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PostPaymentDataTest {

  PostCompaniesPaymentDataRequest api = new PartyMgmtApiProvider().getCompaniesPaymentDataRequest();
  PostCompaniesRequest apiCompanies = new PartyMgmtApiProvider().getCreateCompaniesRequest();
  String companyId;

  @BeforeMethod
  public void createCompanyForTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelOnlyRequiredFields();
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

  @Test(description = "POST IBAN payment data, request has all fields")
  public void addIbanPaymentDataAllFieldsTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);

    api.builder()
        .companyId(companyId)
        .body(requestBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDataExistInAbs();
  }

  @Test(
      description = "POST IBAN payment data, request has only required fields, with different iban",
      dataProvider = "getDifferentCountriesIban",
      dataProviderClass = PostPaymentData.class)
  public void addIbanPaymentDataOnlyRequiredFieldsTest(String iban) {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyOnlyRequiredFields(IBAN);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, IbanFields.IBAN, iban);

    api.builder()
        .companyId(companyId)
        .body(modifiedBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDataExistInAbs();
  }

  @Test(
      description =
          "POST Local Bank Account payment data with maximum length of parameters (all fields)")
  public void addLocalBankAccountPaymentDataMaxLengthParametersTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(LOCAL_BANK_ACCOUNT);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody,
            Map.of(
                LOCAL_ACCOUNT_NUMBER,
                StringUtils.generateRandomString(38),
                LOCAL_BANK_CODE,
                StringUtils.generateRandomString(11),
                COUNTRY_CODE,
                ListUtils.getRandomObject(LIST_OF_COUNTRIES)));
    api.builder()
        .companyId(companyId)
        .body(modifiedBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDataExistInAbs();
  }

  @Test(description = "POST IBAN when specified company has some payment data")
  public void addIbanWhenCompanyHasPaymentDataTest() {
    String ibanRequestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);
    String localBankAccountRequestBody =
        PostPaymentData.getPaymentDataRequestBodyAllFields(LOCAL_BANK_ACCOUNT);
    api.builder()
        .companyId(companyId)
        .body(ibanRequestBody)
        .performRequest()
        .is201WithSuccessScheme();
    api.builder()
        .companyId(companyId)
        .body(localBankAccountRequestBody)
        .performRequest()
        .is201WithSuccessScheme();

    String newIban = "AT212250042693558238";
    String newIbanRequestBody =
        JsonUtils.changeFieldValueJsonPath(ibanRequestBody, IbanFields.IBAN, newIban);
    api.builder()
        .companyId(companyId)
        .body(newIbanRequestBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDataExistInAbs();
  }

  @Test(description = "POST Local Bank Account when specified company has some payment data")
  public void addLocalBankAccountWhenCompanyHasPaymentDataTest() {
    String ibanRequestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);
    String localBankAccountRequestBody =
        PostPaymentData.getPaymentDataRequestBodyAllFields(LOCAL_BANK_ACCOUNT);
    api.builder()
        .companyId(companyId)
        .body(localBankAccountRequestBody)
        .performRequest()
        .is201WithSuccessScheme();
    api.builder()
        .companyId(companyId)
        .body(ibanRequestBody)
        .performRequest()
        .is201WithSuccessScheme();

    String changedAccountNumber =
        StringUtils.addRandomSymbols(
            JsonUtils.getFieldValue(localBankAccountRequestBody, LOCAL_ACCOUNT_NUMBER), 12);
    String newLocalBankAccountRequestBody =
        JsonUtils.changeFieldValueJsonPath(
            localBankAccountRequestBody, LOCAL_ACCOUNT_NUMBER, changedAccountNumber);
    api.builder()
        .companyId(companyId)
        .body(newLocalBankAccountRequestBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDataExistInAbs();
  }
}
