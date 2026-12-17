package com.template.modules.example.dto;

import com.template.modules.example.models.Example;
import java.time.Instant;

/**
 * Public API representation of an {@link Example}.
 *
 * @param id unique identifier
 * @param title resource title
 * @param description resource description
 * @param active whether the resource is active
 * @param createdAt creation timestamp
 * @param updatedAt last update timestamp
 */
public record ExampleResponse(
    String id,
    String title,
    String description,
    boolean active,
    Instant createdAt,
    Instant updatedAt) {

  /**
   * Maps a domain {@link Example} to {@link ExampleResponse}.
   *
   * @param example domain model
   * @return DTO representation
   */
  public static ExampleResponse from(Example example) {
    return new ExampleResponse(
        example.id(),
        example.title(),
        example.description(),
        example.active(),
        example.createdAt(),
        example.updatedAt());
  }
}
