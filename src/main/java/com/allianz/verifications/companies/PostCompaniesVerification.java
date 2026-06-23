package com.allianz.verifications.companies;

import static org.apache.http.HttpStatus.SC_OK;

import com.allianz.model.responses.companies.PostCompanyResponseModel;
import com.allianz.ta.abs.requests.AbsApiProvider;
import com.allianz.ta.abs.verifications.partyverification.PartyVerification;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.BFIVerification;
import io.restassured.response.Response;
import java.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;

@Slf4j
public class PostCompaniesVerification extends BFIVerification<PostCompaniesVerification> {

  private static final String SCHEME_PATH_201 = "schemes/companies/post/201_response_scheme.json";

  private PostCompanyResponseModel responseModel;

  public PostCompaniesVerification(Response response) {
    super(response, SCHEME_PATH_201);
    responseModel = JsonUtils.deserialize(getResponseBody(), PostCompanyResponseModel.class);
    if (responseModel == null || responseModel.getCompanyId() == null) {
      deserializeToErrorResponseModel();
    }
  }

  public PostCompaniesVerification checkCompanyExistInAbs() {
    PartyVerification absResponse =
        new AbsApiProvider()
            .getAbsContractsRequest()
            .getParty(getCompanyId(), Collections.emptyMap())
            .checkResponseCodeIs(SC_OK)
            .checkFieldPresent("$.self");
    Assertions.assertThat(absResponse.getSelf()).isEqualTo(getCompanyId());
    return this;
  }

  public String getCompanyId() {
    return responseModel.getCompanyId();
  }
}
