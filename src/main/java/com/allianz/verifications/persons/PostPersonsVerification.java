package com.allianz.verifications.persons;

import static com.allianz.constants.ContractCategory.OP;
import static com.allianz.requests.PartyMgmtBaseRequest.Endpoints.PERSONS;
import static java.util.Map.entry;

import com.allianz.constants.ContractCategory;
import com.allianz.constants.ContractType;
import com.allianz.model.PersonRequestModel;
import com.allianz.model.responses.persons.PostPersonResponseModel;
import com.allianz.ta.abs.requests.AbsApiProvider;
import com.allianz.ta.abs.requests.AbsTravelRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.BFIVerification;
import io.restassured.response.Response;
import java.util.Collections;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;

@Slf4j
public class PostPersonsVerification extends BFIVerification<PostPersonsVerification> {
  private static final String SCHEME_PATH_201 = "schemes/persons/post/201_response_scheme.json";
  private static final String LOCATION_HEADER_PATTERN = PERSONS + "/%s?personIdType=INT";
  private PostPersonResponseModel responseModel;

  public PostPersonsVerification(Response response) {
    super(response, SCHEME_PATH_201);
    responseModel = JsonUtils.deserialize(getResponseBody(), PostPersonResponseModel.class);
    if (responseModel == null || responseModel.getIntPersonId() == null) {
      deserializeToErrorResponseModel();
    }
  }

  public PostPersonsVerification checkLocationHeader() {
    String actualLocationHeader = getResponse().getHeader("location");
    String expectedLocationHeader =
        String.format(LOCATION_HEADER_PATTERN, responseModel.getIntPersonId());
    Assertions.assertThat(actualLocationHeader).isEqualTo(expectedLocationHeader);
    return this;
  }

  public PostPersonsVerification checkExtPersonId(PersonRequestModel request) {
    Assertions.assertThat(responseModel.getExtPersonId()).isEqualTo(request.getExtPersonId());
    return this;
  }

  public PostPersonsVerification checkInsuranceCompanyNameSetCorrectly(
      String contractNumber, ContractType contractType, ContractCategory contractCategory) {
    AbsTravelRequest absRequest = new AbsApiProvider().getAbsContractsRequest();
    String contractLink =
        absRequest
            .getContractInfos(
                Map.ofEntries(
                    entry(contractType.getFullName(), contractNumber), entry("phases", 3)))
            .getContractLinks()
            .get(0);

    Map<String, Object> query =
        contractCategory.equals(OP) ? Map.of("logicalSection", "V_GRP") : Collections.emptyMap();

    String expectedInsuranceCompanyName =
        absRequest
            .getContractByContractLink(contractLink, Collections.emptyList(), query)
            .getFieldJsonPath("$.insuranceCompanyName");

    String absResponse =
        new AbsApiProvider()
            .getAbsContractsRequest()
            .getParty(getIntPersonId(), Collections.emptyMap())
            .getResponseBody();
    String actualInsuranceCompanyName =
        JsonUtils.getFieldValueJsonPath(absResponse, "extEntity.insuranceCompanyName").toString();

    Assertions.assertThat(actualInsuranceCompanyName).isEqualTo(expectedInsuranceCompanyName);
    return this;
  }

  public String getIntPersonId() {
    return responseModel.getIntPersonId();
  }

  public String getExtPersonId() {
    return responseModel.getExtPersonId();
  }
}
