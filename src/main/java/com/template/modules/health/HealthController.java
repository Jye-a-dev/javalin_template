package com.template.modules.health;

import com.template.common.dto.ApiResponse;
import com.template.config.EnvConfig;
import io.javalin.http.Context;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiResponse;
import java.lang.management.ManagementFactory;
import java.time.Instant;

/** HTTP controller for service health check endpoints. */
public final class HealthController {

  private final EnvConfig envConfig;

  /**
   * Creates a {@link HealthController}.
   *
   * @param envConfig application configuration
   */
  public HealthController(EnvConfig envConfig) {
    this.envConfig = envConfig;
  }

  /**
   * Returns current service health and uptime metadata.
   *
   * @param ctx Javalin request context
   */
  @OpenApi(
      path = "/api/health",
      methods = HttpMethod.GET,
      summary = "Check API health",
      description = "Returns service status, active environment, uptime, and UTC server time.",
      tags = {"Health"},
      responses = {
        @OpenApiResponse(
            status = "200",
            description = "Service is healthy",
            content = {@OpenApiContent(from = ApiResponse.class)})
      })
  public void getHealth(Context ctx) {
    long uptimeSeconds = ManagementFactory.getRuntimeMXBean().getUptime() / 1000L;
    HealthResponse payload =
        new HealthResponse("ok", envConfig.appEnv(), uptimeSeconds, Instant.now());
    ctx.json(ApiResponse.ok(payload, "Service is healthy"));
  }
}
