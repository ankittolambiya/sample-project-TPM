package com.allianz.persons.patch.contactchannels.post;

import static com.allianz.constants.ContractType.EXT;
import static com.allianz.constants.PersonIdType.INT;

import com.allianz.constants.ContractType;
import com.allianz.constants.PersonIdType;
import com.allianz.data.PatchPostData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.model.jsonpatch.JsonPatchReplaceRequestModel;
import com.allianz.model.responses.persons.Post;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.requests.persons.PatchPersonPostRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PatchPostTest {
  private Post post;
  private final GetPersonsRequest apiGetPerson = new PartyMgmtApiProvider().getPersonsRequest();
  private final PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
  private final PatchPersonPostRequest apiPost =
      new PartyMgmtApiProvider().getModifyPersonPostRequest();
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

    post =
        apiGetPerson
            .getPerson(personResponse.getIntPersonId(), PersonIdType.INT.toString())
            .is200()
            .getResponseModel()
            .getPost()[0];
  }

  @Test(description = "Modify person's post by default personTypeId")
  public void modifyPostAllowedForAdvertisementParameterTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPostData.getAllowedFoAdvertisementPatchRequestModel(!post.isAllowedForAdvertisement());

    apiPost
        .builder()
        .personId(personResponse.getExtPersonId())
        .contactChannelId(post.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkPostAllowedForAdvertisement(
            personResponse.getExtPersonId(), PersonIdType.EXT, !post.isAllowedForAdvertisement());
  }

  @Test(description = "Modify person's post by EXT personTypeId")
  public void modifyPostAllowedForAdvertisementByExtPersonTypeIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPostData.getAllowedFoAdvertisementPatchRequestModel(!post.isAllowedForAdvertisement());

    apiPost
        .builder()
        .personId(personResponse.getExtPersonId())
        .personIdType(EXT.toString())
        .contactChannelId(post.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkPostAllowedForAdvertisement(
            personResponse.getExtPersonId(), PersonIdType.EXT, !post.isAllowedForAdvertisement());
  }

  @Test(description = "Modify person's post by INT personTypeId")
  public void modifyPostAllowedForAdvertisementByIntPersonTypeIdTest() {
    JsonPatchReplaceRequestModel patchOperation =
        PatchPostData.getAllowedFoAdvertisementPatchRequestModel(!post.isAllowedForAdvertisement());

    apiPost
        .builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .contactChannelId(post.getContactChannelId())
        .addPatchOperation(patchOperation)
        .performRequest()
        .is204NoBody()
        .checkPostAllowedForAdvertisement(
            personResponse.getIntPersonId(), PersonIdType.INT, !post.isAllowedForAdvertisement());
  }
}
