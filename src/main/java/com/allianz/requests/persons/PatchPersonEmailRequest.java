package com.allianz.requests.persons;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.requests.requestbuilders.PatchRequestBuilder;
import com.allianz.verifications.persons.PatchPersonEmailVerification;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PatchPersonEmailRequest extends PartyMgmtBaseRequest {

  public PatchPersonEmailRequest() {}

  public PatchPersonEmailBuilder builder() {
    return new PatchPersonEmailBuilder();
  }

  private PatchPersonEmailVerification patchPersonEmail(
      String personId,
      String contactChannelId,
      String body,
      ContentType contentType,
      Map<String, Object> queryParams) {
    log.info(
        "Making PATCH call to: {}",
        String.format(Endpoints.PERSONS_PATCH_EMAIL, personId, contactChannelId));

    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .header("Content-Type", contentType)
            .queryParams(queryParams)
            .body(body)
            .patch(String.format(Endpoints.PERSONS_PATCH_EMAIL, personId, contactChannelId))
            .andReturn();

    return new PatchPersonEmailVerification(response);
  }

  public class PatchPersonEmailBuilder extends PatchRequestBuilder<PatchPersonEmailBuilder> {

    private String personId;
    private String contactChannelId;
    private ContentType contentType = defaultContentType;
    private String body = null;

    public PatchPersonEmailBuilder personId(String personId) {
      this.personId = personId;
      return this;
    }

    public PatchPersonEmailBuilder contactChannelId(String contactChannelId) {
      this.contactChannelId = contactChannelId;
      return this;
    }

    public PatchPersonEmailBuilder personIdType(String personIdType) {
      addQueryParameter("personIdType", personIdType);
      return this;
    }

    public PatchPersonEmailBuilder body(String body) {
      this.body = body;
      return this;
    }

    public PatchPersonEmailBuilder contentType(ContentType contentType) {
      this.contentType = contentType;
      return this;
    }

    @Override
    public PatchPersonEmailVerification performRequest() {
      return patchPersonEmail(
          personId,
          contactChannelId,
          body == null ? prepareBody() : body,
          contentType,
          getQueryParameters());
    }
  }
}
