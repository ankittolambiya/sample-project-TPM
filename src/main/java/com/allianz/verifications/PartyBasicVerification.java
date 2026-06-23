package com.allianz.verifications;

import static org.apache.http.HttpStatus.SC_CONFLICT;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;

import io.restassured.response.Response;

public abstract class PartyBasicVerification<T extends BFIVerification> extends BFIVerification<T> {

  private static final String SCHEME_PATH_404 = "schemes/error/404_error_scheme.json";
  private static final String SCHEME_PATH_409 = "schemes/error/409_error_scheme.json";

  public PartyBasicVerification(Response response, String schemePath) {
    super(response, schemePath);
  }

  public PartyBasicVerification(Response response) {
    super(response);
  }

  @Override
  public T is404WithErrorScheme() {
    checkResponseCodeIs(SC_NOT_FOUND);
    validateResponseScheme(SCHEME_PATH_404);
    return (T) this;
  }

  @Override
  public T is409WithErrorScheme() {
    checkResponseCodeIs(SC_CONFLICT);
    validateResponseScheme(SCHEME_PATH_409);
    return (T) this;
  }
}
