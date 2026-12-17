package com.template.common.openapi;

import com.template.config.EnvConfig;
import io.javalin.openapi.plugin.OpenApiPlugin;
import io.javalin.openapi.plugin.swagger.SwaggerPlugin;

/** Configures OpenAPI 3.1 specification generation and Swagger UI endpoints. */
public final class OpenApiConfig {

  public static final String BEARER_AUTH_SCHEME = "BearerAuth";

  private OpenApiConfig() {}

  /**
   * Builds the {@link OpenApiPlugin} with BearerAuth security scheme.
   *
   * @param envConfig application environment configuration
   * @return configured {@link OpenApiPlugin}
   */
  public static OpenApiPlugin createOpenApiPlugin(EnvConfig envConfig) {
    return new OpenApiPlugin(config -> {
      config.withDocumentationPath(envConfig.openApiJsonPath());
      config.withPrettyOutput(true);
      config.withDefinitionConfiguration((version, definition) -> {
        definition.openApiVersion("3.1.0");
        definition.info(info -> {
          info.title("Javalin Template API");
          info.version("1.0.0");
          info.description(
              "Production-ready Javalin 7 + Java 21 REST API template with"
                  + " compile-time OpenAPI 3.1 & Swagger UI");
        });
        definition.server(server -> {
          server.url(envConfig.appUrl());
          server.description("Configured application server (" + envConfig.appEnv() + ")");
        });
        definition.withBearerAuth(BEARER_AUTH_SCHEME);
      });
    });
  }

  /**
   * Builds the {@link SwaggerPlugin} pointing to the configured OpenAPI JSON spec.
   *
   * @param envConfig application environment configuration
   * @return configured {@link SwaggerPlugin}
   */
  public static SwaggerPlugin createSwaggerPlugin(EnvConfig envConfig) {
    return createSwaggerPlugin(envConfig, envConfig.swaggerPath());
  }

  /**
   * Builds a {@link SwaggerPlugin} mounted at a specific UI path.
   *
   * @param envConfig application environment configuration
   * @param uiPath UI path to serve Swagger UI on
   * @return configured {@link SwaggerPlugin}
   */
  public static SwaggerPlugin createSwaggerPlugin(EnvConfig envConfig, String uiPath) {
    return new SwaggerPlugin(swagger -> {
      swagger.withDocumentationPath(envConfig.openApiJsonPath());
      swagger.withUiPath(uiPath);
      swagger.withTitle("Javalin Template — Swagger UI");
    });
  }
}
