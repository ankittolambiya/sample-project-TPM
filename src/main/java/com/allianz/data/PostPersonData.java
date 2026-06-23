package com.allianz.data;

import static com.allianz.constants.PostPersonsParameters.ADDRESSES;
import static com.allianz.constants.PostPersonsParameters.ADDRESS_CITY;
import static com.allianz.constants.PostPersonsParameters.ADDRESS_COUNTRY_CODE;
import static com.allianz.constants.PostPersonsParameters.ADDRESS_DOOR_NUMBER;
import static com.allianz.constants.PostPersonsParameters.ADDRESS_POST_CODE;
import static com.allianz.constants.PostPersonsParameters.ADDRESS_STAIRWAY_NUMBER;
import static com.allianz.constants.PostPersonsParameters.ADDRESS_STREET;
import static com.allianz.constants.PostPersonsParameters.ADDRESS_STREET_NUMBER;
import static com.allianz.constants.PostPersonsParameters.BENEFICIARY_SYNCHRONIZATION_BENEFICIARY_NUMBER;
import static com.allianz.constants.PostPersonsParameters.BENEFICIARY_SYNCHRONIZATION_BP_CONTRACT_NUMBER;
import static com.allianz.constants.PostPersonsParameters.BENEFICIARY_SYNCHRONIZATION_IS_PERSON_CONTRACT_HOLDER;
import static com.allianz.constants.PostPersonsParameters.DATA_CONSENT_AGREEMENTS;
import static com.allianz.constants.PostPersonsParameters.DATA_CONSENT_AGREEMENTS_ARRAY;
import static com.allianz.constants.PostPersonsParameters.DATA_CONSENT_AGREEMENTS_COMMENT;
import static com.allianz.constants.PostPersonsParameters.DATA_CONSENT_AGREEMENTS_TYPE;
import static com.allianz.constants.PostPersonsParameters.DEGREE;
import static com.allianz.constants.PostPersonsParameters.EMAIL;
import static com.allianz.constants.PostPersonsParameters.EMAILS;
import static com.allianz.constants.PostPersonsParameters.EMAILS_ARRAY;
import static com.allianz.constants.PostPersonsParameters.EMAIL_ADV;
import static com.allianz.constants.PostPersonsParameters.EXT_PERSON_ID;
import static com.allianz.constants.PostPersonsParameters.FIRST_NAME;
import static com.allianz.constants.PostPersonsParameters.GENDER;
import static com.allianz.constants.PostPersonsParameters.LANGUAGE;
import static com.allianz.constants.PostPersonsParameters.LAST_NAME;
import static com.allianz.constants.PostPersonsParameters.MAIDEN_NAME;
import static com.allianz.constants.PostPersonsParameters.PERSONAL_TITLE;
import static com.allianz.constants.PostPersonsParameters.PHONE_NUMBER;
import static com.allianz.constants.PostPersonsParameters.PHONE_NUMBERS;
import static com.allianz.constants.PostPersonsParameters.PHONE_NUMBERS_ARRAY;
import static com.allianz.constants.PostPersonsParameters.PHONE_NUMBER_ADV;
import static com.allianz.constants.PostPersonsParameters.POST_ADV;
import static com.allianz.constants.PostPersonsParameters.SMS;
import static com.allianz.constants.PostPersonsParameters.SMS_ADV;
import static com.allianz.constants.PostPersonsParameters.SMS_ARRAY;
import static com.allianz.constants.PostPersonsParameters.SMS_PHONE_NUMBER;
import static com.allianz.constants.PostPersonsParameters.VULNERABILITY_COMMENT;
import static com.allianz.constants.PostPersonsParameters.VULNERABILITY_TYPE;
import static com.allianz.utils.ListUtils.getRandomObject;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.StringUtils.generateRandomStringOnlyDigits;

import com.allianz.constants.DataConsentAgreementsType;
import com.allianz.constants.VulnerabilityType;
import com.allianz.constants.requestenums.Genders;
import com.allianz.model.*;
import com.allianz.utils.StringUtils;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import org.testng.annotations.DataProvider;

public class PostPersonData {

  private static final Faker FAKER = new Faker();
  public static final String INT_CONTRACT = "OE394500213";
  public static final String INT_CONTRACT_MISMATCH_PATTERN = "OEI94500213";
  public static final String EXT_CONTRACT = "C_240117_180733";
  public static final String LONG_TERM_CONTRACT = "CISL202209260000001";
  public static final String OPEN_POLICY_CONTRACT = "3996";
  public static final String BP_CONTRACT_NUMBER = "SANJZHSX6HXQK2L";
  public static final String ALREADY_CONNECTED_BENEFICIARY = "824ab9f8-2ce4-4c5d-aa3e-53c6287849ec";
  public static final String ADDRESS_TYPE_PR = "PR";
  public static final String ADDRESS_TYPE_SR = "SR";
  public static final List<String> SUPPORTED_ADDRESS_TYPE =
      List.of(ADDRESS_TYPE_PR, ADDRESS_TYPE_SR);

  private static final List<String> COUNTRY_CODES = List.of("NL", "DE", "BE");
  public static final List<String> PERSONAL_TITLES =
      List.of("Mr.", "Prof.", "Mrs.", "Mister", "Doctor");
  public static final List<String> DEGREES =
      List.of("Ak. soch", "DDr.", "Dipl.-Dolm.", "Dipl.-Ing.", "Dipl.-Phys.");
  public static final List<String> LANGUAGES = List.of("Bulgarian", "French", "Dutch", "English");
  public static final String DEFAULT_LANGUAGE = "English";
  public static final String DEFAULT_ADDRESS_TYPE = ADDRESS_TYPE_PR;

  public static List<PhoneNumber> getAllPossiblePhoneNumbers() {
    return List.of(
        new PhoneNumber(
            "+49" + StringUtils.generateRandomStringOnlyDigits(97),
            null,
            new Random().nextBoolean()),
        new PhoneNumber(
            "+32" + StringUtils.generateRandomStringOnlyDigits(1),
            "Landline",
            new Random().nextBoolean()),
        new PhoneNumber(
            "+31" + StringUtils.generateRandomStringOnlyDigits(10),
            "Mobile",
            new Random().nextBoolean()));
  }

  @DataProvider
  public static Iterator<String> getGenders() {
    return Arrays.stream(Genders.values())
        .map(Genders::getBfiName)
        .collect(Collectors.toList())
        .iterator();
  }

  @DataProvider
  public static Iterator<String> getAddressType() {
    return SUPPORTED_ADDRESS_TYPE.iterator();
  }

  @DataProvider
  public static Iterator<String> getRequiredFields() {
    return List.of(
            FIRST_NAME,
            LAST_NAME,
            GENDER,
            ADDRESSES,
            VULNERABILITY_TYPE,
            BENEFICIARY_SYNCHRONIZATION_IS_PERSON_CONTRACT_HOLDER,
            BENEFICIARY_SYNCHRONIZATION_BP_CONTRACT_NUMBER,
            String.format(ADDRESS_COUNTRY_CODE, 0),
            String.format(EMAIL, 0),
            String.format(PHONE_NUMBER, 0),
            String.format(SMS_PHONE_NUMBER, 0),
            String.format(DATA_CONSENT_AGREEMENTS_TYPE, 0))
        .iterator();
  }

  @DataProvider
  public static Iterator<String> getOnlyStringRequiredFields() {
    return List.of(
            FIRST_NAME,
            LAST_NAME,
            GENDER,
            String.format(ADDRESS_COUNTRY_CODE, 0),
            String.format(EMAIL, 0),
            String.format(PHONE_NUMBER, 0),
            String.format(SMS_PHONE_NUMBER, 0))
        .iterator();
  }

  @DataProvider
  public Object[][] getFieldsWithExceededLength() {
    return new Object[][] {
      {FIRST_NAME, generateRandomString(66)},
      {LAST_NAME, generateRandomString(129)},
      {MAIDEN_NAME, generateRandomString(129)},
      {LANGUAGE, generateRandomString(66)},
      {String.format(ADDRESS_COUNTRY_CODE, 0), generateRandomString(3)},
      {String.format(ADDRESS_POST_CODE, 0), generateRandomString(11)},
      {String.format(ADDRESS_CITY, 0), generateRandomString(61)},
      {String.format(ADDRESS_STREET, 0), generateRandomString(80)},
      {String.format(ADDRESS_STREET_NUMBER, 0), generateRandomString(11)},
      {String.format(ADDRESS_STAIRWAY_NUMBER, 0), generateRandomString(11)},
      {String.format(ADDRESS_DOOR_NUMBER, 0), generateRandomString(11)},
      {EXT_PERSON_ID, generateRandomString(129)},
      {String.format(EMAIL, 0), StringUtils.generateRandomString(92) + "@test.com"},
      {String.format(PHONE_NUMBER, 0), generateRandomStringOnlyDigits(101)},
      {String.format(SMS_PHONE_NUMBER, 0), generateRandomStringOnlyDigits(101)},
      {String.format(DATA_CONSENT_AGREEMENTS_COMMENT, 0), generateRandomString(256)},
      {VULNERABILITY_COMMENT, generateRandomString(1601)},
      {String.format(DATA_CONSENT_AGREEMENTS_TYPE, 0), generateRandomString(3)}
    };
  }

  @DataProvider
  public Object[][] getPersonArrayNullItemsFields() {
    return new Object[][] {
      {String.format(EMAILS_ARRAY, 0), EMAILS},
      {String.format(PHONE_NUMBERS_ARRAY, 0), PHONE_NUMBERS},
      {String.format(SMS_ARRAY, 0), SMS},
      {String.format(DATA_CONSENT_AGREEMENTS_ARRAY, 0), DATA_CONSENT_AGREEMENTS}
    };
  }

  @DataProvider
  public static Iterator<String> getFieldsWithUnderMinLength() {
    return List.of(
            String.format(DATA_CONSENT_AGREEMENTS_COMMENT, 0),
            VULNERABILITY_COMMENT,
            LANGUAGE,
            PERSONAL_TITLE,
            DEGREE,
            BENEFICIARY_SYNCHRONIZATION_BP_CONTRACT_NUMBER,
            BENEFICIARY_SYNCHRONIZATION_BENEFICIARY_NUMBER,
            String.format(DATA_CONSENT_AGREEMENTS_TYPE, 0))
        .iterator();
  }

  @DataProvider
  public static Iterator<String> getMismatchDataListValues() {
    return List.of(PERSONAL_TITLE, LANGUAGE, DEGREE, String.format(DATA_CONSENT_AGREEMENTS_TYPE, 0))
        .iterator();
  }

  @DataProvider
  public Iterator<String> getInvalidExtPersonId() {
    return List.of("", "   ").iterator();
  }

  @DataProvider
  public Iterator<String> getPhoneNumberFields() {
    return List.of(String.format(PHONE_NUMBER, 0), String.format(SMS_PHONE_NUMBER, 0)).iterator();
  }

  public static PersonRequestModel getRequestModelPRAddress() {
    return getRequestModelAllFields()
        .withAddresses(
            new AddressModel[] {
              getRandomAddressAllFields().withAddressType(PostPersonData.ADDRESS_TYPE_PR)
            });
  }

  public static PersonRequestModel getRequestModelAllFields() {
    return PersonRequestModel.builder()
        .firstName(FAKER.name().firstName())
        .maidenName(FAKER.name().firstName())
        .lastName(FAKER.name().lastName())
        .birthDate(FAKER.date().birthday("yyyy-MM-dd"))
        .genderIdentity(getRandomObject(Arrays.asList(Genders.values())).getBfiName())
        .language(getRandomObject(LANGUAGES))
        .degree(getRandomObject(DEGREES))
        .personalTitle(getRandomObject(PERSONAL_TITLES))
        .addresses(new AddressModel[] {getRandomAddressAllFields()})
        .emails(new Email[] {getRandomEmailMaxLength()})
        .phoneNumbers(new PhoneNumber[] {getRandomObject(getAllPossiblePhoneNumbers())})
        .sms(new Sms[] {getRandomSms()})
        .post(new Post[] {getRandomPost()})
        .extPersonId(generateRandomString(128))
        .dataConsentAgreements(new DataConsentAgreements[] {getRandomDataConsentAgreements()})
        .vulnerability(getRandomVulnerability())
        .build();
  }

  public static PersonRequestModel getRequestModelAllFieldsBeneficiarySynchronization() {
    return getRequestModelAllFields()
        .withBeneficiarySynchronization(buildBeneficiarySynchronization());
  }

  public static PersonRequestModel getRequestModelOnlyRequiredFields() {
    return PersonRequestModel.builder()
        .firstName(FAKER.name().firstName())
        .lastName(FAKER.name().lastName())
        .genderIdentity(getRandomObject(Arrays.asList(Genders.values())).getBfiName())
        .addresses(
            new AddressModel[] {
              AddressModel.builder().countryCode(getRandomObject(COUNTRY_CODES)).build()
            })
        .build();
  }

  public static AddressModel getRandomAddressAllFields() {
    String countryCode = getRandomObject(COUNTRY_CODES);
    boolean fillStairwayNumberAndDoorNumber = "NL".equals(countryCode) || "BE".equals(countryCode);

    return AddressModel.builder()
        .addressType(getRandomObject(SUPPORTED_ADDRESS_TYPE))
        .countryCode(countryCode)
        .postCode(FAKER.address().postcode())
        .city(FAKER.address().city())
        .street(FAKER.address().streetName())
        .streetNumber(FAKER.address().streetAddressNumber())
        .stairwayNumber(fillStairwayNumberAndDoorNumber ? generateRandomStringOnlyDigits(1) : null)
        .doorNumber(fillStairwayNumberAndDoorNumber ? generateRandomStringOnlyDigits(2) : null)
        .build();
  }

  public static Email getRandomEmailMaxLength() {
    return new Email(FAKER.internet().emailAddress(), new Random().nextBoolean());
  }

  public static Sms getRandomSms() {
    return new Sms("+49" + generateRandomStringOnlyDigits(97), new Random().nextBoolean());
  }

  public static Post getRandomPost() {
    return new Post(new Random().nextBoolean());
  }

  public static Email getRandomEmailOnlyRequiredFields() {
    return new Email(FAKER.internet().emailAddress());
  }

  public static Sms getRandomSmsOnlyRequiredFields() {
    return new Sms("+49" + generateRandomStringOnlyDigits(97));
  }

  public static PhoneNumber getRandomPhoneNumberOnlyRequiredFields() {
    return new PhoneNumber("+49" + generateRandomStringOnlyDigits(97));
  }

  public static DataConsentAgreements getRandomDataConsentAgreements() {
    return DataConsentAgreements.builder()
        .type(getRandomObject(DataConsentAgreementsType.values()).name())
        .comment(FAKER.lorem().sentence())
        .build();
  }

  public static VulnerabilityModel getRandomVulnerability() {
    return VulnerabilityModel.builder()
        .type(getRandomObject(VulnerabilityType.values()).name())
        .comment(FAKER.lorem().sentence())
        .build();
  }

  public static BeneficiarySynchronization buildBeneficiarySynchronization() {
    return BeneficiarySynchronization.builder()
        .personIsContractHolder(false)
        .bpContractNumber(BP_CONTRACT_NUMBER)
        .beneficiaryNumber(generateRandomStringOnlyDigits(10))
        .build();
  }

  public static String getBooleanField() {
    return getRandomObject(
        List.of(
            String.format(EMAIL_ADV, 0),
            String.format(PHONE_NUMBER_ADV, 0),
            String.format(SMS_ADV, 0),
            String.format(POST_ADV, 0)));
  }
}
