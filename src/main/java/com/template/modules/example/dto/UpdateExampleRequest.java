package com.template.modules.example.dto;

import com.template.common.exception.BadRequestException;

/**
 * Request payload for partially updating an existing example resource.
 *
 * @param title optional updated title (1-120 chars when provided)
 * @param description optional updated description (up to 500 chars when provided)
 * @param active optional updated active flag
 */
public record UpdateExampleRequest(String title, String description, Boolean active) {

  private static final int MAX_TITLE_LENGTH = 120;
  private static final int MAX_DESCRIPTION_LENGTH = 500;

  /**
   * Validates and normalizes the partial update payload.
   *
   * @return sanitized {@link UpdateExampleRequest}
   * @throws BadRequestException if no updatable fields are provided or validation fails
   */
  public UpdateExampleRequest validated() {
    if (title == null && description == null && active == null) {
      throw new BadRequestException(
          "At least one of 'title', 'description', or 'active' must be provided");
    }

    String cleanTitle = null;
    if (title != null) {
      if (title.isBlank()) {
        throw new BadRequestException("Field 'title' must not be blank");
      }
      cleanTitle = title.trim();
      if (cleanTitle.length() > MAX_TITLE_LENGTH) {
        throw new BadRequestException(
            "Field 'title' must not exceed " + MAX_TITLE_LENGTH + " characters");
      }
    }

    String cleanDesc = null;
    if (description != null) {
      cleanDesc = description.trim();
      if (cleanDesc.length() > MAX_DESCRIPTION_LENGTH) {
        throw new BadRequestException(
            "Field 'description' must not exceed " + MAX_DESCRIPTION_LENGTH + " characters");
      }
    }

    return new UpdateExampleRequest(cleanTitle, cleanDesc, active);
  }
}
