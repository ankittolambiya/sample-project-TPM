package com.allianz.verifications.companies;

import com.allianz.model.responses.companies.CompanyResponseModel;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.BFIVerification;
import io.restassured.response.Response;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GetCompaniesVerification extends BFIVerification<GetCompaniesVerification> {

  private static final String SCHEME_200 = "schemes/companies/get/200_response_scheme.json";

  private CompanyResponseModel[] responseModel;

  public GetCompaniesVerification(Response response) {
    super(response, SCHEME_200);
    try {
      responseModel = JsonUtils.deserialize(getResponseBody(), CompanyResponseModel[].class);
    } catch (Exception ex) {
      log.warn("Couldn't parse JSON response");
      deserializeToErrorResponseModel();
    }
  }
}
