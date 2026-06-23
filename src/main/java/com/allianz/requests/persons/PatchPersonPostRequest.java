package com.allianz.requests.persons;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.requests.requestbuilders.PatchRequestBuilder;
import com.allianz.verifications.persons.PatchPersonPostVerification;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PatchPersonPostRequest extends PartyMgmtBaseRequest {

  public PatchPersonPostRequest() {}

  public PatchPersonPostBuilder builder() {
    return new PatchPersonPostBuilder();
  }

  private PatchPersonPostVerification patchPersonPost(
      String personId,
      String contactChannelId,
      String body,
      ContentType contentType,
      Map<String, Object> queryParams) {
    log.info(
        "Making PATCH call to: {}",
        String.format(Endpoints.PERSONS_PATCH_POST, personId, contactChannelId));

    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .header("Content-Type", contentType)
            .queryParams(queryParams)
            .body(body)
            .patch(String.format(Endpoints.PERSONS_PATCH_POST, personId, contactChannelId))
            .andReturn();

    return new PatchPersonPostVerification(response);
  }

  public class PatchPersonPostBuilder extends PatchRequestBuilder<PatchPersonPostBuilder> {

    private String personId;
    private String contactChannelId;
    private ContentType contentType = defaultContentType;

    public PatchPersonPostBuilder personId(String personId) {
      this.personId = personId;
      return this;
    }

    public PatchPersonPostBuilder contactChannelId(String contactChannelId) {
      this.contactChannelId = contactChannelId;
      return this;
    }

    public PatchPersonPostBuilder personIdType(String personIdType) {
      addQueryParameter("personIdType", personIdType);
      return this;
    }

    public PatchPersonPostBuilder body(String body) {
      addBody(body);
      return this;
    }

    public PatchPersonPostBuilder contentType(ContentType contentType) {
      this.contentType = contentType;
      return this;
    }

    @Override
    public PatchPersonPostVerification performRequest() {
      return patchPersonPost(
          personId,
          contactChannelId,
          getBody() == null ? prepareBody() : getBody(),
          contentType,
          getQueryParameters());
    }
  }
}
