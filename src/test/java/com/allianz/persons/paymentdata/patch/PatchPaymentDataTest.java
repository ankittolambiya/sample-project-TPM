package com.allianz.persons.paymentdata.patch;

import static com.allianz.constants.PersonIdType.EXT;
import static com.allianz.constants.PersonIdType.INT;
import static com.allianz.data.PatchPaymentData.getValidPatchRequestModel;

import com.allianz.constants.ContractType;
import com.allianz.constants.PaymentCreationType;
import com.allianz.data.PatchPaymentData;
import com.allianz.data.PostPaymentData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.requests.persons.PatchPaymentDataRequest;
import com.allianz.requests.persons.PostPersonsPaymentDataRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import io.qameta.allure.testng.TestInstanceParameter;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Factory;
import org.testng.annotations.Test;

public class PatchPaymentDataTest {

  private final PatchPaymentDataRequest api =
      new PartyMgmtApiProvider().getModifyPaymentDataRequest();
  private final PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
  private final PostPersonsPaymentDataRequest apiPaymentData =
      new PartyMgmtApiProvider().getPersonsPaymentDataRequest();
  private final GetPersonsRequest apiViewPerson = new PartyMgmtApiProvider().getPersonsRequest();
  private PostPersonsVerification personResponse;
  private String paymentDataId;

  @TestInstanceParameter("Iteration")
  private PaymentCreationType paymentMethod;

  @Factory(dataProvider = "getPaymentMethodInTest", dataProviderClass = PatchPaymentData.class)
  public PatchPaymentDataTest(PaymentCreationType paymentMethod) {
    this.paymentMethod = paymentMethod;
  }

  @BeforeMethod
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
    apiViewPerson
        .getPerson(personResponse.getIntPersonId(), INT.toString())
        .is200WithSuccessScheme()
        .checkDisbursementIsEqualTo(paymentMethod, 0, true);
  }

  @Test(description = "Modify payment data disbursement value from true to false")
  public void modifyPaymentDataDisbursementToFalse() {
    JsonPatchRequestModel model = getValidPatchRequestModel();
    model.value = false;
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody();
    apiViewPerson
        .getPerson(personResponse.getIntPersonId(), INT.toString())
        .is200WithSuccessScheme()
        .checkDisbursementIsEqualTo(paymentMethod, 0, false);
  }

  @Test(description = "Modify payment data disbursement value from false to true")
  public void modifyPaymentDataDisbursementToTrue() {
    JsonPatchRequestModel model = getValidPatchRequestModel();
    model.value = false;
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody();
    apiViewPerson
        .getPerson(personResponse.getIntPersonId(), INT.toString())
        .is200WithSuccessScheme()
        .checkDisbursementIsEqualTo(paymentMethod, 0, false);
    model.value = true;
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody();
    apiViewPerson
        .getPerson(personResponse.getIntPersonId(), INT.toString())
        .is200WithSuccessScheme()
        .checkDisbursementIsEqualTo(paymentMethod, 0, true);
  }

  @Test(description = "Modify payment data disbursement value from true to false by EXT personId")
  public void modifyPaymentDataDisbursementByExtPersonIdTest() {
    JsonPatchRequestModel model = getValidPatchRequestModel();
    model.value = false;
    api.builder()
        .personId(personResponse.getExtPersonId())
        .personIdType(EXT.toString())
        .paymentDataId(paymentDataId)
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody();
    apiViewPerson
        .getPerson(personResponse.getExtPersonId(), EXT.toString())
        .is200WithSuccessScheme()
        .checkDisbursementIsEqualTo(paymentMethod, 0, false);
  }

  @Test(
      description =
          "Modify payment data disbursement value from true to false by default personIdType")
  public void modifyPaymentDataDisbursementByDefaultPersonIdTypeTest() {
    JsonPatchRequestModel model = getValidPatchRequestModel();
    model.value = false;
    api.builder()
        .personId(personResponse.getExtPersonId())
        .paymentDataId(paymentDataId)
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody();
    apiViewPerson
        .getPerson(personResponse.getExtPersonId(), EXT.toString())
        .is200WithSuccessScheme()
        .checkDisbursementIsEqualTo(paymentMethod, 0, false);
  }
}
