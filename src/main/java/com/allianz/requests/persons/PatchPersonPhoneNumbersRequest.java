package com.allianz.requests.persons;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.requests.requestbuilders.PatchRequestBuilder;
import com.allianz.verifications.persons.PatchPersonPhoneNumbersVerification;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PatchPersonPhoneNumbersRequest extends PartyMgmtBaseRequest {

  public PatchPersonPhoneNumbersRequest() {}

  public PatchPersonPhoneNumbersBuilder builder() {
    return new PatchPersonPhoneNumbersBuilder();
  }

  private PatchPersonPhoneNumbersVerification patchPersonPhoneNumbers(
      String personId,
      String contactChannelId,
      String body,
      ContentType contentType,
      Map<String, Object> queryParams) {
    log.info(
        "Making PATCH call to: {}",
        String.format(Endpoints.PERSONS_PATCH_PHONE_NUMBERS, personId, contactChannelId));

    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .header("Content-Type", contentType)
            .queryParams(queryParams)
            .body(body)
            .patch(String.format(Endpoints.PERSONS_PATCH_PHONE_NUMBERS, personId, contactChannelId))
            .andReturn();

    return new PatchPersonPhoneNumbersVerification(response);
  }

  public class PatchPersonPhoneNumbersBuilder
      extends PatchRequestBuilder<PatchPersonPhoneNumbersBuilder> {

    private String personId;
    private String contactChannelId;
    private ContentType contentType = defaultContentType;
    private String body = null;

    public PatchPersonPhoneNumbersBuilder personId(String personId) {
      this.personId = personId;
      return this;
    }

    public PatchPersonPhoneNumbersBuilder contactChannelId(String contactChannelId) {
      this.contactChannelId = contactChannelId;
      return this;
    }

    public PatchPersonPhoneNumbersBuilder personIdType(String personIdType) {
      addQueryParameter("personIdType", personIdType);
      return this;
    }

    public PatchPersonPhoneNumbersBuilder body(String body) {
      this.body = body;
      return this;
    }

    public PatchPersonPhoneNumbersBuilder contentType(ContentType contentType) {
      this.contentType = contentType;
      return this;
    }

    @Override
    public PatchPersonPhoneNumbersVerification performRequest() {
      return patchPersonPhoneNumbers(
          personId,
          contactChannelId,
          body == null ? prepareBody() : body,
          contentType,
          getQueryParameters());
    }
  }
}
