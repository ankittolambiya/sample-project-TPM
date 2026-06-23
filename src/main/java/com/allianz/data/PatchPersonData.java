package com.allianz.data;

import static com.allianz.constants.PartyValidationRule.VR_MAX_LENGTH;
import static com.allianz.constants.PartyValidationRule.VR_MIN_LENGTH;
import static com.allianz.constants.PatchPersonParameters.OP;
import static com.allianz.constants.PatchPersonParameters.PATH;
import static com.allianz.constants.PatchPersonParameters.VALUE;
import static com.allianz.constants.PatchPersonParameters.VALUE_TYPE;
import static com.allianz.constants.PersonModPatchPath.VAT_ID;
import static com.allianz.constants.PersonModPatchPath.VULNERABILITY;
import static com.allianz.constants.requestenums.PatchOperation.ADD;
import static com.allianz.constants.requestenums.PatchOperation.REMOVE;
import static com.allianz.constants.requestenums.PatchOperation.REPLACE;
import static com.allianz.utils.StringUtils.generateRandomString;

import com.allianz.constants.VulnerabilityType;
import com.allianz.model.VulnerabilityModel;
import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.utils.ListUtils;
import net.datafaker.Faker;
import org.testng.annotations.DataProvider;

public class PatchPersonData {
  private static final Faker FAKER = new Faker();
  public static final String NON_EXISTENT_PERSON_ID =
      "V20042AE5AF81DD9E51124AE8CB84C7C2E8F50ED8AD3D9B1BE379047B6D5090941D8BE092DCDD78D687E0C0A91926CA5C5";
  public static final String COMPANY_ID =
      "V238ED60C68A8FA354E2B7495661A349836C0BCBA4744743F9F5BE333E689207EC606D556C1EE74CBF9A355A22331DCBA3";

  public static JsonPatchRequestModel getValidVulnerabilityPatchRequestModel() {
    return new JsonPatchRequestModel(
        VULNERABILITY.getPath(),
        ListUtils.getRandomObject(VULNERABILITY.getAvailableOperations()),
        generateValidVulnerability());
  }

  public static JsonPatchRequestModel getValidVatIdPatchRequestModel() {
    return new JsonPatchRequestModel(
        VAT_ID.getPath(),
        ListUtils.getRandomObject(VAT_ID.getAvailableOperations()),
        generateRandomString(20));
  }

  public static JsonPatchRequestModel getAddVatIdPatchRequestModel() {
    return new JsonPatchRequestModel(VAT_ID.getPath(), ADD, generateRandomString(20));
  }

  public static JsonPatchRequestModel getReplaceVatIdPatchRequestModel() {
    return new JsonPatchRequestModel(VAT_ID.getPath(), REPLACE, generateRandomString(20));
  }

  @DataProvider
  public static Object[][] getModelsWithMissingRequiredParameter() {
    return new Object[][] {
      {
        new JsonPatchRequestModel(null, REPLACE, generateValidVulnerability()),
        String.format(PATH, 0)
      },
      {
        new JsonPatchRequestModel(VULNERABILITY.getPath(), null, generateValidVulnerability()),
        String.format(OP, 0)
      },
      {new JsonPatchRequestModel(VULNERABILITY.getPath(), ADD, null), String.format(VALUE, 0)},
      {new JsonPatchRequestModel(VULNERABILITY.getPath(), REPLACE, null), String.format(VALUE, 0)},
      {
        new JsonPatchRequestModel(
            VULNERABILITY.getPath(), REPLACE, new VulnerabilityModel(null, "1")),
        String.format(VALUE_TYPE, 0)
      },
    };
  }

  @DataProvider
  public static Object[][] getInvalidCommentLength() {
    return new Object[][] {
      {
        new JsonPatchRequestModel(
            VULNERABILITY.getPath(),
            ADD,
            new VulnerabilityModel(
                ListUtils.getRandomObject(VulnerabilityType.values()).name(), "")),
        String.format(VR_MIN_LENGTH, 1)
      },
      {
        new JsonPatchRequestModel(
            VULNERABILITY.getPath(),
            ADD,
            new VulnerabilityModel(
                ListUtils.getRandomObject(VulnerabilityType.values()).name(),
                generateRandomString(1601))),
        String.format(VR_MAX_LENGTH, 1600)
      },
    };
  }

  @DataProvider
  public static Object[][] getInvalidVatIdValueLength() {
    return new Object[][] {
      {new JsonPatchRequestModel(VAT_ID.getPath(), ADD, ""), String.format(VR_MIN_LENGTH, 1)},
      {
        new JsonPatchRequestModel(VAT_ID.getPath(), ADD, generateRandomString(21)),
        String.format(VR_MAX_LENGTH, 20)
      },
    };
  }

  @DataProvider
  public static Object[][] getIncorrectPathModels() {
    return new Object[][] {
      {
        new JsonPatchRequestModel(
            VULNERABILITY.getPath(), REMOVE, PatchPersonData.generateValidVulnerability())
      },
      {new JsonPatchRequestModel(VAT_ID.getPath(), REMOVE, generateRandomString(20))}
    };
  }

  public static VulnerabilityModel generateValidVulnerability() {

    return new VulnerabilityModel(
        ListUtils.getRandomObject(VulnerabilityType.values()).name(), FAKER.lorem().sentence());
  }
}
