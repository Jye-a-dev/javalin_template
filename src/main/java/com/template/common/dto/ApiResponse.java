package com.template.common.dto;

import java.time.Instant;

/**
 * Standard envelope for all JSON HTTP responses.
 *
 * @param success indicates whether the operation succeeded
 * @param data response payload (null on error or empty delete)
 * @param message human-readable summary message
 * @param timestamp UTC timestamp when the response was generated
 * @param <T> payload type
 */
public record ApiResponse<T>(boolean success, T data, String message, Instant timestamp) {

  /**
   * Builds a successful response envelope.
   *
   * @param data response payload
   * @param message summary message
   * @param <T> payload type
   * @return success {@link ApiResponse}
   */
  public static <T> ApiResponse<T> ok(T data, String message) {
    return new ApiResponse<>(true, data, message, Instant.now());
  }

  /**
   * Builds an error response envelope.
   *
   * @param message error description
   * @param <T> payload type
   * @return error {@link ApiResponse}
   */
  public static <T> ApiResponse<T> error(String message) {
    return new ApiResponse<>(false, null, message, Instant.now());
  }
}
