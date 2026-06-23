package com.allianz.persons.patch.contactchannels.sms;

import static com.allianz.constants.ContractType.EXT;
import static com.allianz.constants.PersonIdType.INT;

import com.allianz.constants.ContractType;
import com.allianz.constants.PersonIdType;
import com.allianz.data.PatchSmsData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.model.jsonpatch.JsonPatchReplaceRequestModel;
import com.allianz.model.responses.persons.Sms;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.requests.persons.PatchPersonSmsRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PatchSmsTest {
  private Sms sms;
  private final GetPersonsRequest apiGetPerson = new PartyMgmtApiProvider().getPersonsRequest();
  private final PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
  private final PatchPersonSmsRequest apiSms =
      new PartyMgmtApiProvider().getModifyPersonSmsRequest();
  private PostPersonsVerification personResponse;

  @BeforeMethod
  public void createPersonInTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelPRAddress();
    personResponse =
        apiPerson
            .builder()
            .contractNumber(PostPersonData.INT_CONTRACT)
            .contractNumberType(ContractType.INT.toString())
            .body(JsonUtils.serialize(requestModel))
            .performRequest()
            .is201WithSuccessScheme();

    sms =
        apiGetPerson
            .getPerson(personResponse.getIntPersonId(), PersonIdType.INT.toString())
            .is200()
            .getResponseModel()
            .getSms()[0];
  }

  @Test(description = "Modify person's sms by default personTypeId")
  public void modifyPersonByChangingSMSAllowedForAdvertisementParameterTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchSmsData.getSmsAllowedFoAdvertisementPatchRequestModel(
            !sms.isAllowedForAdvertisement());

    apiSms
        .builder()
        .personId(personResponse.getExtPersonId())
        .contactChannelId(sms.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkSmsAllowedForAdvertisement(
            personResponse.getExtPersonId(),
            PersonIdType.EXT,
            sms.getPhoneNumber(),
            !sms.isAllowedForAdvertisement());
  }

  @Test(description = "Modify person's sms by EXT personTypeId")
  public void modifyPersonByChangingSMSAllowedForAdvertisementByExtPersonTypeIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchSmsData.getSmsAllowedFoAdvertisementPatchRequestModel(
            !sms.isAllowedForAdvertisement());

    apiSms
        .builder()
        .personId(personResponse.getExtPersonId())
        .personIdType(EXT.toString())
        .contactChannelId(sms.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkSmsAllowedForAdvertisement(
            personResponse.getExtPersonId(),
            PersonIdType.EXT,
            sms.getPhoneNumber(),
            !sms.isAllowedForAdvertisement());
  }

  @Test(description = "Modify person's sms by INT personTypeId")
  public void modifyPersonByChangingSMSAllowedForAdvertisementByIntPersonTypeIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchSmsData.getSmsAllowedFoAdvertisementPatchRequestModel(
            !sms.isAllowedForAdvertisement());

    apiSms
        .builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .contactChannelId(sms.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkSmsAllowedForAdvertisement(
            personResponse.getIntPersonId(),
            PersonIdType.INT,
            sms.getPhoneNumber(),
            !sms.isAllowedForAdvertisement());
  }
}
