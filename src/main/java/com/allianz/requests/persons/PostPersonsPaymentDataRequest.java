package com.allianz.requests.persons;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.requests.requestbuilders.RequestBuilder;
import com.allianz.verifications.persons.PostPersonsPaymentDataVerification;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.HashMap;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PostPersonsPaymentDataRequest extends PartyMgmtBaseRequest {

  public PostPersonsPaymentDataRequest() {}

  public PostPaymentDataRequestBuilder builder() {
    return new PostPaymentDataRequestBuilder();
  }

  private PostPersonsPaymentDataVerification postPaymentData(
      String personId, String body, Map<String, Object> headers, Map<String, Object> queryParams) {
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .headers(headers)
            .queryParams(queryParams)
            .body(body)
            .post(String.format(Endpoints.PERSONS_PAYMENT_DATA, personId))
            .andReturn();
    return new PostPersonsPaymentDataVerification(response);
  }

  public class PostPaymentDataRequestBuilder extends RequestBuilder {
    private String personId;
    private Map<String, Object> headers = Map.of("Content-Type", defaultContentType);
    private final Map<String, Object> queryParams = new HashMap<>();

    public PostPaymentDataRequestBuilder personId(String personId) {
      this.personId = personId;
      return this;
    }

    public PostPaymentDataRequestBuilder personIdType(String personIdType) {
      this.queryParams.put("personIdType", personIdType);
      return this;
    }

    public PostPaymentDataRequestBuilder body(String body) {
      addBody(body);
      return this;
    }

    @Override
    public PostPersonsPaymentDataVerification performRequest() {
      return postPaymentData(personId, getBody(), headers, queryParams);
    }
  }
}
