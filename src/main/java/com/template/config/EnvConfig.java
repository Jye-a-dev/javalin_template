package com.template.config;

import io.github.cdimascio.dotenv.Dotenv;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Validated application configuration loaded with fail-fast checks.
 *
 * <p>Process environment variables take precedence over values in {@code .env}.
 */
public record EnvConfig(
    String appEnv,
    int port,
    String appUrl,
    String apiPrefix,
    String swaggerPath,
    String corsOrigin,
    int rateLimitMaxRequests,
    long rateLimitWindowMs) {

  private static final Set<String> ALLOWED_ENVS =
      Set.of("development", "staging", "production", "test");

  private static final int DEFAULT_PORT = 3000;
  private static final int DEFAULT_RATE_LIMIT_MAX = 100;
  private static final long DEFAULT_RATE_LIMIT_WINDOW_MS = 60_000L;

  /**
   * Loads configuration from process environment and {@code .env}.
   *
   * @return validated {@link EnvConfig} instance
   * @throws IllegalStateException if required values are missing or invalid
   */
  public static EnvConfig load() {
    Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
    return build(key -> {
      String sysVal = System.getenv(key);
      if (sysVal != null && !sysVal.isBlank()) {
        return sysVal;
      }
      return dotenv.get(key);
    });
  }

  /**
   * Builds and validates configuration from an explicit map (useful for tests).
   *
   * @param values key-value configuration map
   * @return validated {@link EnvConfig} instance
   */
  public static EnvConfig fromMap(Map<String, String> values) {
    return build(values::get);
  }

  private static EnvConfig build(java.util.function.Function<String, String> lookup) {
    List<String> errors = new ArrayList<>();

    String appEnv = requireNonBlank(lookup, "APP_ENV", "development", errors);
    if (!appEnv.isEmpty() && !ALLOWED_ENVS.contains(appEnv)) {
      errors.add("APP_ENV must be one of " + ALLOWED_ENVS + " (got '" + appEnv + "')");
    }

    String rawPort = requireNonBlank(lookup, "PORT", String.valueOf(DEFAULT_PORT), errors);
    int port = DEFAULT_PORT;
    if (!rawPort.isEmpty()) {
      try {
        port = Integer.parseInt(rawPort.trim());
        if (port < 1 || port > 65535) {
          errors.add("PORT must be between 1 and 65535 (got " + port + ")");
        }
      } catch (NumberFormatException ex) {
        errors.add("PORT must be a valid integer (got '" + rawPort + "')");
      }
    }

    String appUrl = requireNonBlank(lookup, "APP_URL", "http://localhost:" + port, errors);
    String apiPrefix = normalizePath(requireNonBlank(lookup, "API_PREFIX", "/api", errors));
    if (!apiPrefix.startsWith("/")) {
      errors.add("API_PREFIX must start with '/' (got '" + apiPrefix + "')");
    }

    String swaggerPath = normalizePath(requireNonBlank(lookup, "SWAGGER_PATH", "/docs", errors));
    if (!swaggerPath.startsWith("/")) {
      errors.add("SWAGGER_PATH must start with '/' (got '" + swaggerPath + "')");
    }

    String corsOrigin = requireNonBlank(lookup, "CORS_ORIGIN", "*", errors);

    int rateLimitMax =
        parsePositiveInt(
            lookup.apply("RATE_LIMIT_MAX"), DEFAULT_RATE_LIMIT_MAX, "RATE_LIMIT_MAX", errors);
    long rateLimitWindowMs =
        parsePositiveLong(
            lookup.apply("RATE_LIMIT_WINDOW_MS"),
            DEFAULT_RATE_LIMIT_WINDOW_MS,
            "RATE_LIMIT_WINDOW_MS",
            errors);

    if (!errors.isEmpty()) {
      throw new IllegalStateException(
          "Invalid environment configuration:\n - " + String.join("\n - ", errors));
    }

    return new EnvConfig(
        appEnv, port, appUrl, apiPrefix, swaggerPath, corsOrigin, rateLimitMax, rateLimitWindowMs);
  }

  private static String requireNonBlank(
      java.util.function.Function<String, String> lookup,
      String key,
      String fallback,
      List<String> errors) {
    String value = lookup.apply(key);
    if (value == null || value.isBlank()) {
      if (fallback != null) {
        return fallback;
      }
      errors.add(key + " is required and must not be blank");
      return "";
    }
    return value.trim();
  }

  private static int parsePositiveInt(
      String raw, int defaultValue, String key, List<String> errors) {
    if (raw == null || raw.isBlank()) {
      return defaultValue;
    }
    try {
      int parsed = Integer.parseInt(raw.trim());
      if (parsed <= 0) {
        errors.add(key + " must be > 0 (got " + parsed + ")");
      }
      return parsed;
    } catch (NumberFormatException ex) {
      errors.add(key + " must be a valid integer (got '" + raw + "')");
      return defaultValue;
    }
  }

  private static long parsePositiveLong(
      String raw, long defaultValue, String key, List<String> errors) {
    if (raw == null || raw.isBlank()) {
      return defaultValue;
    }
    try {
      long parsed = Long.parseLong(raw.trim());
      if (parsed <= 0) {
        errors.add(key + " must be > 0 (got " + parsed + ")");
      }
      return parsed;
    } catch (NumberFormatException ex) {
      errors.add(key + " must be a valid long (got '" + raw + "')");
      return defaultValue;
    }
  }

  private static String normalizePath(String path) {
    if (path.length() > 1 && path.endsWith("/")) {
      return path.substring(0, path.length() - 1);
    }
    return path;
  }

  /**
   * Returns {@code true} when CORS allows all origins ({@code *}).
   *
   * @return whether wildcard CORS is enabled
   */
  public boolean isWildcardCors() {
    return "*".equals(corsOrigin.trim());
  }

  /**
   * Parses comma-separated CORS origins.
   *
   * @return list of allowed origin strings
   */
  public List<String> corsOriginsList() {
    return Arrays.stream(corsOrigin.split(","))
        .map(String::trim)
        .filter(s -> !s.isEmpty())
        .toList();
  }

  /**
   * Returns the OpenAPI JSON specification path derived from {@link #swaggerPath()}.
   *
   * @return OpenAPI JSON endpoint path (e.g., {@code /docs-json})
   */
  public String openApiJsonPath() {
    return swaggerPath + "-json";
  }
}
