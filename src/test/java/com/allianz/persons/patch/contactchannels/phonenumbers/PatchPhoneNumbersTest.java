package com.allianz.persons.patch.contactchannels.phonenumbers;

import static com.allianz.constants.ContractType.EXT;
import static com.allianz.constants.PersonIdType.INT;

import com.allianz.constants.ContractType;
import com.allianz.constants.PersonIdType;
import com.allianz.data.PatchPhoneNumbersData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.model.jsonpatch.JsonPatchReplaceRequestModel;
import com.allianz.model.responses.persons.PhoneNumber;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.requests.persons.PatchPersonPhoneNumbersRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PatchPhoneNumbersTest {
  private PhoneNumber phoneNumber;
  private final GetPersonsRequest apiGetPerson = new PartyMgmtApiProvider().getPersonsRequest();
  private final PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
  private PostPersonsVerification personResponse;
  private final PatchPersonPhoneNumbersRequest apiPhoneNumbers =
      new PartyMgmtApiProvider().getModifyPersonPhoneNumbersRequest();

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

    phoneNumber =
        apiGetPerson
            .getPerson(personResponse.getIntPersonId(), PersonIdType.INT.toString())
            .is200()
            .getResponseModel()
            .getPhoneNumbers()[0];
  }

  @Test(description = "Modify person's phone number by default personTypeId")
  public void modifyPersonByChangingPhoneNumberAllowedForAdvertisementParameterTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getPhoneNumbersAllowedFoAdvertisementPatchRequestModel(
            !phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(personResponse.getExtPersonId())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkPhoneNumbersAllowedForAdvertisement(
            personResponse.getExtPersonId(),
            PersonIdType.EXT,
            phoneNumber.getPhoneNumber(),
            !phoneNumber.isAllowedForAdvertisement());
  }

  @Test(description = "Modify person's phone number by EXT personTypeId")
  public void
      modifyPersonByChangingPhoneNumberAllowedForAdvertisementByExtPersonTypeIdParameterTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getPhoneNumbersAllowedFoAdvertisementPatchRequestModel(
            !phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(personResponse.getExtPersonId())
        .personIdType(EXT.toString())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkPhoneNumbersAllowedForAdvertisement(
            personResponse.getExtPersonId(),
            PersonIdType.EXT,
            phoneNumber.getPhoneNumber(),
            !phoneNumber.isAllowedForAdvertisement());
  }

  @Test(description = "Modify person's phone number by INT personTypeId")
  public void
      modifyPersonByChangingPhoneNumberAllowedForAdvertisementByIntPersonTypeIdParameterTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPhoneNumbersData.getPhoneNumbersAllowedFoAdvertisementPatchRequestModel(
            !phoneNumber.isAllowedForAdvertisement());

    apiPhoneNumbers
        .builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .contactChannelId(phoneNumber.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkPhoneNumbersAllowedForAdvertisement(
            personResponse.getIntPersonId(),
            PersonIdType.INT,
            phoneNumber.getPhoneNumber(),
            !phoneNumber.isAllowedForAdvertisement());
  }
}
