package com.allianz.verifications.persons;

import static org.apache.http.HttpStatus.SC_NO_CONTENT;

import com.allianz.verifications.PartyBasicVerification;
import io.restassured.response.Response;

public class PatchPaymentDataVerification
    extends PartyBasicVerification<PatchPaymentDataVerification> {

  public PatchPaymentDataVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_NO_CONTENT) {
      deserializeToErrorResponseModel();
    }
  }
}
