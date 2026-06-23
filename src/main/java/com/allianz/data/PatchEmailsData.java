package com.allianz.data;

import static com.allianz.constants.ContactChannelsPatchPath.ALLOWED_FOR_ADVERTISEMENT;
import static com.allianz.constants.PatchPaymentDataParameters.OP;
import static com.allianz.constants.PatchPaymentDataParameters.PATH;
import static com.allianz.constants.PatchPaymentDataParameters.VALUE;
import static com.allianz.constants.requestenums.PatchOperation.ADD;
import static com.allianz.constants.requestenums.PatchOperation.REMOVE;
import static com.allianz.constants.requestenums.PatchOperation.REPLACE;

import com.allianz.model.jsonpatch.JsonPatchReplaceRequestModel;
import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.utils.StringUtils;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import org.testng.annotations.DataProvider;

public class PatchEmailsData {
  public static final Integer MAX_ALLOWED_CONTACT_CHANNEL_ID_LENGTH = 254;
  public static final String NON_EXISTING_CONTACT_CHANNEL_ID =
      "V20042AE5AF81DD9E51124AE8CB84C7C2E8F50ED8AD3D9B1BE379047B6D5090941D8BE092DCDD78D687E0C0A91926CA5C5";
  public static final String INVALID_PATH = "/email";

  public static JsonPatchReplaceRequestModel getEmailsAllowedFoAdvertisementPatchRequestModel(
      boolean isCurrentState) {
    return new JsonPatchReplaceRequestModel(
        new JsonPatchReplaceRequestModel(
            ALLOWED_FOR_ADVERTISEMENT.getPath(), REPLACE, isCurrentState));
  }

  public static JsonPatchReplaceRequestModel getIncorrectPathModel(boolean isCurrentState) {
    return new JsonPatchReplaceRequestModel(
        new JsonPatchReplaceRequestModel(INVALID_PATH, REPLACE, isCurrentState));
  }

  @DataProvider
  public static Object[][] getModelsWithMissingRequiredParameter() {
    return new Object[][] {
      {new JsonPatchRequestModel(ALLOWED_FOR_ADVERTISEMENT.getPath(), REPLACE, null), VALUE},
      {new JsonPatchRequestModel(ALLOWED_FOR_ADVERTISEMENT.getPath(), null, false), OP},
      {new JsonPatchRequestModel(null, REPLACE, false), PATH}
    };
  }

  @DataProvider
  public static Iterator<JsonPatchRequestModel> getModelsWithUnsupportedPatchOp() {
    return List.of(
            new JsonPatchRequestModel(ALLOWED_FOR_ADVERTISEMENT.getPath(), ADD, false),
            new JsonPatchRequestModel(ALLOWED_FOR_ADVERTISEMENT.getPath(), REMOVE, true))
        .iterator();
  }

  @DataProvider
  public static Iterator<JsonPatchRequestModel> getModelsWithInvalidDataFormat() {
    return List.of(
            new JsonPatchRequestModel(ALLOWED_FOR_ADVERTISEMENT.getPath(), REPLACE, 123),
            new JsonPatchRequestModel(
                ALLOWED_FOR_ADVERTISEMENT.getPath(), REPLACE, StringUtils.generateRandomString(5)),
            new JsonPatchRequestModel(ALLOWED_FOR_ADVERTISEMENT.getPath(), REPLACE, ""),
            new JsonPatchRequestModel(
                ALLOWED_FOR_ADVERTISEMENT.getPath(),
                REPLACE,
                String.valueOf(new Random().nextBoolean())))
        .iterator();
  }
}
