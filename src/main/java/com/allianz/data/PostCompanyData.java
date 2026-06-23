package com.allianz.data;

import static com.allianz.constants.PostCompanyParameters.ADDRESS_CITY;
import static com.allianz.constants.PostCompanyParameters.ADDRESS_COUNTRY_CODE;
import static com.allianz.constants.PostCompanyParameters.ADDRESS_DOOR_NUMBER;
import static com.allianz.constants.PostCompanyParameters.ADDRESS_POST_CODE;
import static com.allianz.constants.PostCompanyParameters.ADDRESS_STAIRWAY_NUMBER;
import static com.allianz.constants.PostCompanyParameters.ADDRESS_STREET;
import static com.allianz.constants.PostCompanyParameters.ADDRESS_STREET_NUMBER;
import static com.allianz.constants.PostCompanyParameters.EMAIL;
import static com.allianz.constants.PostCompanyParameters.EMAILS;
import static com.allianz.constants.PostCompanyParameters.EMAILS_ARRAY;
import static com.allianz.constants.PostCompanyParameters.LANGUAGE;
import static com.allianz.constants.PostCompanyParameters.NAME;
import static com.allianz.constants.PostCompanyParameters.PHONE_NUMBER;
import static com.allianz.constants.PostCompanyParameters.PHONE_NUMBERS;
import static com.allianz.constants.PostCompanyParameters.PHONE_NUMBERS_ARRAY;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.StringUtils.generateRandomStringOnlyDigits;

import com.allianz.model.AddressModel;
import com.allianz.model.CompanyRequestModel;
import com.allianz.model.common.Email;
import com.allianz.model.common.PhoneNumber;
import com.allianz.utils.ListUtils;
import com.allianz.utils.StringUtils;
import java.util.Iterator;
import java.util.List;
import net.datafaker.Faker;
import org.testng.annotations.DataProvider;

public class PostCompanyData {
  private static final Faker FAKER = new Faker();
  public static final String INT_CONTRACT = "OE394500213";
  public static final String INT_CONTRACT_MISMATCH_PATTERN = "OEI94500213";
  public static final String EXT_CONTRACT = "C_240117_180733";
  public static final String LONG_TERM_CONTRACT = "CISL202209260000001";
  public static final String OPEN_POLICY_CONTRACT = "3996";
  public static final List<String> SUPPORTED_ADDRESS_TYPE = List.of("PO", "AI");
  public static final List<String> COUNTRY_CODES = List.of("NL", "DE", "BE");
  public static final List<String> LANGUAGES = List.of("Bulgarian", "French", "Dutch", "English");
  public static final String NAME_ONLY_SYMBOLS = "-/.&+:()!@,*'ˆß ";

  public static List<PhoneNumber> getAllPossiblePhoneNumbers() {
    return List.of(
        new PhoneNumber('+' + StringUtils.generateRandomStringOnlyDigits(99), null),
        new PhoneNumber('+' + StringUtils.generateRandomStringOnlyDigits(1), "Landline"),
        new PhoneNumber('+' + StringUtils.generateRandomStringOnlyDigits(10), "Mobile"));
  }

  @DataProvider
  public static Iterator<String> getAddressType() {
    return SUPPORTED_ADDRESS_TYPE.iterator();
  }

  @DataProvider
  public static Iterator<String> getRequiredFields() {
    return List.of(
            NAME,
            String.format(ADDRESS_COUNTRY_CODE, 0),
            String.format(EMAIL, 0),
            String.format(PHONE_NUMBER, 0))
        .iterator();
  }

  @DataProvider
  public Object[][] getFieldsWithExceededLength() {
    return new Object[][] {
      {NAME, generateRandomString(71)},
      {String.format(ADDRESS_COUNTRY_CODE, 0), generateRandomString(3)},
      {String.format(ADDRESS_POST_CODE, 0), generateRandomString(11)},
      {String.format(ADDRESS_CITY, 0), generateRandomString(61)},
      {String.format(ADDRESS_STREET, 0), generateRandomString(80)},
      {String.format(ADDRESS_STREET_NUMBER, 0), generateRandomString(11)},
      {String.format(ADDRESS_STAIRWAY_NUMBER, 0), generateRandomString(11)},
      {String.format(ADDRESS_DOOR_NUMBER, 0), generateRandomString(11)},
      {String.format(EMAIL, 0), generateRandomString(89) + "@test.length"},
      {String.format(PHONE_NUMBER, 0), generateRandomStringOnlyDigits(101)},
      {LANGUAGE, generateRandomString(66)}
    };
  }

  @DataProvider
  public Object[][] getFieldsWithLessThanMinLength() {
    return new Object[][] {{LANGUAGE, generateRandomString(0)}};
  }

  public static CompanyRequestModel getRequestModelAllFields() {
    return CompanyRequestModel.builder()
        .name(FAKER.company().name())
        .language(ListUtils.getRandomObject(LANGUAGES))
        .addresses(new AddressModel[] {getRandomAddressAllFields()})
        .emails(new Email[] {getRandomEmail()})
        .phoneNumbers(new PhoneNumber[] {ListUtils.getRandomObject(getAllPossiblePhoneNumbers())})
        .build();
  }

  @DataProvider
  public Object[][] getCompanyArrayNullItemsFields() {
    return new Object[][] {
      {String.format(EMAILS_ARRAY, 0), EMAILS},
      {String.format(PHONE_NUMBERS_ARRAY, 0), PHONE_NUMBERS}
    };
  }

  public static CompanyRequestModel getRequestModelOnlyRequiredFields() {
    return CompanyRequestModel.builder()
        .name(FAKER.company().name())
        .addresses(
            new AddressModel[] {
              AddressModel.builder().countryCode(ListUtils.getRandomObject(COUNTRY_CODES)).build()
            })
        .build();
  }

  public static AddressModel getRandomAddressAllFields() {
    return AddressModel.builder()
        .addressType(ListUtils.getRandomObject(SUPPORTED_ADDRESS_TYPE))
        .countryCode(ListUtils.getRandomObject(COUNTRY_CODES))
        .postCode(FAKER.address().postcode())
        .city(FAKER.address().city())
        .street(FAKER.address().streetAddress())
        .streetNumber(FAKER.address().streetAddressNumber())
        .stairwayNumber(generateRandomStringOnlyDigits(1))
        .doorNumber(generateRandomStringOnlyDigits(3))
        .build();
  }

  public static Email getRandomEmail() {
    return new Email(FAKER.internet().emailAddress());
  }
}
