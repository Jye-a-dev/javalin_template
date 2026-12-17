package com.template.common.exception;

import io.javalin.http.HttpStatus;

/** Exception thrown when a client exceeds the configured rate limit. */
public class TooManyRequestsException extends ApiException {

  /**
   * Creates a {@link TooManyRequestsException}.
   *
   * @param message rate limit exceeded message
   */
  public TooManyRequestsException(String message) {
    super(HttpStatus.TOO_MANY_REQUESTS, message);
  }
}
