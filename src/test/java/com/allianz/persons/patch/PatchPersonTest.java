package com.allianz.persons.patch;

import static com.allianz.constants.PersonIdType.EXT;
import static com.allianz.constants.PersonIdType.INT;
import static com.allianz.constants.PersonModPatchPath.VULNERABILITY;
import static com.allianz.constants.requestenums.PatchOperation.REPLACE;
import static com.allianz.data.PatchPersonData.generateValidVulnerability;
import static com.allianz.utils.StringUtils.generateRandomString;

import com.allianz.constants.ContractType;
import com.allianz.data.PatchPersonData;
import com.allianz.data.PostPersonData;
import com.allianz.model.PersonRequestModel;
import com.allianz.model.VulnerabilityModel;
import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.PatchPersonRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.persons.PostPersonsVerification;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PatchPersonTest {

  private final PatchPersonRequest api = new PartyMgmtApiProvider().getModifyPersonRequest();
  private final PostPersonsRequest apiPerson = new PartyMgmtApiProvider().getCreatePersonsRequest();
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
  }

  @Test(description = "Modify person by INT personId type")
  public void modifyByIntPersonIdTest() {
    JsonPatchRequestModel model = PatchPersonData.getValidVulnerabilityPatchRequestModel();
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody()
        .checkVulnerabilityChangesApplied(
            personResponse.getIntPersonId(), (VulnerabilityModel) model.value);
  }

  @Test(description = "Modify person by EXT personId type")
  public void modifyByExtPersonIdTest() {
    JsonPatchRequestModel model = PatchPersonData.getValidVulnerabilityPatchRequestModel();
    api.builder()
        .personId(personResponse.getExtPersonId())
        .personIdType(EXT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody()
        .checkVulnerabilityChangesApplied(
            personResponse.getIntPersonId(), (VulnerabilityModel) model.value);
  }

  @Test(description = "Modify person by default personId type")
  public void modifyByDefaultPersonIdTypeTest() {
    JsonPatchRequestModel model = PatchPersonData.getValidVulnerabilityPatchRequestModel();
    api.builder()
        .personId(personResponse.getExtPersonId())
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody()
        .checkVulnerabilityChangesApplied(
            personResponse.getIntPersonId(), (VulnerabilityModel) model.value);
  }

  @Test(description = "Modify person when comment has max length (1600 chars)")
  public void modifyPersonWithCommentMaxLengthTest() {
    JsonPatchRequestModel model =
        new JsonPatchRequestModel(
            VULNERABILITY.getPath(),
            REPLACE,
            generateValidVulnerability().withComment(generateRandomString(1600)));
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody()
        .checkVulnerabilityChangesApplied(
            personResponse.getIntPersonId(), (VulnerabilityModel) model.value);
  }

  @Test(description = "Modify person when vulnerability existent on a person")
  public void modifyPersonWhenItHasVulnerabilityTest() {
    JsonPatchRequestModel model = PatchPersonData.getValidVulnerabilityPatchRequestModel();
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody()
        .checkVulnerabilityChangesApplied(
            personResponse.getIntPersonId(), (VulnerabilityModel) model.value);

    model = PatchPersonData.getValidVulnerabilityPatchRequestModel();
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody()
        .checkVulnerabilityChangesApplied(
            personResponse.getIntPersonId(), (VulnerabilityModel) model.value);
  }

  @Test(description = "Modify person by adding vatId when it's not existing on person")
  public void modifyPersonByAddingVatIdTest() {
    JsonPatchRequestModel model = PatchPersonData.getAddVatIdPatchRequestModel();
    api.builder()
        .personId(personResponse.getIntPersonId())
        .personIdType(INT.toString())
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody()
        .checkVatIdChangesApplied(personResponse.getIntPersonId(), (String) model.value);
  }

  @Test(description = "Modify person by adding vatId when it's already existing")
  public void modifyPersonByReplaceVatIdTest() {
    JsonPatchRequestModel addModel = PatchPersonData.getAddVatIdPatchRequestModel();
    api.builder()
        .personId(personResponse.getExtPersonId())
        .personIdType(EXT.toString())
        .addPatchOperation(addModel)
        .performRequest()
        .is204NoBody()
        .checkVatIdChangesApplied(personResponse.getIntPersonId(), (String) addModel.value);

    JsonPatchRequestModel replaceModel = PatchPersonData.getReplaceVatIdPatchRequestModel();
    api.builder()
        .personId(personResponse.getExtPersonId())
        .personIdType(EXT.toString())
        .addPatchOperation(replaceModel)
        .performRequest()
        .is204NoBody()
        .checkVatIdChangesApplied(personResponse.getIntPersonId(), (String) replaceModel.value);
  }

  @Test(description = "Modify person by adding more than one patch ops in the request")
  public void modifyPersonByAddingMoreThanOnePatchOpsTest() {
    JsonPatchRequestModel vulnerabilityModel =
        PatchPersonData.getValidVulnerabilityPatchRequestModel();
    JsonPatchRequestModel vatIdModel = PatchPersonData.getValidVatIdPatchRequestModel();
    api.builder()
        .personId(personResponse.getExtPersonId())
        .addPatchOperation(vulnerabilityModel)
        .addPatchOperation(vatIdModel)
        .performRequest()
        .is204NoBody()
        .checkVulnerabilityChangesApplied(
            personResponse.getIntPersonId(), (VulnerabilityModel) vulnerabilityModel.value)
        .checkVatIdChangesApplied(personResponse.getIntPersonId(), (String) vatIdModel.value);
  }
}
