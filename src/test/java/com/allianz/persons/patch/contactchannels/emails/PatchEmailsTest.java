package com.allianz.persons.patch.contactchannels.emails;

import static com.allianz.constants.ContractType.EXT;
import static com.allianz.constants.PersonIdType.INT;

import com.allianz.constants.ContractType;
import com.allianz.constants.PersonIdType;
import com.allianz.data.PatchEmailsData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.model.jsonpatch.JsonPatchReplaceRequestModel;
import com.allianz.model.responses.persons.Email;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.requests.persons.PatchPersonEmailRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PatchEmailsTest {
  private Email email;
  private final GetPersonsRequest apiGetPerson = new PartyMgmtApiProvider().getPersonsRequest();
  private final PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
  private PostPersonsVerification personResponse;
  private final PatchPersonEmailRequest apiEmail =
      new PartyMgmtApiProvider().getModifyPersonEmailRequest();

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

    email =
        apiGetPerson
            .getPerson(personResponse.getIntPersonId(), PersonIdType.INT.toString())
            .is200()
            .getResponseModel()
            .getEmails()[0];
  }

  @Test(description = "Modify person's email by default personTypeId")
  public void
      modifyPersonByChangingEmailsAllowedForAdvertisementParameterByDefaultPersonTypeIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchEmailsData.getEmailsAllowedFoAdvertisementPatchRequestModel(
            !email.isAllowedForAdvertisement());

    apiEmail
        .builder()
        .personId(personResponse.getExtPersonId())
        .contactChannelId(email.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkEmailAllowedForAdvertisement(
            personResponse.getExtPersonId(),
            PersonIdType.EXT,
            email.getEmail(),
            !email.isAllowedForAdvertisement());
  }

  @Test(description = "Modify person's email by EXT personTypeId")
  public void modifyPersonByChangingEmailsAllowedForAdvertisementParameterByExtPersonTypeIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchEmailsData.getEmailsAllowedFoAdvertisementPatchRequestModel(
            !email.isAllowedForAdvertisement());

    apiEmail
        .builder()
        .personId(personResponse.getExtPersonId())
        .personIdType(EXT.toString())
        .contactChannelId(email.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkEmailAllowedForAdvertisement(
            personResponse.getExtPersonId(),
            PersonIdType.EXT,
            email.getEmail(),
            !email.isAllowedForAdvertisement());
  }

  @Test(description = "Modify person's email by INT personTypeId")
  public void modifyPersonByChangingEmailsAllowedForAdvertisementParameterByIntPersonTypeIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchEmailsData.getEmailsAllowedFoAdvertisementPatchRequestModel(
            !email.isAllowedForAdvertisement());

    apiEmail
        .builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .contactChannelId(email.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkEmailAllowedForAdvertisement(
            personResponse.getIntPersonId(),
            PersonIdType.INT,
            email.getEmail(),
            !email.isAllowedForAdvertisement());
  }
}
