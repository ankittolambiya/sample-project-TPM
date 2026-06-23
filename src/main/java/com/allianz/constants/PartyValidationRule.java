package com.allianz.constants;

public class PartyValidationRule {

  private PartyValidationRule() {}

  public static final String ONE_QUERY_PARAMETER_MUST_BE_PROVIDED_VR =
      "At least one query parameter must be provided to restrict the search";
  public static final String FIRST_CHARACTERS_IBAN_MUST_MATCH_COUNTRY_CODE_VR =
      "First two characters must correspond an ISO 3166-1 Alpha-2 code";
  public static final String PROVIDED_ACCOUNT_NUMBER_EXIST_VR =
      "The provided account number already exists";
  public static final String BIC_IS_REQUIRED_VR = "Must be provided for the submitted IBAN country";
  public static final String MUST_MATCH_SUBMITTED_IBAN_VR = "Must match the submitted IBAN country";
  public static final String MIN_ONE_ARRAY_ITEM_VR = "Min 1 array item";
  public static final String WRONG_DATA_FORMAT_BOOLEAN_VR = "Keep the type: boolean";
  public static final String WRONG_PAYMENT_METHOD_VR = "Must be a bank account";
  public static final String UNSUPPORTED_CONTRACT_VR = "Unsupported contract";
  public static final String VR_MUST_HAVE_UNIQUE_VALUE = "Must have unique items";
  public static final String VR_MIN_ARRAY_SIZE = "Min %d array item(s)";
  public static final String VR_MIN_LENGTH = "Min %d character(s)";
  public static final String VR_MAX_LENGTH = "Max %d character(s)";
  public static final String PARAMETER_INVALID_DATALIST =
      "Parameter is invalid (no match in datalist)";
  public static final String BENEFICIARY_IS_NOT_MATCHED =
      "Contract found, but beneficiary does not match";
  public static final String BENEFICIARY_IS_ALREADY_CONNECTED_TO_PERSON =
      "Beneficiary is already connected to a person.";
  public static final String VR_MUST_NOT_CONTAIN_NULL_ITEMS = "Must not contain null items";
  public static final String VR_CANNOT_CONTAIN_MORE_ONE_OBJECTS =
      "Can not contain more than one objects inside";
  public static final String VR_POST_NOT_ALLOWED_WITH_MULTIPLE_ADDRESSES =
      "Can not be presented with multiple addresses simultaneously";
}
