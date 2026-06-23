package com.allianz.requests.persons;

import static com.allianz.requests.PartyMgmtBaseRequest.Endpoints.PERSONS_PATCH_PAYMENT_DATA;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.requests.requestbuilders.PatchRequestBuilder;
import com.allianz.verifications.persons.PatchPaymentDataVerification;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.HashMap;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PatchPaymentDataRequest extends PartyMgmtBaseRequest {

  public PatchPaymentDataRequest() {}

  public ModifyPaymentDataBuilder builder() {
    return new ModifyPaymentDataBuilder();
  }

  private PatchPaymentDataVerification patchPaymentData(
      String personId,
      String paymentDataId,
      String body,
      Map<String, Object> headers,
      Map<String, Object> queryParams) {
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .headers(headers)
            .queryParams(queryParams)
            .body(body)
            .patch(String.format(PERSONS_PATCH_PAYMENT_DATA, personId, paymentDataId))
            .andReturn();
    return new PatchPaymentDataVerification(response);
  }

  public class ModifyPaymentDataBuilder extends PatchRequestBuilder<ModifyPaymentDataBuilder> {

    private String personId;
    private String paymentDataId;
    private Map<String, Object> headers = Map.of("Content-Type", defaultContentType);
    private final Map<String, Object> queryParams = new HashMap<>();

    public ModifyPaymentDataBuilder personId(String personId) {
      this.personId = personId;
      return this;
    }

    public ModifyPaymentDataBuilder personIdType(String personIdType) {
      this.queryParams.put("personIdType", personIdType);
      return this;
    }

    public ModifyPaymentDataBuilder paymentDataId(String paymentDataId) {
      this.paymentDataId = paymentDataId;
      return this;
    }

    public ModifyPaymentDataBuilder customHeaders(Map<String, Object> headers) {
      this.headers = headers;
      return this;
    }

    @Override
    public PatchPaymentDataVerification performRequest() {
      String body = prepareBody();
      return patchPaymentData(personId, paymentDataId, body, headers, queryParams);
    }
  }
}
