package com.template.modules.health;

import java.time.Instant;

/**
 * Health check status payload.
 *
 * @param status service health status
 * @param environment active application environment
 * @param uptimeSeconds process uptime in seconds
 * @param serverTime current UTC timestamp
 */
public record HealthResponse(
    String status, String environment, long uptimeSeconds, Instant serverTime) {}
