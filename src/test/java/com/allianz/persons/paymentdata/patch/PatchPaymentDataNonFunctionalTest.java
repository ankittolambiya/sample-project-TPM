package com.allianz.persons.paymentdata.patch;

import static com.allianz.constants.PersonIdType.INT;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.data.PatchPaymentData.getValidPatchRequestModel;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.constants.ContractType;
import com.allianz.constants.PaymentCreationType;
import com.allianz.data.PostPaymentData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.PatchPaymentDataRequest;
import com.allianz.requests.persons.PostPersonsPaymentDataRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import io.restassured.http.ContentType;
import java.util.Collections;
import java.util.Map;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

public class PatchPaymentDataNonFunctionalTest {

  private final PatchPaymentDataRequest api =
      new PartyMgmtApiProvider().getModifyPaymentDataRequest();
  private final PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
  private final PostPersonsPaymentDataRequest apiPaymentData =
      new PartyMgmtApiProvider().getPersonsPaymentDataRequest();
  private PostPersonsVerification personResponse;
  private String paymentDataId;

  @BeforeTest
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
            .body(PostPaymentData.getPaymentDataRequestBodyAllFields(PaymentCreationType.IBAN))
            .performRequest()
            .getPaymentDataId();
  }

  @Test(description = "Modify payment data without contentType header")
  public void withoutContentTypeTest() {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .customHeaders(Collections.EMPTY_MAP)
        .addPatchOperation(getValidPatchRequestModel())
        .performRequest()
        .is415WithErrorScheme()
        .consistOfError(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }

  @Test(description = "Modify payment data with invalid contentType")
  public void invalidContentTypeTest() {
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .paymentDataId(paymentDataId)
        .customHeaders(Map.of("contentType", ContentType.TEXT))
        .addPatchOperation(getValidPatchRequestModel())
        .performRequest()
        .is415WithErrorScheme()
        .consistOfError(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }
}
