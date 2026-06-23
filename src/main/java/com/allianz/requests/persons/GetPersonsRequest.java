package com.allianz.requests.persons;

import com.allianz.requests.PartyMgmtBaseRequest;
import com.allianz.verifications.persons.GetPersonsVerification;
import java.util.Collections;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class GetPersonsRequest extends PartyMgmtBaseRequest {

  public GetPersonsRequest() {}

  public GetPersonsVerification getPerson(String personId, String personIdType) {
    return getPerson(personId, Map.of("personIdType", personIdType));
  }

  public GetPersonsVerification getPerson(String personId) {
    return getPerson(personId, Collections.emptyMap());
  }

  private GetPersonsVerification getPerson(String personId, Map<String, Object> queryParams) {
    return new GetPersonsVerification(get(String.format(Endpoints.PERSON, personId), queryParams));
  }
}
