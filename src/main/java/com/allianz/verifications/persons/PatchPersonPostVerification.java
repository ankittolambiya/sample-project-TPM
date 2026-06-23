package com.allianz.verifications.persons;

import static org.apache.http.HttpStatus.SC_NO_CONTENT;

import com.allianz.constants.PersonIdType;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.verifications.PartyBasicVerification;
import io.restassured.response.Response;

public class PatchPersonPostVerification
    extends PartyBasicVerification<PatchPersonPostVerification> {
  private final GetPersonsRequest api = new PartyMgmtApiProvider().getPersonsRequest();

  public PatchPersonPostVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_NO_CONTENT) {
      deserializeToErrorResponseModel();
    }
  }

  public PatchPersonPostVerification checkPostAllowedForAdvertisement(
      String personId, PersonIdType personIdType, boolean expectedValue) {
    api.getPerson(personId, personIdType.toString())
        .checkPostAllowedForAdvertisement(expectedValue);
    return this;
  }
}
