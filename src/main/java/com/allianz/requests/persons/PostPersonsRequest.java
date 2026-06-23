package com.allianz.requests.persons;

import static com.allianz.constants.PostPersonsParameters.CONTRACT_NUMBER;
import static com.allianz.constants.PostPersonsParameters.CONTRACT_NUMBER_TYPE;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.requests.requestbuilders.RequestBuilder;
import com.allianz.verifications.persons.PostPersonsVerification;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PostPersonsRequest extends PartyMgmtBaseRequest {

  public PostPersonsRequest() {}

  public PostPersonsRequestBuilder builder() {
    return new PostPersonsRequestBuilder();
  }

  private PostPersonsVerification postPersons(
      String body, ContentType contentType, Map<String, Object> queryParams) {
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .accept(defaultContentType)
            .contentType(contentType)
            .queryParams(queryParams)
            .body(body)
            .post(Endpoints.PERSONS)
            .andReturn();
    return new PostPersonsVerification(response);
  }

  public class PostPersonsRequestBuilder extends RequestBuilder {

    private ContentType contentType = ContentType.JSON;

    public PostPersonsRequestBuilder contractNumber(String contractNumber) {
      addQueryParameter(CONTRACT_NUMBER, contractNumber);
      return this;
    }

    public PostPersonsRequestBuilder contractNumberType(String contractNumberType) {
      addQueryParameter(CONTRACT_NUMBER_TYPE, contractNumberType);
      return this;
    }

    public PostPersonsRequestBuilder setContentType(ContentType contentType) {
      this.contentType = contentType;
      return this;
    }

    public PostPersonsRequestBuilder body(String body) {
      addBody(body);
      return this;
    }

    @Override
    public PostPersonsVerification performRequest() {
      return postPersons(getBody(), contentType, getQueryParameters());
    }
  }
}
