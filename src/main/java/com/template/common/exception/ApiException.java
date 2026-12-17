package com.template.common.exception;

import io.javalin.http.HttpStatus;

/** Base runtime exception mapped to an HTTP status code and JSON error response. */
public abstract class ApiException extends RuntimeException {

  private final HttpStatus status;

  /**
   * Creates an {@link ApiException}.
   *
   * @param status HTTP status to return
   * @param message error message
   */
  protected ApiException(HttpStatus status, String message) {
    super(message);
    this.status = status;
  }

  /**
   * Returns the HTTP status associated with this exception.
   *
   * @return HTTP status
   */
  public HttpStatus getStatus() {
    return status;
  }
}
