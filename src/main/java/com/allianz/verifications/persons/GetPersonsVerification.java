package com.allianz.verifications.persons;

import static com.allianz.data.PostPersonData.ADDRESS_TYPE_PR;
import static com.allianz.data.PostPersonData.ADDRESS_TYPE_SR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.fail;

import com.allianz.constants.PaymentCreationType;
import com.allianz.data.PostPersonData;
import com.allianz.model.AddressModel;
import com.allianz.model.PersonRequestModel;
import com.allianz.model.VulnerabilityModel;
import com.allianz.model.paymenttype.IbanModel;
import com.allianz.model.paymenttype.LocalBankAccountModel;
import com.allianz.model.paymenttype.PaymentTypeModel;
import com.allianz.model.responses.persons.Email;
import com.allianz.model.responses.persons.GetPersonResponseModel;
import com.allianz.model.responses.persons.PhoneNumber;
import com.allianz.model.responses.persons.Sms;
import com.allianz.ta.abs.requests.AbsApiProvider;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.PartyBasicVerification;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import io.restassured.response.Response;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;

@Slf4j
public class GetPersonsVerification extends PartyBasicVerification<GetPersonsVerification> {

  private static final String SCHEME_200 = "schemes/persons/get/200_response_scheme.json";
  private final SoftAssertions sa = new SoftAssertions();
  private GetPersonResponseModel responseModel;

  public GetPersonsVerification(Response response) {

    super(response, SCHEME_200);
    if (response.statusCode() == 200) {
      responseModel = response.as(GetPersonResponseModel.class);
    } else {
      deserializeToErrorResponseModel();
    }
  }

  public GetPersonResponseModel getResponseModel() {
    return responseModel;
  }

  public GetPersonsVerification checkOptionalFieldsAreEmptyOrNullable() {
    sa.assertThat(responseModel.getCustomerNumber()).isNull();
    sa.assertThat(responseModel.getMaidenName()).isNull();
    sa.assertThat(responseModel.getLanguage()).isEqualTo(PostPersonData.DEFAULT_LANGUAGE);
    sa.assertThat(responseModel.getDegree()).isNull();
    sa.assertThat(responseModel.getBirthDate()).isNull();
    sa.assertThat(responseModel.getVatId()).isNull();
    sa.assertThat(responseModel.getPersonalTitle()).isNull();
    sa.assertThat(responseModel.getPaymentData()).isEmpty();
    sa.assertThat(responseModel.getEmails()).isEmpty();
    sa.assertThat(responseModel.getPhoneNumbers()).isEmpty();
    sa.assertThat(responseModel.getSms()).isEmpty();
    sa.assertThat(responseModel.getPost()).isEmpty();
    sa.assertThat(responseModel.getVulnerability())
        .satisfies(
            v -> {
              if (v != null) {
                sa.assertThat(v.getType()).isNull();
                sa.assertThat(v.getComment()).isNull();
              }
            });

    sa.assertAll();
    return this;
  }

  public GetPersonsVerification checkAllFieldsEqualToRequest(PersonRequestModel request) {
    sa.assertThat(responseModel.getFirstName())
        .as("First name must equal request")
        .isEqualToIgnoringCase(request.getFirstName());
    sa.assertThat(responseModel.getLastName())
        .as("Last name must equal request")
        .isEqualToIgnoringCase(request.getLastName());
    sa.assertThat(responseModel.getMaidenName())
        .as("Maiden name must equal request")
        .isEqualToIgnoringCase(request.getMaidenName());
    sa.assertThat(responseModel.getLanguage())
        .as("Language must equal request")
        .isEqualToIgnoringCase(request.getLanguage());
    sa.assertThat(responseModel.getDegree())
        .as("Degree must equal request")
        .isEqualToIgnoringCase(request.getDegree());
    sa.assertThat(responseModel.getBirthDate())
        .as("Birth date must equal request")
        .isEqualTo(request.getBirthDate());
    sa.assertThat(responseModel.getGenderIdentity())
        .as("Gender identity must equal request")
        .isEqualToIgnoringCase(request.getGenderIdentity());
    sa.assertThat(responseModel.getPersonalTitle())
        .as("Personal title must equal request")
        .isEqualToIgnoringCase(request.getPersonalTitle());

    checkReceivedAddressesDetailsMatchTo(request);
    checkReceivedPhoneNumberMatchTo(request.getPhoneNumbers()[0].getPhoneNumber());
    checkReceivedSMSDetailsMatchTo(request.getSms()[0].getPhoneNumber());
    checkReceivedEmailDetailsMatchTo(request.getEmails()[0].getEmail());
    if (request.getPost().length > 0) {
      sa.assertThat(responseModel.getPost()).isNotEmpty();
    }
    sa.assertThat(responseModel.getExtPersonId())
        .as("External person ID must equal request")
        .isEqualToIgnoringCase(request.getExtPersonId());
    sa.assertThat(responseModel.getVulnerability())
        .as("Vulnerability must equal request")
        .isEqualTo(request.getVulnerability());

    sa.assertAll();
    return this;
  }

  public GetPersonsVerification checkOnlyRequiredFieldsMatchTo(PersonRequestModel request) {
    sa.assertThat(responseModel.getFirstName())
        .as("First name must match")
        .isEqualTo(request.getFirstName());

    sa.assertThat(responseModel.getLastName())
        .as("Last name must match")
        .isEqualTo(request.getLastName());

    sa.assertThat(responseModel.getGenderIdentity())
        .as("Gender identity must match")
        .isEqualTo(request.getGenderIdentity());

    checkReceivedAddressesDetailsMatchTo(request);
    return this;
  }

  private GetPersonsVerification checkReceivedSMSDetailsMatchTo(String expectedPhoneNumber) {
    Arrays.stream(responseModel.getSms())
        .filter(sms -> sms.getPhoneNumber().equalsIgnoreCase(expectedPhoneNumber))
        .findFirst()
        .ifPresentOrElse(
            sms -> assertThat(sms.getPhoneNumber()).isEqualTo(expectedPhoneNumber),
            () ->
                fail(
                    String.format(
                        "No matches for phone number [%s] found in SMS details",
                        expectedPhoneNumber)));
    return this;
  }

  /* NOTE: This behavior comes from ABS.
  When submitting only SR address,
  ABS will always return an additional default empty PR address (with the same countryCode).
  When submitting an empty address with mandatory country code, ABS will return this address with PR address type as default.
  When submitting more than one addresses with type PR, ABS will return first address with PR address type, all the rest addresses will be converted to SR type.
  This is not implemented on our side, but is part of the ABS response contract. */
  private GetPersonsVerification checkReceivedAddressesDetailsMatchTo(PersonRequestModel request) {
    List<AddressModel> addressesRequest = Arrays.asList(request.getAddresses());
    List<AddressModel> addressesResponse = Arrays.asList(responseModel.getAddresses());

    RecursiveComparisonConfiguration cfg =
        RecursiveComparisonConfiguration.builder()
            .withComparatorForType(
                Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER), String.class)
            .build();

    if (addressesRequest.size() == 1 && addressesRequest.get(0).getAddressType() == null) {
      sa.assertThat(addressesResponse).as("Expected exactly 1 address in response").hasSize(1);

      AddressModel actual = addressesResponse.get(0);

      sa.assertThat(actual.getCountryCode())
          .as("CountryCode mismatch")
          .usingComparator(String.CASE_INSENSITIVE_ORDER)
          .isEqualTo(addressesRequest.get(0).getCountryCode());

      sa.assertThat(actual.getAddressType())
          .as("Expected default PR type")
          .isEqualTo(PostPersonData.DEFAULT_ADDRESS_TYPE);

      assertEmptyAddressFields(actual);

    } else if (addressesRequest.size() == 1
        && ADDRESS_TYPE_PR.equalsIgnoreCase(addressesRequest.get(0).getAddressType())) {
      sa.assertThat(addressesResponse).usingRecursiveComparison(cfg).isEqualTo(addressesResponse);

    } else if (addressesRequest.size() == 1
        && ADDRESS_TYPE_SR.equalsIgnoreCase(addressesRequest.get(0).getAddressType())) {
      sa.assertThat(addressesResponse.get(0).getAddressType())
          .isEqualTo(PostPersonData.DEFAULT_ADDRESS_TYPE);
      assertEmptyAddressFields(addressesResponse.get(0));
      sa.assertThat(addressesResponse.get(1))
          .usingRecursiveComparison(cfg)
          .isEqualTo(addressesRequest.get(0));
    } else if (addressesRequest.size() == 2
        && addressesRequest.stream().map(AddressModel::getAddressType).distinct().count() == 2) {

      AddressModel pr =
          addressesRequest.stream()
              .filter(a -> ADDRESS_TYPE_PR.equalsIgnoreCase(a.getAddressType()))
              .findFirst()
              .orElseThrow(() -> new AssertionError("PR address not found in request"));

      AddressModel sr =
          addressesRequest.stream()
              .filter(a -> ADDRESS_TYPE_SR.equalsIgnoreCase(a.getAddressType()))
              .findFirst()
              .orElseThrow(() -> new AssertionError("SR address not found in request"));

      sa.assertThat(addressesResponse.get(0)).usingRecursiveComparison(cfg).isEqualTo(pr);
      sa.assertThat(addressesResponse.get(1)).usingRecursiveComparison(cfg).isEqualTo(sr);
    }

    sa.assertAll();
    return this;
  }

  private void assertEmptyAddressFields(AddressModel a) {
    sa.assertThat(a.getCity()).isNull();
    sa.assertThat(a.getStreet()).isNull();
    sa.assertThat(a.getStreetNumber()).isNull();
    sa.assertThat(a.getPostCode()).isNull();
    sa.assertThat(a.getStairwayNumber()).isNull();
    sa.assertThat(a.getDoorNumber()).isNull();
  }

  private GetPersonsVerification checkReceivedEmailDetailsMatchTo(String expectedEmail) {
    Arrays.stream(responseModel.getEmails())
        .filter(email -> email.getEmail().equalsIgnoreCase(expectedEmail))
        .findFirst()
        .ifPresentOrElse(
            email -> assertThat(email.getEmail()).isEqualToIgnoringCase(expectedEmail),
            () ->
                fail(
                    String.format(
                        "No matches for email [%s] found in email details", expectedEmail)));
    return this;
  }

  private GetPersonsVerification checkReceivedPhoneNumberMatchTo(String expectedPhoneNumber) {
    Arrays.stream(responseModel.getPhoneNumbers())
        .filter(phone -> phone.getPhoneNumber().equalsIgnoreCase(expectedPhoneNumber))
        .findFirst()
        .ifPresentOrElse(
            phone -> assertThat(phone.getPhoneNumber()).isEqualTo(expectedPhoneNumber),
            () ->
                fail(
                    String.format(
                        "No matches for phone number [%s] found in phone number details",
                        expectedPhoneNumber)));
    return this;
  }

  public GetPersonsVerification checkReceivedPersonIdMatchTo(String personId) {
    assertThat(responseModel.getIntPersonId()).isEqualTo(personId);
    return this;
  }

  public GetPersonsVerification checkReceivedExtPersonIdMatchTo(String extPersonId) {
    assertThat(responseModel.getExtPersonId()).isEqualTo(extPersonId);
    return this;
  }

  public GetPersonsVerification checkPaymentDataIds(String personId) {
    String absResponse =
        new AbsApiProvider()
            .getAbsContractsRequest()
            .getParty(personId, Map.of("resolve", "*"))
            .getResponseBody();
    List<String> expectedPaymentIds =
        new Gson()
            .fromJson(
                (JsonArray) JsonUtils.getFieldValueJsonPath(absResponse, "paymentMethods[*].self"),
                new TypeToken<List<String>>() {}.getType());
    Arrays.stream(responseModel.getPaymentData())
        .forEach(
            paymentData -> {
              sa.assertThat(expectedPaymentIds)
                  .withFailMessage("PaymentDataId NOT found in ABS - {}", paymentData.getId())
                  .contains(paymentData.getId());
            });
    sa.assertAll();
    return this;
  }

  public GetPersonsVerification checkPaymentDataDetails(String personId) {
    String absResponse =
        new AbsApiProvider()
            .getAbsContractsRequest()
            .getParty(personId, Map.of("resolve", "*"))
            .getResponseBody();
    JsonArray absResponsePayments =
        JsonUtils.getJsonElement(absResponse, "paymentMethods").getAsJsonArray();
    for (PaymentTypeModel paymentMethod : responseModel.getPaymentData()) {
      String expectedPaymentMethod =
          getMatchingPaymentMethod(paymentMethod.getId(), absResponsePayments);
      switch (paymentMethod.getType()) {
        case IBAN:
          sa.assertThat(JsonUtils.getFieldValueJsonPath(expectedPaymentMethod, "classId"))
              .isEqualTo("com.cislapi.coreinsurance.core.payment.BankAccount");
          sa.assertThat(JsonUtils.getFieldValueJsonPath(absResponse, "IBAN")).isNotEqualTo("");
          break;
        case LOCAL_BANK_ACCOUNT:
          sa.assertThat(JsonUtils.getFieldValueJsonPath(expectedPaymentMethod, "classId"))
              .isEqualTo("com.cislapi.coreinsurance.core.payment.BankAccount");
          sa.assertThat(JsonParser.parseString(absResponse).getAsJsonObject().keySet())
              .doesNotContain("IBAN");
          sa.assertThat(JsonUtils.getFieldValueJsonPath(absResponse, "accountNumber"))
              .isNotEqualTo("");
          break;
        case PAYMENT_SLIP:
          sa.assertThat(JsonUtils.getFieldValueJsonPath(expectedPaymentMethod, "classId"))
              .isEqualTo("com.cislapi.coreinsurance.core.payment.PaymentSlip");
          break;
        case CUSTOMER_ACCOUNT:
          sa.assertThat(JsonUtils.getFieldValueJsonPath(expectedPaymentMethod, "classId"))
              .isEqualTo("com.cislapi.coreinsurance.core.payment.CustomerAccount");
          break;
        case CREDIT_CARD:
          sa.assertThat(JsonUtils.getFieldValueJsonPath(expectedPaymentMethod, "classId"))
              .isEqualTo("com.cislapi.coreinsurance.core.payment.CreditCard");
          break;
      }
    }
    sa.assertAll();
    return this;
  }

  public GetPersonsVerification checkPaymentDataIsEmpty(String personId) {
    String absResponse =
        new AbsApiProvider()
            .getAbsContractsRequest()
            .getParty(personId, Map.of("resolve", "*"))
            .getResponseBody();
    sa.assertThat(responseModel.getPaymentData()).isEmpty();
    sa.assertThat(JsonParser.parseString(absResponse).getAsJsonObject().keySet())
        .doesNotContain("paymentMethods");
    return this;
  }

  public PaymentTypeModel[] getPaymentData() {
    return responseModel.getPaymentData();
  }

  public GetPersonsVerification checkDisbursementIsEqualTo(
      PaymentCreationType paymentMethod, int paymentMethodIndex, boolean value) {
    switch (paymentMethod) {
      case IBAN:
        return checkDisbursementForIbanIsEqualTo(paymentMethodIndex, value);
      case LOCAL_BANK_ACCOUNT:
        return checkDisbursementForLocalBankAccountIsEqualTo(paymentMethodIndex, value);
      default:
        throw new IllegalArgumentException(
            "checks disbursement for specified paymentMethod NOT supported");
    }
  }

  public GetPersonsVerification checkVulnerabilityEqualTo(VulnerabilityModel expected) {
    assertThat(responseModel.getVulnerability()).isEqualTo(expected);
    return this;
  }

  private GetPersonsVerification checkDisbursementForIbanIsEqualTo(
      int paymentMethodIndex, boolean value) {
    IbanModel paymentMethod;
    try {
      paymentMethod = ((IbanModel) responseModel.getPaymentData()[paymentMethodIndex]);
      assertThat(paymentMethod.isDisbursement()).isEqualTo(value);
    } catch (ClassCastException e) {
      Assertions.fail("Expected payment method: IBAN, but actual is NOT");
    }
    return this;
  }

  private GetPersonsVerification checkDisbursementForLocalBankAccountIsEqualTo(
      int paymentMethodIndex, boolean value) {
    LocalBankAccountModel paymentMethod;
    try {
      paymentMethod = ((LocalBankAccountModel) responseModel.getPaymentData()[paymentMethodIndex]);
      assertThat(paymentMethod.isDisbursement()).isEqualTo(value);
    } catch (ClassCastException e) {
      Assertions.fail("Expected payment method: LocalBankAccountModel, but actual is NOT");
    }
    return this;
  }

  private String getMatchingPaymentMethod(String paymentId, JsonArray payments) {
    for (int i = 0; i < payments.size(); i++) {
      if (paymentId.equals(JsonUtils.getFieldValueJsonPath(payments.get(i).toString(), "self"))) {
        return payments.get(i).toString();
      }
    }
    throw new IllegalArgumentException("Provided payments array has NO specified paymentId");
  }

  public GetPersonsVerification checkEmailAllowedForAdvertisement(
      String expectedEmail, boolean expectedValue) {
    Email[] emails = responseModel.getEmails();

    for (Email object : emails) {
      if (object.getEmail().equalsIgnoreCase(expectedEmail)) {
        assertThat(object.isAllowedForAdvertisement()).isEqualTo(expectedValue);
        return this;
      }
    }
    fail("No matches for the specified email found in the person details");
    return this;
  }

  public GetPersonsVerification checkPhoneNumberAllowedForAdvertisement(
      String expectedPhoneNumber, boolean expectedValue) {
    PhoneNumber[] phoneNumbers = responseModel.getPhoneNumbers();

    for (PhoneNumber object : phoneNumbers) {
      if (object.getPhoneNumber().equalsIgnoreCase(expectedPhoneNumber)) {
        assertThat(object.isAllowedForAdvertisement()).isEqualTo(expectedValue);
        return this;
      }
    }
    fail("No matches for the specified phoneNumber found in the person details");
    return this;
  }

  public GetPersonsVerification checkSmsAllowedForAdvertisement(
      String expectedPhoneNumber, boolean expectedValue) {
    Sms[] sms = responseModel.getSms();

    for (Sms object : sms) {
      if (object.getPhoneNumber().equalsIgnoreCase(expectedPhoneNumber)) {
        assertThat(object.isAllowedForAdvertisement()).isEqualTo(expectedValue);
        return this;
      }
    }
    fail("No matches for the specified sms found in the person details");
    return this;
  }

  public GetPersonsVerification checkPostAllowedForAdvertisement(boolean expectedValue) {
    assertThat(responseModel.getPost()[0].isAllowedForAdvertisement())
        .withFailMessage("post[0].allowedForAdvertisement is not equal to expected")
        .isEqualTo(expectedValue);
    return this;
  }
}
