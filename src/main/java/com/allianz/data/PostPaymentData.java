package com.allianz.data;

import static com.allianz.constants.PartyValidationRule.VR_MAX_LENGTH;
import static com.allianz.constants.PartyValidationRule.VR_MIN_LENGTH;
import static com.allianz.constants.PostPaymentDataRequestFields.IbanFields.BIC;
import static com.allianz.constants.PostPaymentDataRequestFields.IbanFields.IBAN;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.COUNTRY_CODE;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.LOCAL_ACCOUNT_NUMBER;
import static com.allianz.constants.PostPaymentDataRequestFields.LocalBankAccountFields.LOCAL_BANK_CODE;
import static com.allianz.constants.PostPaymentDataRequestFields.TYPE;
import static com.allianz.utils.DataUtils.buildEnvPath;
import static com.allianz.utils.StringUtils.generateRandomString;

import com.allianz.constants.PaymentCreationType;
import com.allianz.utils.JsonUtils;
import java.util.Iterator;
import java.util.List;
import org.testng.annotations.DataProvider;
import org.testng.internal.collections.Pair;

public class PostPaymentData {

  public static final String MISMATCH_COUNTRY_CODE_IBAN = "QQ1234567890987654321";
  public static final String COMPANY_ID =
      "V238ED60C68A8FA354E2B7495661A349836C0BCBA4744743F9F5BE333E689207EC606D556C1EE74CBF9A355A22331DCBA3";
  public static final String PERSON_ID =
      "V27242ACA6ABAD51182B49B79DCA339F6A77F5CFAD103DACBDB71998034CC3045CEEC274791DCE1634FC921B26A9974D99";
  public static final String NON_EXISTENT_PERSON_ID =
      "V27242ACA6ABAD51182B49B79DCA339F6A77F5CFAD103DACBDB71998034CC3045CEEC274791DCE1634FC921B0000000000";
  public static final Pair<String, String> PERSON_WITH_EXISTENT_IBAN =
      new Pair<>(
          "V2A25001C49656D319858736F85ED89DE246C31192045E0C1543BBCD42F6C8F82EF5F27C0D7C813B9BEE6649ABB4254CF8",
          "DE91100000000123456789");
  public static final Pair<String, String> COMPANY_WITH_EXISTENT_IBAN =
      new Pair<>(
          "V282ACE35AB5A9FAB9BB1D5AFCA4031F8B28BB776667D3239500D4011231926E94F6B29AA34AEAE54479A4D7C6D514BFD6",
          "NL40RABO4212215411");
  public static final Pair<String, String> PERSON_WITH_EXISTENT_BANK_ACCOUNT =
      new Pair<>(
          "V2D146AEC0880106A95E9699632BD611EA288C97E7A5E779BA2CBBBED73BFE0248ED0763E814269D7D6DFBDF0CA3212F54",
          "17-71173113");
  public static final Pair<String, String> COMPANY_WITH_EXISTENT_BANK_ACCOUNT =
      new Pair<>(
          "V2F0113ECA5274A35A8E8131918C6D4C5C9A44CECEF8101F209A7B19F5CDA3EC1FF035854A68BFE591983A574E55D0584F",
          "17-71173222");
  public static final Pair<String, String> PERSON_WITH_INVALID_IBAN_PROVIDED =
      new Pair<>(
          "V2A975AB56D9244A722B33603B2637081043DA8FA0F25550965125E9340B1F98BE7D9B7CA03ADD6EC34D7FD4750938A5D3",
          "GA2140021010032001890020126");
  public static final Pair<String, String> COMPANY_WITH_INVALID_IBAN_PROVIDED =
      new Pair<>(
          "V288FA383FC7A2C1BD5615A4B658F943F82F729D6A787CC593A6887D00993EE29C409DF8BFBF9E30D824ABE9A01EF6B973",
          "GA2140021010032001890020126");
  public static final Pair<String, String> IBAN_MISMATCH_BIC =
      new Pair<>("PS92PALS000000000400123456702", "MOLUNL22");
  public static final String IBAN_WHICH_REQUIRED_BIC = "QA54QNBA000000000000693123456";
  public static final List<String> LIST_OF_COUNTRIES = List.of("ES", "NL", "DE", "FR", "NO", "BE");
  private static final String CREATE_BANK_ACCOUNT_REQUEST_ALL_FIELDS_PATH =
      buildEnvPath("src/main/resources/data/paymentdata/CreateIBANRequestAllFields.json");
  private static final String CREATE_BANK_ACCOUNT_REQUEST_REQUIRED_FIELDS_PATH =
      buildEnvPath("src/main/resources/data/paymentdata/CreateIBANRequestRequiredFields.json");
  private static final String CREATE_LOCAL_BANK_ACCOUNT_REQUEST_ALL_FIELDS_PATH =
      buildEnvPath(
          "src/main/resources/data/paymentdata/CreateLocalBankAccountRequestAllFields.json");

  public static String getPaymentDataRequestBodyAllFields(PaymentCreationType paymentType) {
    if (paymentType.equals(PaymentCreationType.IBAN)) {
      return JsonUtils.extractFromFile(CREATE_BANK_ACCOUNT_REQUEST_ALL_FIELDS_PATH);
    } else if (paymentType.equals(PaymentCreationType.LOCAL_BANK_ACCOUNT)) {
      return JsonUtils.extractFromFile(CREATE_LOCAL_BANK_ACCOUNT_REQUEST_ALL_FIELDS_PATH);
    } else {
      throw new IllegalArgumentException(
          String.format("Request Body for Payment type: %s NOT found", paymentType));
    }
  }

  public static String getPaymentDataRequestBodyOnlyRequiredFields(
      PaymentCreationType paymentType) {
    if (paymentType.equals(PaymentCreationType.IBAN)) {
      return JsonUtils.extractFromFile(CREATE_BANK_ACCOUNT_REQUEST_REQUIRED_FIELDS_PATH);
    } else {
      throw new IllegalArgumentException(
          String.format("Request Body for Payment type: %s NOT found", paymentType));
    }
  }

  @DataProvider
  public Iterator<String> getDifferentCountriesIban() {
    return List.of(
            "AT212250042693558238",
            "DE37500105176636373839",
            "NL31RABO4461927814",
            "BE27957281464373")
        .iterator();
  }

  @DataProvider
  public Object[][] getParametersWithInvalidLengthByPaymentType() {
    return new Object[][] {
      {PaymentCreationType.IBAN, IBAN, generateRandomString(35), String.format(VR_MAX_LENGTH, 34)},
      {PaymentCreationType.IBAN, BIC, generateRandomString(7), String.format(VR_MIN_LENGTH, 8)},
      {PaymentCreationType.IBAN, BIC, generateRandomString(12), String.format(VR_MAX_LENGTH, 11)},
      {
        PaymentCreationType.LOCAL_BANK_ACCOUNT,
        LOCAL_ACCOUNT_NUMBER,
        generateRandomString(39),
        String.format(VR_MAX_LENGTH, 38)
      },
      {
        PaymentCreationType.LOCAL_BANK_ACCOUNT,
        LOCAL_BANK_CODE,
        generateRandomString(12),
        String.format(VR_MAX_LENGTH, 11)
      },
      {
        PaymentCreationType.LOCAL_BANK_ACCOUNT,
        COUNTRY_CODE,
        generateRandomString(3),
        String.format(VR_MAX_LENGTH, 2)
      }
    };
  }

  @DataProvider
  public Object[][] getRequiredParametersByPaymentType() {
    return new Object[][] {
      {PaymentCreationType.IBAN, TYPE},
      {PaymentCreationType.IBAN, IBAN},
      {PaymentCreationType.LOCAL_BANK_ACCOUNT, TYPE},
      {PaymentCreationType.LOCAL_BANK_ACCOUNT, LOCAL_ACCOUNT_NUMBER},
      {PaymentCreationType.LOCAL_BANK_ACCOUNT, LOCAL_BANK_CODE},
      {PaymentCreationType.LOCAL_BANK_ACCOUNT, COUNTRY_CODE}
    };
  }
}
