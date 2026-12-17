package com.template.modules.health;

import io.javalin.config.RoutesConfig;

/** Registers health module routes. */
public final class HealthRoutes {

  private HealthRoutes() {}

  /**
   * Binds health endpoints under the configured API prefix.
   *
   * @param routes Javalin routes config
   * @param apiPrefix API base prefix (e.g., {@code /api})
   * @param controller health controller instance
   */
  public static void register(RoutesConfig routes, String apiPrefix, HealthController controller) {
    routes.get(apiPrefix + "/health", controller::getHealth);
  }
}
