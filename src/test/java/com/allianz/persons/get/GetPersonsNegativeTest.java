package com.allianz.persons.get;

import static com.allianz.constants.PartyValidationRule.VR_MAX_LENGTH;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE022;
import static com.allianz.data.GetPersonData.EXT_PERSON_ID;
import static com.allianz.data.GetPersonData.MORE_THEN_ONE_PERSON_FOUND_EXT_ID;
import static com.allianz.data.GetPersonData.NO_PERSON_FOUND_PERSON_ID;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.constants.PersonIdType;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.utils.StringUtils;
import org.testng.annotations.Test;

public class GetPersonsNegativeTest {

  private final GetPersonsRequest api = new PartyMgmtApiProvider().getPersonsRequest();

  @Test(description = "Check error when personId has exceeded length")
  public void exceededPersonIdTest() {
    api.getPerson(StringUtils.generateRandomString(255))
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("personId")
                .validationRule(String.format(VR_MAX_LENGTH, 254)));
  }

  @Test(description = "Check error when personIdType has unsupported value")
  public void unsupportedPersonIdTypeTests() {
    api.getPerson(EXT_PERSON_ID, "external")
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014).invalidParameter("personIdType").supportedValues(PersonIdType.values()));
  }

  @Test(description = "Check error when person not found bu EXT person Id")
  public void personNotFoundByExtPersonId() {
    api.getPerson(StringUtils.generateRandomString(254), PersonIdType.EXT.name())
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("personId"));
  }

  @Test(description = "Check error when person not found")
  public void noPersonFoundTest() {
    api.getPerson(NO_PERSON_FOUND_PERSON_ID, PersonIdType.INT.toString())
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("personId"));
  }

  @Test(description = "Check error when more then one person found by EXT person Id")
  public void moreThenOnePersonFound() {
    api.getPerson(MORE_THEN_ONE_PERSON_FOUND_EXT_ID, PersonIdType.EXT.toString())
        .is409WithErrorScheme()
        .consistOfError(error(CE022).invalidParameter("personId"));
  }
}
