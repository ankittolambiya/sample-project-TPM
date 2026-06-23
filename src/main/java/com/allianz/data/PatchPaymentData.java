package com.allianz.data;

import static com.allianz.constants.PatchPaymentDataParameters.OP;
import static com.allianz.constants.PatchPaymentDataParameters.PATH;
import static com.allianz.constants.PatchPaymentDataParameters.VALUE;
import static com.allianz.constants.requestenums.PatchOperation.ADD;
import static com.allianz.constants.requestenums.PatchOperation.REMOVE;
import static com.allianz.constants.requestenums.PatchOperation.REPLACE;

import com.allianz.constants.PaymentCreationType;
import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.utils.StringUtils;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;
import org.testng.internal.collections.Pair;

public class PatchPaymentData {

  public static final String AVAILABLE_PATH = "/disbursement";
  public static final String NON_EXISTENT_PERSON_ID =
      "V20042AE5AF81DD9E51124AE8CB84C7C2E8F50ED8AD3D9B1BE379047B6D5090941D8BE092DCDD78D687E0C0A91926CA5C5";
  public static final String COMPANY_ID =
      "V238ED60C68A8FA354E2B7495661A349836C0BCBA4744743F9F5BE333E689207EC606D556C1EE74CBF9A355A22331DCBA3";
  public static final Pair<String, String> PERSON_WITH_UNSUPPORTED_PAYMENT_METHOD =
      new Pair<>(
          "V2A25001C49656D319858736F85ED89DE246C31192045E0C1543BBCD42F6C8F82EF5F27C0D7C813B9BEE6649ABB4254CF8",
          "V23B12B41BB5BABC5AF2A33E35C25B7EAE46C31192045E0C1543BBCD42F6C8F82EF5F27C0D7C813B9BEE6649ABB4254CF8");

  public static JsonPatchRequestModel getValidPatchRequestModel() {
    return new JsonPatchRequestModel(AVAILABLE_PATH, REPLACE, new Random().nextBoolean());
  }

  @DataProvider
  public static Iterator<PaymentCreationType> getPaymentMethodInTest(ITestContext context) {
    return Arrays.asList(PaymentCreationType.values()).iterator();
  }

  @DataProvider
  public static Object[][] getModelsWithMissingRequiredParameter() {
    return new Object[][] {
      {new JsonPatchRequestModel(AVAILABLE_PATH, REPLACE, null), VALUE},
      {new JsonPatchRequestModel(AVAILABLE_PATH, null, false), OP},
      {new JsonPatchRequestModel(null, REPLACE, false), PATH}
    };
  }

  @DataProvider
  public static Iterator<JsonPatchRequestModel> getModelsWithUnsupportedPatchOp() {
    return List.of(
            new JsonPatchRequestModel(AVAILABLE_PATH, ADD, false),
            new JsonPatchRequestModel(AVAILABLE_PATH, REMOVE, true))
        .iterator();
  }

  @DataProvider
  public static Iterator<JsonPatchRequestModel> getModelsWithUnsupportedPath() {
    return List.of(
            new JsonPatchRequestModel("/iban", REPLACE, "NO8330001234567"),
            new JsonPatchRequestModel("/bic", REPLACE, "NORWNOK1XXX"),
            new JsonPatchRequestModel("/localAccountNumber", REPLACE, "1234567890123456789"),
            new JsonPatchRequestModel("/localBankCode", REPLACE, "V-13579"),
            new JsonPatchRequestModel("/countryCode", REPLACE, "DE"))
        .iterator();
  }

  @DataProvider
  public static Iterator<JsonPatchRequestModel> getModelsWithInvalidDataFormat() {
    return List.of(
            new JsonPatchRequestModel(AVAILABLE_PATH, REPLACE, 123),
            new JsonPatchRequestModel(AVAILABLE_PATH, REPLACE, StringUtils.generateRandomString(5)),
            new JsonPatchRequestModel(AVAILABLE_PATH, REPLACE, ""),
            new JsonPatchRequestModel(
                AVAILABLE_PATH, REPLACE, String.valueOf(new Random().nextBoolean())))
        .iterator();
  }
}
