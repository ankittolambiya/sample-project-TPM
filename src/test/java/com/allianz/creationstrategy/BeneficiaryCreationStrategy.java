package com.allianz.creationstrategy;

import static com.allianz.utils.DataUtils.buildEnvPath;

import com.allianz.service.contractcreationstrategy.ContractCreationStrategy;
import com.allianz.ta.bios.requests.BiosApiProvider;
import com.allianz.ta.bios.verifications.BiosIngestionVerification;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.StringUtils;

public class BeneficiaryCreationStrategy
    implements ContractCreationStrategy<BiosIngestionVerification> {
  public static final String CREATE_BENEFICIARY_TEMPLATE_FILEPATH =
      buildEnvPath("src/main/resources/data/bios/CreateContractTemplate.json");
  public static final String SOURCE_PARTNER = "azpdd_ta_bios";
  public static final String ID_EXTERNAL = "contract-id-external-2";

  public static String getCreateBeneficiaryTemplate() {
    String requestBody = JsonUtils.extractFromFile(CREATE_BENEFICIARY_TEMPLATE_FILEPATH);
    requestBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody,
            "$.legacyContractNumber",
            "azpdd-vega-" + StringUtils.generateRandomString(6));
    requestBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody,
            "$.parties[0].idExternal",
            "beneficiary-" + StringUtils.generateRandomString(6));
    return requestBody;
  }

  @Override
  public BiosIngestionVerification createContract() {
    return new BiosApiProvider()
        .getBiosIngestionRequest()
        .builder()
        .addSourcePartner(SOURCE_PARTNER)
        .addIdExternal(ID_EXTERNAL)
        .setBody(getCreateBeneficiaryTemplate())
        .performRequest();
  }
}
