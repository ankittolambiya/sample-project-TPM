package com.allianz.verifications.persons;

import static com.allianz.constants.PostPaymentDataRequestFields.IbanFields.IBAN;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.LOCAL_ACCOUNT_NUMBER;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.LOCAL_BANK_CODE;

import com.allianz.constants.PaymentCreationType;
import com.allianz.constants.PaymentMethodType;
import com.allianz.model.paymenttype.IbanModel;
import com.allianz.model.paymenttype.LocalBankAccountModel;
import com.allianz.model.paymenttype.PaymentTypeModel;
import com.allianz.model.responses.persons.PostPersonsPaymentDataResponseModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.PartyBasicVerification;
import io.restassured.response.Response;
import java.util.Arrays;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;

@Slf4j
public class PostPersonsPaymentDataVerification
    extends PartyBasicVerification<PostPersonsPaymentDataVerification> {
  private static final String SCHEME_PATH_201 =
      "schemes/persons/paymentdata/post/201_response_scheme.json";
  private PostPersonsPaymentDataResponseModel responseModel;
  private GetPersonsRequest apiViewPerson = new PartyMgmtApiProvider().getPersonsRequest();

  public PostPersonsPaymentDataVerification(Response response) {
    super(response, SCHEME_PATH_201);
    responseModel =
        JsonUtils.deserialize(getResponseBody(), PostPersonsPaymentDataResponseModel.class);
    if (responseModel == null || responseModel.getPaymentDataId() == null) {
      deserializeToErrorResponseModel();
    }
  }

  public String getPaymentDataId() {
    return responseModel.getPaymentDataId();
  }

  public PostPersonsPaymentDataVerification checkPaymentDetails(
      PaymentCreationType paymentType, String personId, String personIdType, String requestBody) {
    PaymentTypeModel[] actualPaymentData =
        apiViewPerson.getPerson(personId, personIdType).is200WithSuccessScheme().getPaymentData();

    Optional<PaymentTypeModel> actualPaymentType =
        Arrays.stream(actualPaymentData)
            .filter(pd -> pd.getId().equals(responseModel.getPaymentDataId()))
            .findFirst();
    Assertions.assertThat(actualPaymentType.isPresent())
        .withFailMessage(
            "Payment data with provided Id NOT found on a person, paymentDataId: {}",
            responseModel.getPaymentDataId())
        .isEqualTo(true);

    if (paymentType.equals(PaymentCreationType.IBAN)) {
      checkIbanPaymentDetails(requestBody, actualPaymentType.get());
    } else if (paymentType.equals(PaymentCreationType.LOCAL_BANK_ACCOUNT)) {
      checkLocalBankAccountDetails(requestBody, actualPaymentType.get());
    } else {
      log.info("For submitted PaymentCreationType: {} check operation NOT specified.", paymentType);
    }
    return this;
  }

  private void checkIbanPaymentDetails(String requestBody, PaymentTypeModel actualPaymentType) {
    IbanModel actualBankAccountType;
    try {
      actualBankAccountType = ((IbanModel) actualPaymentType);
    } catch (ClassCastException e) {
      throw new IllegalArgumentException("Received payment type cannot cast to IBAN");
    }

    SoftAssertions sa = new SoftAssertions();
    sa.assertThat(responseModel.getPaymentDataId())
        .withFailMessage("PaymentDataId is NOT match to personId")
        .isEqualTo(actualBankAccountType.getId());
    sa.assertThat(actualBankAccountType.getType())
        .withFailMessage("Payment data type is NOT a 'IBAN'")
        .isEqualTo(PaymentMethodType.IBAN);
    sa.assertThat(JsonUtils.getFieldValue(requestBody, IBAN))
        .withFailMessage("Iban is NOT match to personId")
        .isEqualTo(actualBankAccountType.getIban());
    sa.assertAll();
  }

  private void checkLocalBankAccountDetails(
      String requestBody, PaymentTypeModel actualPaymentType) {
    LocalBankAccountModel actualBankAccountType;
    try {
      actualBankAccountType = ((LocalBankAccountModel) actualPaymentType);
    } catch (ClassCastException e) {
      throw new IllegalArgumentException(
          "Received payment type cannot cast to LocalBankAccountModel");
    }

    SoftAssertions sa = new SoftAssertions();
    sa.assertThat(responseModel.getPaymentDataId())
        .withFailMessage("PaymentDataId is NOT match to personId")
        .isEqualTo(actualBankAccountType.getId());
    sa.assertThat(actualBankAccountType.getType())
        .withFailMessage("Payment data type is NOT a 'LocalBankAccount'")
        .isEqualTo(PaymentMethodType.LOCAL_BANK_ACCOUNT);
    sa.assertThat(JsonUtils.getFieldValue(requestBody, LOCAL_ACCOUNT_NUMBER))
        .withFailMessage("Account Number is NOT match to personId")
        .isEqualTo(actualBankAccountType.getLocalAccountNumber());
    sa.assertThat(JsonUtils.getFieldValue(requestBody, LOCAL_BANK_CODE))
        .withFailMessage("Bank code is NOT match to personId")
        .isEqualTo(actualBankAccountType.getLocalBankCode());
    sa.assertAll();
  }
}
