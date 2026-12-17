package com.template.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EnvConfigTest {

  @Test
  void buildsValidConfigFromMap() {
    EnvConfig cfg =
        EnvConfig.fromMap(
            Map.of(
                "APP_ENV", "production",
                "PORT", "8080",
                "APP_URL", "https://api.example.com",
                "API_PREFIX", "/api/",
                "SWAGGER_PATH", "/docs/",
                "CORS_ORIGIN", "https://a.com, https://b.com"));

    assertEquals("production", cfg.appEnv());
    assertEquals(8080, cfg.port());
    assertEquals("/api", cfg.apiPrefix());
    assertEquals("/docs", cfg.swaggerPath());
    assertEquals("/docs-json", cfg.openApiJsonPath());
    assertFalse(cfg.isWildcardCors());
    assertEquals(List.of("https://a.com", "https://b.com"), cfg.corsOriginsList());
  }

  @Test
  void throwsOnInvalidPort() {
    IllegalStateException ex =
        assertThrows(
            IllegalStateException.class,
            () -> EnvConfig.fromMap(Map.of("APP_ENV", "development", "PORT", "99999")));
    assertTrue(ex.getMessage().contains("PORT"));
  }

  @Test
  void throwsOnInvalidEnvironment() {
    IllegalStateException ex =
        assertThrows(
            IllegalStateException.class,
            () -> EnvConfig.fromMap(Map.of("APP_ENV", "invalid-env", "PORT", "3000")));
    assertTrue(ex.getMessage().contains("APP_ENV"));
  }

  @Test
  void throwsOnInvalidPathPrefix() {
    IllegalStateException ex =
        assertThrows(
            IllegalStateException.class,
            () ->
                EnvConfig.fromMap(
                    Map.of("APP_ENV", "development", "PORT", "3000", "API_PREFIX", "api")));
    assertTrue(ex.getMessage().contains("API_PREFIX"));
  }
}
