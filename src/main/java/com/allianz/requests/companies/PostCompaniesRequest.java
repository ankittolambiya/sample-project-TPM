package com.allianz.requests.companies;

import static com.allianz.constants.PostPersonsParameters.CONTRACT_NUMBER;
import static com.allianz.constants.PostPersonsParameters.CONTRACT_NUMBER_TYPE;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.requests.requestbuilders.RequestBuilder;
import com.allianz.verifications.companies.PostCompaniesVerification;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PostCompaniesRequest extends PartyMgmtBaseRequest {

  public PostCompaniesRequest() {}

  public PostCompaniesRequestBuilder builder() {
    return new PostCompaniesRequestBuilder();
  }

  private PostCompaniesVerification postCompany(
      String body, ContentType contentType, Map<String, Object> queryParams) {
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .accept(defaultContentType)
            .contentType(contentType)
            .queryParams(queryParams)
            .body(body)
            .post(Endpoints.COMPANIES)
            .andReturn();
    return new PostCompaniesVerification(response);
  }

  public class PostCompaniesRequestBuilder extends RequestBuilder {

    private ContentType contentType = ContentType.JSON;

    public PostCompaniesRequestBuilder contractNumber(String contractNumber) {
      addQueryParameter(CONTRACT_NUMBER, contractNumber);
      return this;
    }

    public PostCompaniesRequestBuilder contractNumberType(String contractNumberType) {
      addQueryParameter(CONTRACT_NUMBER_TYPE, contractNumberType);
      return this;
    }

    public PostCompaniesRequestBuilder setContentType(ContentType contentType) {
      this.contentType = contentType;
      return this;
    }

    public PostCompaniesRequestBuilder body(String body) {
      addBody(body);
      return this;
    }

    @Override
    public PostCompaniesVerification performRequest() {
      return postCompany(getBody(), contentType, getQueryParameters());
    }
  }
}
