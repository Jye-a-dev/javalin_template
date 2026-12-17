package com.template.common.exception;

import io.javalin.http.HttpStatus;

/** Exception thrown when input validation fails or request data is malformed. */
public class BadRequestException extends ApiException {

  /**
   * Creates a {@link BadRequestException}.
   *
   * @param message validation error message
   */
  public BadRequestException(String message) {
    super(HttpStatus.BAD_REQUEST, message);
  }
}
