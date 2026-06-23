package com.allianz.requests.companies;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.requests.requestbuilders.RequestBuilder;
import com.allianz.verifications.companies.GetCompaniesVerification;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class GetCompaniesRequest extends PartyMgmtBaseRequest {

  public GetCompaniesRequest() {
    super();
  }

  public GetCompanyRequestBuilder builder() {
    return new GetCompanyRequestBuilder();
  }

  private GetCompaniesVerification getCompanies(Map<String, Object> queryParams) {
    return new GetCompaniesVerification(get(Endpoints.COMPANIES, queryParams));
  }

  public class GetCompanyRequestBuilder extends RequestBuilder {

    public GetCompanyRequestBuilder customerNumber(String customerNumber) {
      addQueryParameter("customerNumber", customerNumber);
      return this;
    }

    @Override
    public GetCompaniesVerification performRequest() {
      return getCompanies(getQueryParameters());
    }
  }
}
