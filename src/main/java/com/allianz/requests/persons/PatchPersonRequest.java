package com.allianz.requests.persons;

import static com.allianz.requests.PartyMgmtBaseRequest.Endpoints.PERSON;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.requests.requestbuilders.PatchRequestBuilder;
import com.allianz.verifications.persons.PatchPersonVerification;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.HashMap;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PatchPersonRequest extends PartyMgmtBaseRequest {

  public PatchPersonRequest() {}

  public ModifyPaymentDataBuilder builder() {
    return new ModifyPaymentDataBuilder();
  }

  private PatchPersonVerification patchPaymentData(
      String personId, String body, String contentType, Map<String, Object> queryParams) {
    log.info("Making PATCH call to: {}", String.format(PERSON, personId));
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .header("Content-Type", contentType)
            .queryParams(queryParams)
            .body(body)
            .patch(String.format(PERSON, personId))
            .andReturn();
    return new PatchPersonVerification(response);
  }

  public class ModifyPaymentDataBuilder extends PatchRequestBuilder<ModifyPaymentDataBuilder> {

    private String personId;
    private String contentType = defaultContentType.toString();
    private final Map<String, Object> queryParams = new HashMap<>();
    private String body = null;

    public ModifyPaymentDataBuilder personId(String personId) {
      this.personId = personId;
      return this;
    }

    public ModifyPaymentDataBuilder personIdType(String personIdType) {
      this.queryParams.put("personIdType", personIdType);
      return this;
    }

    public ModifyPaymentDataBuilder body(String body) {
      this.body = body;
      return this;
    }

    public ModifyPaymentDataBuilder contentType(String contentType) {
      this.contentType = contentType;
      return this;
    }

    @Override
    public PatchPersonVerification performRequest() {
      return patchPaymentData(
          personId, body == null ? prepareBody() : body, contentType, queryParams);
    }
  }
}
