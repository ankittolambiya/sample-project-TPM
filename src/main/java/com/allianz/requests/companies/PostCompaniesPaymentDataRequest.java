package com.allianz.requests.companies;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.requests.requestbuilders.RequestBuilder;
import com.allianz.verifications.companies.PostCompaniesPaymentDataVerification;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PostCompaniesPaymentDataRequest extends PartyMgmtBaseRequest {

  public PostCompaniesPaymentDataRequest() {}

  public PostPaymentDataRequestBuilder builder() {
    return new PostPaymentDataRequestBuilder();
  }

  private PostCompaniesPaymentDataVerification postPaymentData(
      String companyId, String body, ContentType contentType) {
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .contentType(contentType)
            .body(body)
            .post(String.format(Endpoints.COMPANIES_PAYMENT_DATA, companyId))
            .andReturn();
    return new PostCompaniesPaymentDataVerification(response);
  }

  public class PostPaymentDataRequestBuilder extends RequestBuilder {
    private String companyId;
    private ContentType contentType = ContentType.JSON;

    public PostPaymentDataRequestBuilder companyId(String companyId) {
      this.companyId = companyId;
      return this;
    }

    public PostPaymentDataRequestBuilder setContentType(ContentType contentType) {
      this.contentType = contentType;
      return this;
    }

    public PostPaymentDataRequestBuilder body(String body) {
      addBody(body);
      return this;
    }

    @Override
    public PostCompaniesPaymentDataVerification performRequest() {
      return postPaymentData(companyId, getBody(), contentType);
    }
  }
}
