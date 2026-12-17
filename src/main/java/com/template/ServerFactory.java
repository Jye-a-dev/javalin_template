package com.template;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.template.common.exception.GlobalExceptionHandler;
import com.template.common.middleware.RateLimitMiddleware;
import com.template.common.middleware.RequestIdMiddleware;
import com.template.common.middleware.SecurityHeadersMiddleware;
import com.template.common.openapi.OpenApiConfig;
import com.template.config.EnvConfig;
import com.template.modules.example.ExampleRoutes;
import com.template.modules.example.controllers.ExampleController;
import com.template.modules.example.services.ExampleService;
import com.template.modules.health.HealthController;
import com.template.modules.health.HealthRoutes;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;
import java.util.List;

/** Factory assembling the Javalin server, plugins, middlewares, and feature routes. */
public final class ServerFactory {

  private ServerFactory() {}

  /**
   * Creates a configured {@link Javalin} instance ready to be started.
   *
   * @param envConfig validated environment configuration
   * @return configured {@link Javalin} application
   */
  public static Javalin create(EnvConfig envConfig) {
    HealthController healthController = new HealthController(envConfig);
    ExampleController exampleController = new ExampleController(new ExampleService());
    RateLimitMiddleware rateLimiter =
        new RateLimitMiddleware(envConfig.rateLimitMaxRequests(), envConfig.rateLimitWindowMs());

    return Javalin.create(config -> {
      config.startup.showJavalinBanner = false;
      config.jsonMapper(createJsonMapper());

      config.registerPlugin(OpenApiConfig.createOpenApiPlugin(envConfig));
      config.registerPlugin(OpenApiConfig.createSwaggerPlugin(envConfig));
      config.registerPlugin(
          OpenApiConfig.createSwaggerPlugin(envConfig, envConfig.swaggerPath() + "/index.html"));

      config.bundledPlugins.enableCors(cors ->
          cors.addRule(rule -> {
            if (envConfig.isWildcardCors()) {
              rule.anyHost();
            } else {
              List<String> origins = envConfig.corsOriginsList();
              String first = origins.get(0);
              String[] rest = origins.subList(1, origins.size()).toArray(String[]::new);
              rule.allowHost(first, rest);
            }
            rule.exposeHeader(RequestIdMiddleware.REQUEST_ID_HEADER);
          }));

      config.routes.before(RequestIdMiddleware.before());
      config.routes.before(SecurityHeadersMiddleware.before(envConfig.apiPrefix()));
      config.routes.before(envConfig.apiPrefix() + "/*", rateLimiter.handler());
      config.routes.after(RequestIdMiddleware.after());

      GlobalExceptionHandler.register(config.routes);
      HealthRoutes.register(config.routes, envConfig.apiPrefix(), healthController);
      ExampleRoutes.register(config.routes, envConfig.apiPrefix(), exampleController);
    });
  }

  private static JavalinJackson createJsonMapper() {
    ObjectMapper mapper =
        JavalinJackson.defaultMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    return new JavalinJackson(mapper, false);
  }
}
