package com.allianz.persons.post;

import static com.allianz.constants.ContractType.EXT;
import static com.allianz.constants.ContractType.INT;
import static com.allianz.data.PostPersonData.EXT_CONTRACT;
import static com.allianz.data.PostPersonData.INT_CONTRACT;
import static com.allianz.data.PostPersonData.LONG_TERM_CONTRACT;
import static com.allianz.data.PostPersonData.OPEN_POLICY_CONTRACT;
import static com.allianz.data.PostPersonData.getAllPossiblePhoneNumbers;
import static com.allianz.data.PostPersonData.getRandomAddressAllFields;
import static com.allianz.data.PostPersonData.getRandomEmailMaxLength;
import static com.allianz.data.PostPersonData.getRandomEmailOnlyRequiredFields;
import static com.allianz.data.PostPersonData.getRandomPhoneNumberOnlyRequiredFields;
import static com.allianz.data.PostPersonData.getRandomSms;
import static com.allianz.data.PostPersonData.getRandomSmsOnlyRequiredFields;

import com.allianz.constants.ContractCategory;
import com.allianz.constants.PersonIdType;
import com.allianz.creationstrategy.BeneficiaryCreationStrategy;
import com.allianz.data.PostPersonData;
import com.allianz.model.*;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.persons.GetPersonsRequest;
import com.allianz.requests.persons.PostPersonsRequest;
import com.allianz.ta.bios.requests.BiosApiProvider;
import com.allianz.ta.bios.setup.BeneficiaryCreationSetup;
import com.allianz.ta.bios.utils.annotations.CreateContract;
import com.allianz.ta.bios.verifications.BiosIngestionVerification;
import com.allianz.utils.JsonUtils;
import java.time.LocalDate;
import org.testng.annotations.Test;

public class PostPersonsTest extends BeneficiaryCreationSetup {
  private final PostPersonsRequest api = new PartyMgmtApiProvider().getCreatePersonsRequest();
  private final GetPersonsRequest apiGetPersons = new PartyMgmtApiProvider().getPersonsRequest();

  @Test(description = "Create person with only required fields")
  public void createPersonWithOnlyRequiredFieldsTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelOnlyRequiredFields();
    String personId =
        api.builder()
            .contractNumber(INT_CONTRACT)
            .contractNumberType(INT.toString())
            .body(JsonUtils.serialize(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .checkLocationHeader()
            .checkExtPersonId(requestModel)
            .checkInsuranceCompanyNameSetCorrectly(INT_CONTRACT, INT, ContractCategory.ICS)
            .getIntPersonId();
    apiGetPersons
        .getPerson(personId, PersonIdType.INT.toString())
        .is200()
        .checkOptionalFieldsAreEmptyOrNullable()
        .checkOnlyRequiredFieldsMatchTo(requestModel);
  }

  @Test(description = "Create and validate person with all fields")
  public void createAndValidatePersonWithAllFieldsTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    String personId =
        api.builder()
            .contractNumber(INT_CONTRACT)
            .contractNumberType(INT.toString())
            .body(JsonUtils.serializeIncludeNulls(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .checkLocationHeader()
            .checkExtPersonId(requestModel)
            .checkInsuranceCompanyNameSetCorrectly(INT_CONTRACT, INT, ContractCategory.ICS)
            .getIntPersonId();
    apiGetPersons
        .getPerson(personId, PersonIdType.INT.toString())
        .is200()
        .checkAllFieldsEqualToRequest(requestModel);
  }

  @Test(description = "Create person use EXT contract type")
  public void createPersonForExtContractTypeTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    Email email = requestModel.getEmails()[0];
    PhoneNumber phoneNumber = requestModel.getPhoneNumbers()[0];
    Sms sms = requestModel.getSms()[0];
    Post post = requestModel.getPost()[0];

    String personId =
        api.builder()
            .contractNumber(EXT_CONTRACT)
            .contractNumberType(EXT.toString())
            .body(JsonUtils.serializeIncludeNulls(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .checkLocationHeader()
            .checkExtPersonId(requestModel)
            .checkInsuranceCompanyNameSetCorrectly(EXT_CONTRACT, EXT, ContractCategory.ICS)
            .getIntPersonId();
    apiGetPersons
        .getPerson(personId, PersonIdType.INT.toString())
        .is200()
        .checkAllFieldsEqualToRequest(requestModel)
        .checkEmailAllowedForAdvertisement(email.getEmail(), email.getAllowedForAdvertisement())
        .checkPhoneNumberAllowedForAdvertisement(
            phoneNumber.getPhoneNumber(), phoneNumber.getAllowedForAdvertisement())
        .checkSmsAllowedForAdvertisement(sms.getPhoneNumber(), sms.getAllowedForAdvertisement())
        .checkPostAllowedForAdvertisement(post.isAllowedForAdvertisement());
  }

  @Test(description = "Create person use Open Policy contract category")
  public void createPersonForOpenPolicyTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    String personId =
        api.builder()
            .contractNumber(OPEN_POLICY_CONTRACT)
            .contractNumberType(EXT.toString())
            .body(JsonUtils.serializeIncludeNulls(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .checkLocationHeader()
            .checkExtPersonId(requestModel)
            .checkInsuranceCompanyNameSetCorrectly(OPEN_POLICY_CONTRACT, EXT, ContractCategory.OP)
            .getIntPersonId();
    apiGetPersons
        .getPerson(personId, PersonIdType.INT.toString())
        .is200()
        .checkAllFieldsEqualToRequest(requestModel);
  }

  @Test(description = "Create person with more then one array objects")
  public void createPersonWithMoreThenOneAddressTest() {
    PersonRequestModel requestModel =
        PostPersonData.getRequestModelAllFields()
            .withAddresses(
                new AddressModel[] {
                  getRandomAddressAllFields().withAddressType(PostPersonData.ADDRESS_TYPE_PR),
                  getRandomAddressAllFields().withAddressType(PostPersonData.ADDRESS_TYPE_SR)
                });
    requestModel.setEmails(new Email[] {getRandomEmailMaxLength(), getRandomEmailMaxLength()});
    requestModel.setPhoneNumbers(getAllPossiblePhoneNumbers().toArray(new PhoneNumber[0]));
    requestModel.setSms(new Sms[] {getRandomSms(), getRandomSms()});
    requestModel.setPost(new Post[] {});

    String personId =
        api.builder()
            .contractNumber(EXT_CONTRACT)
            .contractNumberType(EXT.toString())
            .body(JsonUtils.serializeIncludeNulls(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .checkLocationHeader()
            .checkExtPersonId(requestModel)
            .checkInsuranceCompanyNameSetCorrectly(EXT_CONTRACT, EXT, ContractCategory.ICS)
            .getIntPersonId();
    apiGetPersons
        .getPerson(personId, PersonIdType.INT.toString())
        .is200()
        .checkAllFieldsEqualToRequest(requestModel);
  }

  @Test(description = "Create person when provided birthdate is current date")
  public void createPersonWhenBirthDateIsCurrentDate() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    requestModel.setBirthDate(LocalDate.now().toString());

    String personId =
        api.builder()
            .contractNumber(INT_CONTRACT)
            .contractNumberType(INT.toString())
            .body(JsonUtils.serializeIncludeNulls(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .checkLocationHeader()
            .checkExtPersonId(requestModel)
            .checkInsuranceCompanyNameSetCorrectly(INT_CONTRACT, INT, ContractCategory.ICS)
            .getIntPersonId();
    apiGetPersons
        .getPerson(personId, PersonIdType.INT.toString())
        .is200()
        .checkAllFieldsEqualToRequest(requestModel);
  }

  @Test(description = "Create person with only required fields in the preferred contact channels")
  public void createPersonWithoutOptionalAllowedForAdvertisementTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();

    Email email = getRandomEmailOnlyRequiredFields();
    PhoneNumber phoneNumber = getRandomPhoneNumberOnlyRequiredFields();
    Sms sms = getRandomSmsOnlyRequiredFields();
    requestModel.setEmails(new Email[] {email});
    requestModel.setPhoneNumbers(new PhoneNumber[] {phoneNumber});
    requestModel.setSms(new Sms[] {sms});

    String personId =
        api.builder()
            .contractNumber(LONG_TERM_CONTRACT)
            .contractNumberType(EXT.toString())
            .body(JsonUtils.serializeIncludeNulls(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .checkLocationHeader()
            .checkExtPersonId(requestModel)
            .checkInsuranceCompanyNameSetCorrectly(LONG_TERM_CONTRACT, EXT, ContractCategory.ICS)
            .getIntPersonId();
    apiGetPersons
        .getPerson(personId, PersonIdType.INT.toString())
        .is200()
        .checkAllFieldsEqualToRequest(requestModel)
        .checkEmailAllowedForAdvertisement(email.getEmail(), false)
        .checkPhoneNumberAllowedForAdvertisement(phoneNumber.getPhoneNumber(), false)
        .checkSmsAllowedForAdvertisement(sms.getPhoneNumber(), false);
  }

  @Test(description = "Create person with any subtype of individual contracts (e.g. 'LP')")
  public void createPersonWithAnyContractSubTypeTest() {
    PersonRequestModel requestModel = PostPersonData.getRequestModelAllFields();
    String personId =
        api.builder()
            .contractNumber(LONG_TERM_CONTRACT)
            .contractNumberType(EXT.toString())
            .body(JsonUtils.serializeIncludeNulls(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .checkLocationHeader()
            .checkExtPersonId(requestModel)
            .checkInsuranceCompanyNameSetCorrectly(LONG_TERM_CONTRACT, EXT, ContractCategory.ICS)
            .getIntPersonId();
    apiGetPersons
        .getPerson(personId, PersonIdType.INT.toString())
        .is200()
        .checkAllFieldsEqualToRequest(requestModel);
  }

  @Test(description = "Create a person with beneficiarySynchronization")
  @CreateContract(creationStrategy = BeneficiaryCreationStrategy.class)
  public void createPersonWithBeneficiarySynchronizationTest() {
    BiosIngestionVerification response =
        (BiosIngestionVerification) getBeneficiary(BeneficiaryCreationStrategy.class);
    String bpContractNumber = response.getContractNumber();

    String searchResponse =
        new BiosApiProvider()
            .getBiosSearchRequest()
            .builder()
            .addContractNumber(bpContractNumber)
            .performRequest()
            .getResponse()
            .asString();
    String beneficiaryNumber =
        JsonUtils.getFieldValueJsonPath(
                searchResponse,
                "$[0].beneficiaries[0].party.synchronizationReferences[0].externalReferenceId")
            .toString();

    PersonRequestModel requestModel =
        PostPersonData.getRequestModelAllFieldsBeneficiarySynchronization();
    requestModel.getBeneficiarySynchronization().setPersonIsContractHolder(true);
    requestModel.getBeneficiarySynchronization().setBpContractNumber(bpContractNumber);
    requestModel.getBeneficiarySynchronization().setBeneficiaryNumber(beneficiaryNumber);

    String personId =
        api.builder()
            .contractNumber(INT_CONTRACT)
            .contractNumberType(INT.toString())
            .body(JsonUtils.serializeIncludeNulls(requestModel))
            .performRequest()
            .is201WithSuccessScheme()
            .checkLocationHeader()
            .checkExtPersonId(requestModel)
            .checkInsuranceCompanyNameSetCorrectly(INT_CONTRACT, INT, ContractCategory.ICS)
            .getIntPersonId();
    apiGetPersons
        .getPerson(personId, PersonIdType.INT.toString())
        .is200()
        .checkAllFieldsEqualToRequest(requestModel);
  }
}
