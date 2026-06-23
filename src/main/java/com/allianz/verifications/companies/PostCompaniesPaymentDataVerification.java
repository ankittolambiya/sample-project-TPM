package com.allianz.verifications.companies;

import static org.apache.http.HttpStatus.SC_OK;

import com.allianz.model.responses.companies.PostCompaniesPaymentDataResponseModel;
import com.allianz.ta.abs.requests.AbsApiProvider;
import com.allianz.ta.abs.verifications.partyverification.PartyVerification;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.PartyBasicVerification;
import io.restassured.response.Response;
import java.util.Map;
import java.util.stream.IntStream;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;

@Slf4j
public class PostCompaniesPaymentDataVerification
    extends PartyBasicVerification<PostCompaniesPaymentDataVerification> {
  private static final String SCHEME_PATH_201 =
      "schemes/companies/paymentdata/post/201_response_scheme.json";
  private PostCompaniesPaymentDataResponseModel responseModel;

  public PostCompaniesPaymentDataVerification(Response response) {
    super(response, SCHEME_PATH_201);
    responseModel =
        JsonUtils.deserialize(getResponseBody(), PostCompaniesPaymentDataResponseModel.class);
    if (responseModel == null || responseModel.getPaymentDataId() == null) {
      deserializeToErrorResponseModel();
    }
  }

  public PostCompaniesPaymentDataVerification checkPaymentDataExistInAbs() {
    PartyVerification absResponse =
        new AbsApiProvider()
            .getAbsContractsRequest()
            .getParty(responseModel.getCompanyId(), Map.of("resolve", "paymentMethods"))
            .checkResponseCodeIs(SC_OK);
    int absPaymentDataArraySize =
        JsonUtils.getJsonArraySizeJsonPath(absResponse.getResponseBody(), "$.paymentMethods");
    Assertions.assertThat(absPaymentDataArraySize).isGreaterThan(0);
    boolean expectedPaymentDataIdExistInAbs =
        IntStream.range(0, absPaymentDataArraySize)
            .anyMatch(
                index ->
                    absResponse
                        .getFieldJsonPath(String.format("$.paymentMethods[%d].self", index))
                        .equals(responseModel.getPaymentDataId()));
    Assertions.assertThat(expectedPaymentDataIdExistInAbs)
        .withFailMessage(
            String.format(
                "paymentDataId not found on a company in ABS: %s", responseModel.getCompanyId()))
        .isTrue();
    return this;
  }
}
