package com.template.modules.example.models;

import java.time.Instant;

/**
 * Domain entity representing an example resource.
 *
 * @param id unique identifier
 * @param title short resource title
 * @param description optional resource description
 * @param active whether the example is active
 * @param createdAt creation UTC timestamp
 * @param updatedAt last modification UTC timestamp
 */
public record Example(
    String id,
    String title,
    String description,
    boolean active,
    Instant createdAt,
    Instant updatedAt) {}
