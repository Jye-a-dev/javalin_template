package com.template.modules.example;

import com.template.modules.example.controllers.ExampleController;
import io.javalin.config.RoutesConfig;

/** Registers CRUD routes for the example feature module. */
public final class ExampleRoutes {

  private ExampleRoutes() {}

  /**
   * Binds example CRUD endpoints under the configured API prefix.
   *
   * @param routes Javalin routes config
   * @param apiPrefix API base prefix (e.g., {@code /api})
   * @param controller example controller instance
   */
  public static void register(RoutesConfig routes, String apiPrefix, ExampleController controller) {
    String base = apiPrefix + "/examples";
    routes.get(base, controller::getAll);
    routes.get(base + "/{id}", controller::getById);
    routes.post(base, controller::create);
    routes.patch(base + "/{id}", controller::update);
    routes.delete(base + "/{id}", controller::delete);
  }
}
