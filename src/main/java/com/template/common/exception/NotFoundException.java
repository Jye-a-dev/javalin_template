package com.template.common.exception;

import io.javalin.http.HttpStatus;

/** Exception thrown when a requested resource cannot be found. */
public class NotFoundException extends ApiException {

  /**
   * Creates a {@link NotFoundException}.
   *
   * @param message error description
   */
  public NotFoundException(String message) {
    super(HttpStatus.NOT_FOUND, message);
  }
}
