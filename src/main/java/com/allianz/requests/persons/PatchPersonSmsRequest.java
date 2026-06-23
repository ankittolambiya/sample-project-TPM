package com.allianz.requests.persons;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.requests.requestbuilders.PatchRequestBuilder;
import com.allianz.verifications.persons.PatchPersonSmsVerification;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PatchPersonSmsRequest extends PartyMgmtBaseRequest {

  public PatchPersonSmsRequest() {}

  public PatchPersonSmsBuilder builder() {
    return new PatchPersonSmsBuilder();
  }

  private PatchPersonSmsVerification patchPersonSms(
      String personId,
      String contactChannelId,
      String body,
      ContentType contentType,
      Map<String, Object> queryParams) {
    log.info(
        "Making PATCH call to: {}",
        String.format(Endpoints.PERSONS_PATCH_SMS, personId, contactChannelId));

    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .header("Content-Type", contentType)
            .queryParams(queryParams)
            .body(body)
            .patch(String.format(Endpoints.PERSONS_PATCH_SMS, personId, contactChannelId))
            .andReturn();

    return new PatchPersonSmsVerification(response);
  }

  public class PatchPersonSmsBuilder extends PatchRequestBuilder<PatchPersonSmsBuilder> {

    private String personId;
    private String contactChannelId;
    private ContentType contentType = defaultContentType;
    private String body = null;

    public PatchPersonSmsBuilder personId(String personId) {
      this.personId = personId;
      return this;
    }

    public PatchPersonSmsBuilder contactChannelId(String contactChannelId) {
      this.contactChannelId = contactChannelId;
      return this;
    }

    public PatchPersonSmsBuilder personIdType(String personIdType) {
      addQueryParameter("personIdType", personIdType);
      return this;
    }

    public PatchPersonSmsBuilder body(String body) {
      this.body = body;
      return this;
    }

    public PatchPersonSmsBuilder contentType(ContentType contentType) {
      this.contentType = contentType;
      return this;
    }

    @Override
    public PatchPersonSmsVerification performRequest() {
      return patchPersonSms(
          personId,
          contactChannelId,
          body == null ? prepareBody() : body,
          contentType,
          getQueryParameters());
    }
  }
}
