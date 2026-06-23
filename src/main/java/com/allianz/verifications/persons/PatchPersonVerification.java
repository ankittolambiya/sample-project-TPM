package com.allianz.verifications.persons;

import static org.apache.http.HttpStatus.SC_NO_CONTENT;
import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.constants.PersonIdType;
import com.allianz.model.VulnerabilityModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.verifications.PartyBasicVerification;
import io.restassured.response.Response;

public class PatchPersonVerification extends PartyBasicVerification<PatchPersonVerification> {

  private final GetPersonsRequest api = new PartyMgmtApiProvider().getPersonsRequest();

  public PatchPersonVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_NO_CONTENT) {
      deserializeToErrorResponseModel();
    }
  }

  public PatchPersonVerification checkVulnerabilityChangesApplied(
      String personId, VulnerabilityModel expected) {
    api.getPerson(personId, PersonIdType.INT.toString()).checkVulnerabilityEqualTo(expected);
    return this;
  }

  public PatchPersonVerification checkVatIdChangesApplied(String personId, String expectedVatId) {
    String actualVatId =
        api.getPerson(personId, PersonIdType.INT.toString()).getResponseModel().getVatId();
    assertThat(actualVatId).isEqualTo(expectedVatId);
    return this;
  }
}
