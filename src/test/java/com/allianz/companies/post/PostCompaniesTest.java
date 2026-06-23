package com.allianz.companies.post;

import static com.allianz.constants.ContractType.EXT;
import static com.allianz.constants.ContractType.INT;
import static com.allianz.data.PostCompanyData.EXT_CONTRACT;
import static com.allianz.data.PostCompanyData.INT_CONTRACT;
import static com.allianz.data.PostCompanyData.LONG_TERM_CONTRACT;
import static com.allianz.data.PostCompanyData.NAME_ONLY_SYMBOLS;
import static com.allianz.data.PostCompanyData.OPEN_POLICY_CONTRACT;
import static com.allianz.data.PostCompanyData.getAllPossiblePhoneNumbers;
import static com.allianz.data.PostCompanyData.getRandomAddressAllFields;
import static com.allianz.data.PostCompanyData.getRandomEmail;

import com.allianz.data.PostCompanyData;
import com.allianz.model.AddressModel;
import com.allianz.model.CompanyRequestModel;
import com.allianz.model.common.Email;
import com.allianz.model.common.PhoneNumber;
import com.allianz.requests.PartyMgmtApiProvider;
import com.allianz.requests.companies.PostCompaniesRequest;
import com.allianz.utils.JsonUtils;
import org.testng.annotations.Test;

public class PostCompaniesTest {
  private final PostCompaniesRequest api = new PartyMgmtApiProvider().getCreateCompaniesRequest();

  @Test(description = "Create company with only required fields")
  public void createCompanyWithOnlyRequiredFieldsTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelOnlyRequiredFields();
    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is201WithSuccessScheme()
        .checkCompanyExistInAbs();
  }

  @Test(description = "Create company with all fields")
  public void createCompanyWithAllFieldsTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is201WithSuccessScheme()
        .checkCompanyExistInAbs();
  }

  @Test(
      description = "Create company with supported address type",
      dataProvider = "getAddressType",
      dataProviderClass = PostCompanyData.class)
  public void createCompanyWithDifferentAddressTypeTest(String addressType) {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    requestModel.getAddresses()[0].setAddressType(addressType);
    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is201WithSuccessScheme()
        .checkCompanyExistInAbs();
  }

  @Test(description = "Create company use EXT contract type")
  public void createCompanyForExtContractTypeTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    api.builder()
        .contractNumber(EXT_CONTRACT)
        .contractNumberType(EXT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is201WithSuccessScheme()
        .checkCompanyExistInAbs();
  }

  @Test(description = "Create company without contract type")
  public void createCompanyWithoutContractTypeTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    api.builder()
        .contractNumber(EXT_CONTRACT)
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is201WithSuccessScheme()
        .checkCompanyExistInAbs();
  }

  @Test(description = "Create company when name contains all symbols from pattern")
  public void createCompanyNameContainsSymbolsTest() {
    CompanyRequestModel requestModel =
        PostCompanyData.getRequestModelOnlyRequiredFields().withName(NAME_ONLY_SYMBOLS);
    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is201WithSuccessScheme()
        .checkCompanyExistInAbs();
  }

  @Test(description = "Create company without addressType (default value)")
  public void createCompanyDefaultAddressTypeTest() {
    CompanyRequestModel requestModel =
        PostCompanyData.getRequestModelAllFields()
            .withAddresses(new AddressModel[] {getRandomAddressAllFields().withAddressType(null)});
    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is201WithSuccessScheme()
        .checkCompanyExistInAbs();
  }

  @Test(description = "Create company use Open Policy contract category")
  public void createCompanyForOpenPolicyTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    api.builder()
        .contractNumber(OPEN_POLICY_CONTRACT)
        .contractNumberType(EXT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is201WithSuccessScheme()
        .checkCompanyExistInAbs();
  }

  @Test(description = "Create company with more then one array objects")
  public void createCompanyWithMoreThenOneAddressTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    requestModel.setAddresses(
        new AddressModel[] {getRandomAddressAllFields(), getRandomAddressAllFields()});
    requestModel.setEmails(new Email[] {getRandomEmail(), getRandomEmail()});
    requestModel.setPhoneNumbers(getAllPossiblePhoneNumbers().toArray(new PhoneNumber[0]));
    api.builder()
        .contractNumber(EXT_CONTRACT)
        .contractNumberType(EXT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is201WithSuccessScheme()
        .checkCompanyExistInAbs();
  }

  @Test(description = "Create company with any subtype of individual contracts (e.g. 'LP')")
  public void createCompanyWithAnyContractSubTypeTest() {
    CompanyRequestModel requestModel = PostCompanyData.getRequestModelAllFields();
    api.builder()
        .contractNumber(LONG_TERM_CONTRACT)
        .contractNumberType(EXT.toString())
        .body(JsonUtils.serialize(requestModel))
        .performRequest()
        .is201WithSuccessScheme()
        .checkCompanyExistInAbs();
  }
}
