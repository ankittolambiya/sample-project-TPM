package com.allianz.persons.get;

import static com.allianz.data.GetPersonData.EXT_PERSON_ID;
import static com.allianz.data.GetPersonData.NO_PAYMENT_DATA_PERSON_ID;

import com.allianz.constants.PersonIdType;
import com.allianz.data.GetPersonData;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import org.testng.annotations.Test;

public class GetPersonsTest {

  private final GetPersonsRequest api = new PartyMgmtApiProvider().getPersonsRequest();

  @Test(
      description = "GET Person view with different payment data",
      dataProvider = "getPersonIdWithDifferentPaymentType",
      dataProviderClass = GetPersonData.class)
  public void getPersonViewWithDifferentPaymentData(String personId) {
    api.getPerson(personId, PersonIdType.INT.toString())
        .is200WithSuccessScheme()
        .checkReceivedPersonIdMatchTo(personId)
        .checkPaymentDataIds(personId)
        .checkPaymentDataDetails(personId);
  }

  @Test(description = "GET Person by EXT person Id")
  public void getPersonByExtPersonId() {
    api.getPerson(EXT_PERSON_ID, PersonIdType.EXT.toString())
        .is200WithSuccessScheme()
        .checkReceivedExtPersonIdMatchTo(EXT_PERSON_ID);
  }

  @Test(description = "GET Person when personIdType not provided (default value)")
  public void getPersonByDefaultPersonIdType() {
    api.getPerson(EXT_PERSON_ID)
        .is200WithSuccessScheme()
        .checkReceivedExtPersonIdMatchTo(EXT_PERSON_ID);
  }

  @Test(description = "GET Person view without payment data")
  public void getPersonViewWithNoPaymentData() {
    api.getPerson(NO_PAYMENT_DATA_PERSON_ID, PersonIdType.INT.toString())
        .is200WithSuccessScheme()
        .checkReceivedPersonIdMatchTo(NO_PAYMENT_DATA_PERSON_ID)
        .checkPaymentDataIsEmpty(NO_PAYMENT_DATA_PERSON_ID);
  }
}
