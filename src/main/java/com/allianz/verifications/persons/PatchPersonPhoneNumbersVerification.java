package com.allianz.verifications.persons;

import static org.apache.http.HttpStatus.SC_NO_CONTENT;

import com.allianz.constants.PersonIdType;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.verifications.PartyBasicVerification;
import io.restassured.response.Response;

public class PatchPersonPhoneNumbersVerification
    extends PartyBasicVerification<PatchPersonPhoneNumbersVerification> {
  private final GetPersonsRequest api = new PartyMgmtApiProvider().getPersonsRequest();

  public PatchPersonPhoneNumbersVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_NO_CONTENT) {
      deserializeToErrorResponseModel();
    }
  }

  public PatchPersonPhoneNumbersVerification checkPhoneNumbersAllowedForAdvertisement(
      String personId,
      PersonIdType personIdType,
      String expectedPhoneNumber,
      boolean expectedValue) {
    api.getPerson(personId, personIdType.toString())
        .checkPhoneNumberAllowedForAdvertisement(expectedPhoneNumber, expectedValue);
    return this;
  }
}
