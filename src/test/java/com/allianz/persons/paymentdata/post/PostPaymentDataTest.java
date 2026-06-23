package com.allianz.persons.paymentdata.post;

import static com.allianz.constants.PaymentCreationType.IBAN;
import static com.allianz.constants.PaymentCreationType.LOCAL_BANK_ACCOUNT;
import static com.allianz.constants.PostPaymentDataRequestFields.IbanFields;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.COUNTRY_CODE;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.LOCAL_ACCOUNT_NUMBER;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.LOCAL_BANK_CODE;
import static com.allianz.data.PostPaymentData.LIST_OF_COUNTRIES;

import com.allianz.constants.ContractType;
import com.allianz.constants.PersonIdType;
import com.allianz.data.PostPaymentData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.PostPersonsPaymentDataRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.ListUtils;
import com.allianz.utils.StringUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import java.util.Map;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PostPaymentDataTest {

  PostPersonsPaymentDataRequest api = new PartyMgmtApiProvider().getPersonsPaymentDataRequest();
  PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
  private PostPersonsVerification personResponse;

  @BeforeMethod
  public void createPersonForTest() {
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
  }

  @Test(description = "POST IBAN payment data, request has all fields")
  public void addIbanPaymentDataAllFieldsTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);

    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(PersonIdType.INT.name())
        .body(requestBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDetails(
            IBAN, personResponse.getIntPersonId(), PersonIdType.INT.name(), requestBody);
  }

  @Test(description = "Create payment data by EXT person Id")
  public void addPaymentDataByExtPersonIdTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);

    api.builder()
        .personId(personResponse.getExtPersonId())
        .personIdType(PersonIdType.EXT.toString())
        .body(requestBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDetails(
            IBAN, personResponse.getExtPersonId(), PersonIdType.EXT.name(), requestBody);
  }

  @Test(description = "Create payment data when personIdType not provided (default value)")
  public void addPaymentDataByDefaultPersonIdTypeTest() {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);

    api.builder()
        .personId(personResponse.getExtPersonId())
        .body(requestBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDetails(
            IBAN, personResponse.getExtPersonId(), PersonIdType.EXT.name(), requestBody);
  }

  @Test(
      description = "POST IBAN payment data, request has only required fields, with different iban",
      dataProvider = "getDifferentCountriesIban",
      dataProviderClass = PostPaymentData.class)
  public void addIbanPaymentDataOnlyRequiredFieldsTest(String iban) {
    String requestBody = PostPaymentData.getPaymentDataRequestBodyOnlyRequiredFields(IBAN);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, IbanFields.IBAN, iban);

    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(PersonIdType.INT.name())
        .body(modifiedBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDetails(
            IBAN, personResponse.getIntPersonId(), PersonIdType.INT.name(), modifiedBody);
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
        .personId(personResponse.getIntPersonId())
        .personIdType(PersonIdType.INT.name())
        .body(modifiedBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDetails(
            LOCAL_BANK_ACCOUNT,
            personResponse.getIntPersonId(),
            PersonIdType.INT.name(),
            modifiedBody);
  }

  @Test(description = "POST IBAN when specified person has some payment data")
  public void addIbanWhenPersonHasPaymentDataTest() {
    String ibanRequestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);
    String localBankAccountRequestBody =
        PostPaymentData.getPaymentDataRequestBodyAllFields(LOCAL_BANK_ACCOUNT);
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(PersonIdType.INT.name())
        .body(ibanRequestBody)
        .performRequest()
        .is201WithSuccessScheme();
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(PersonIdType.INT.name())
        .body(localBankAccountRequestBody)
        .performRequest()
        .is201WithSuccessScheme();

    String newIban = "AT212250042693558238";
    String newIbanRequestBody =
        JsonUtils.changeFieldValueJsonPath(ibanRequestBody, IbanFields.IBAN, newIban);
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(PersonIdType.INT.name())
        .body(newIbanRequestBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDetails(
            IBAN, personResponse.getIntPersonId(), PersonIdType.INT.name(), newIbanRequestBody);
  }

  @Test(description = "POST Local Bank Account when specified person has some payment data")
  public void addLocalBankAccountWhenPersonHasPaymentDataTest() {
    String ibanRequestBody = PostPaymentData.getPaymentDataRequestBodyAllFields(IBAN);
    String localBankAccountRequestBody =
        PostPaymentData.getPaymentDataRequestBodyAllFields(LOCAL_BANK_ACCOUNT);
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(PersonIdType.INT.name())
        .body(localBankAccountRequestBody)
        .performRequest()
        .is201WithSuccessScheme();
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(PersonIdType.INT.name())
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
        .personId(personResponse.getIntPersonId())
        .personIdType(PersonIdType.INT.name())
        .body(newLocalBankAccountRequestBody)
        .performRequest()
        .is201WithSuccessScheme()
        .checkPaymentDetails(
            LOCAL_BANK_ACCOUNT,
            personResponse.getIntPersonId(),
            PersonIdType.INT.name(),
            newLocalBankAccountRequestBody);
  }
}
