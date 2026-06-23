package com.allianz.verifications.persons;

import static org.apache.http.HttpStatus.SC_NO_CONTENT;

import com.allianz.constants.PersonIdType;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.verifications.PartyBasicVerification;
import io.restassured.response.Response;

public class PatchPersonEmailVerification
    extends PartyBasicVerification<PatchPersonEmailVerification> {
  private final GetPersonsRequest api = new PartyMgmtApiProvider().getPersonsRequest();

  public PatchPersonEmailVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_NO_CONTENT) {
      deserializeToErrorResponseModel();
    }
  }

  public PatchPersonEmailVerification checkEmailAllowedForAdvertisement(
      String personId, PersonIdType personIdType, String expectedEmail, boolean expectedValue) {
    api.getPerson(personId, personIdType.toString())
        .checkEmailAllowedForAdvertisement(expectedEmail, expectedValue);
    return this;
  }
}
