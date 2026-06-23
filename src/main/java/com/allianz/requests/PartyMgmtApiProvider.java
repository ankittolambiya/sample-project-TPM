package com.allianz.requests;

import com.allianz.requests.companies.GetCompaniesRequest;
import com.allianz.requests.companies.PostCompaniesPaymentDataRequest;
import com.allianz.requests.companies.PostCompaniesRequest;
import com.allianz.requests.persons.*;

public class PartyMgmtApiProvider implements IRequestProvider {

  public GetCompaniesRequest getCompaniesRequest() {
    return getRequest(new GetCompaniesRequest());
  }

  public PostCompaniesRequest getCreateCompaniesRequest() {
    return getRequest(new PostCompaniesRequest());
  }

  public GetPersonsRequest getPersonsRequest() {
    return getRequest(new GetPersonsRequest());
  }

  public PostPersonsRequest getCreatePersonsRequest() {
    return getRequest(new PostPersonsRequest());
  }

  public PostPersonsPaymentDataRequest getPersonsPaymentDataRequest() {
    return getRequest(new PostPersonsPaymentDataRequest());
  }

  public PostCompaniesPaymentDataRequest getCompaniesPaymentDataRequest() {
    return getRequest(new PostCompaniesPaymentDataRequest());
  }

  public PatchPaymentDataRequest getModifyPaymentDataRequest() {
    return getRequest(new PatchPaymentDataRequest());
  }

  public PatchPersonRequest getModifyPersonRequest() {
    return getRequest(new PatchPersonRequest());
  }

  public PatchPersonEmailRequest getModifyPersonEmailRequest() {
    return getRequest(new PatchPersonEmailRequest());
  }

  public PatchPersonSmsRequest getModifyPersonSmsRequest() {
    return getRequest(new PatchPersonSmsRequest());
  }

  public PatchPersonPhoneNumbersRequest getModifyPersonPhoneNumbersRequest() {
    return getRequest(new PatchPersonPhoneNumbersRequest());
  }

  public PatchPersonPostRequest getModifyPersonPostRequest() {
    return getRequest(new PatchPersonPostRequest());
  }
}
