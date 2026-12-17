package com.template.modules.example.dto;

import com.template.common.exception.BadRequestException;

/**
 * Request payload for creating a new example resource.
 *
 * @param title required title (1-120 chars)
 * @param description optional description (up to 500 chars)
 * @param active optional active flag (defaults to {@code true})
 */
public record CreateExampleRequest(String title, String description, Boolean active) {

  private static final int MAX_TITLE_LENGTH = 120;
  private static final int MAX_DESCRIPTION_LENGTH = 500;

  /**
   * Validates and normalizes the creation payload.
   *
   * @return sanitized {@link CreateExampleRequest}
   * @throws BadRequestException if validation fails
   */
  public CreateExampleRequest validated() {
    if (title == null || title.isBlank()) {
      throw new BadRequestException("Field 'title' is required and must not be blank");
    }
    String cleanTitle = title.trim();
    if (cleanTitle.length() > MAX_TITLE_LENGTH) {
      throw new BadRequestException(
          "Field 'title' must not exceed " + MAX_TITLE_LENGTH + " characters");
    }

    String cleanDesc = description != null ? description.trim() : "";
    if (cleanDesc.length() > MAX_DESCRIPTION_LENGTH) {
      throw new BadRequestException(
          "Field 'description' must not exceed " + MAX_DESCRIPTION_LENGTH + " characters");
    }

    boolean isActive = active == null || active;
    return new CreateExampleRequest(cleanTitle, cleanDesc, isActive);
  }
}
