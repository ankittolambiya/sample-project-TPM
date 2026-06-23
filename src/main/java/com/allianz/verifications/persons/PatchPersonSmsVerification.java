package com.allianz.verifications.persons;

import static org.apache.http.HttpStatus.SC_NO_CONTENT;

import com.allianz.constants.PersonIdType;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.verifications.PartyBasicVerification;
import io.restassured.response.Response;

public class PatchPersonSmsVerification extends PartyBasicVerification<PatchPersonSmsVerification> {
  private final GetPersonsRequest api = new PartyMgmtApiProvider().getPersonsRequest();

  public PatchPersonSmsVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_NO_CONTENT) {
      deserializeToErrorResponseModel();
    }
  }

  public PatchPersonSmsVerification checkSmsAllowedForAdvertisement(
      String personId, PersonIdType personIdType, String expectedSms, boolean expectedValue) {
    api.getPerson(personId, personIdType.toString())
        .checkSmsAllowedForAdvertisement(expectedSms, expectedValue);
    return this;
  }
}
