package com.template;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.template.config.EnvConfig;
import io.javalin.Javalin;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ApiIntegrationTest {

  private static final ObjectMapper MAPPER = new ObjectMapper();
  private static final HttpClient CLIENT = HttpClient.newHttpClient();

  private static Javalin app;
  private static String baseUrl;

  @BeforeAll
  static void startServer() {
    EnvConfig config =
        EnvConfig.fromMap(
            Map.of(
                "APP_ENV", "test",
                "PORT", "3000",
                "APP_URL", "http://localhost:3000",
                "API_PREFIX", "/api",
                "SWAGGER_PATH", "/docs",
                "CORS_ORIGIN", "*",
                "RATE_LIMIT_MAX", "10",
                "RATE_LIMIT_WINDOW_MS", "60000"));
    app = ServerFactory.create(config).start("127.0.0.1", 0);
    baseUrl = "http://127.0.0.1:" + app.port();
  }

  @AfterAll
  static void stopServer() {
    if (app != null) {
      app.stop();
    }
  }

  @Test
  void healthAndSwaggerEndpointsWork() throws Exception {
    HttpResponse<String> health =
        CLIENT.send(
            HttpRequest.newBuilder(URI.create(baseUrl + "/api/health"))
                .header("X-Request-ID", "req-test-123")
                .GET()
                .build(),
            HttpResponse.BodyHandlers.ofString());

    assertEquals(200, health.statusCode());
    assertEquals("req-test-123", health.headers().firstValue("X-Request-ID").orElse(""));
    assertEquals("nosniff", health.headers().firstValue("X-Content-Type-Options").orElse(""));
    assertEquals("DENY", health.headers().firstValue("X-Frame-Options").orElse(""));

    JsonNode healthJson = MAPPER.readTree(health.body());
    assertTrue(healthJson.path("success").asBoolean());
    assertEquals("ok", healthJson.path("data").path("status").asText());

    HttpResponse<String> docsUi =
        CLIENT.send(
            HttpRequest.newBuilder(URI.create(baseUrl + "/docs")).GET().build(),
            HttpResponse.BodyHandlers.ofString());
    assertEquals(200, docsUi.statusCode());
    assertTrue(docsUi.body().contains("SwaggerUIBundle"));

    HttpResponse<String> docsIndexUi =
        CLIENT.send(
            HttpRequest.newBuilder(URI.create(baseUrl + "/docs/index.html")).GET().build(),
            HttpResponse.BodyHandlers.ofString());
    assertEquals(200, docsIndexUi.statusCode());
    assertTrue(docsIndexUi.body().contains("SwaggerUIBundle"));

    HttpResponse<String> docsJson =
        CLIENT.send(
            HttpRequest.newBuilder(URI.create(baseUrl + "/docs-json")).GET().build(),
            HttpResponse.BodyHandlers.ofString());
    assertEquals(200, docsJson.statusCode());
    JsonNode spec = MAPPER.readTree(docsJson.body());
    assertTrue(spec.path("components").path("securitySchemes").has("BearerAuth"));
    assertTrue(spec.path("paths").has("/api/health"));
    assertTrue(spec.path("paths").has("/api/examples"));
    assertTrue(spec.path("paths").has("/api/examples/{id}"));
  }

  @Test
  void examplesCrudEndpointsWork() throws Exception {
    HttpResponse<String> createdRes =
        CLIENT.send(
            HttpRequest.newBuilder(URI.create(baseUrl + "/api/examples"))
                .header("Content-Type", "application/json")
                .POST(
                    HttpRequest.BodyPublishers.ofString(
                        "{\"title\":\"Integration Item\",\"description\":\"Created in test\"}"))
                .build(),
            HttpResponse.BodyHandlers.ofString());
    assertEquals(201, createdRes.statusCode());
    String id = MAPPER.readTree(createdRes.body()).path("data").path("id").asText();

    HttpResponse<String> getOne =
        CLIENT.send(
            HttpRequest.newBuilder(URI.create(baseUrl + "/api/examples/" + id)).GET().build(),
            HttpResponse.BodyHandlers.ofString());
    assertEquals(200, getOne.statusCode());
    assertEquals(
        "Integration Item", MAPPER.readTree(getOne.body()).path("data").path("title").asText());

    HttpResponse<String> patchRes =
        CLIENT.send(
            HttpRequest.newBuilder(URI.create(baseUrl + "/api/examples/" + id))
                .header("Content-Type", "application/json")
                .method(
                    "PATCH", HttpRequest.BodyPublishers.ofString("{\"title\":\"Updated Title\"}"))
                .build(),
            HttpResponse.BodyHandlers.ofString());
    assertEquals(200, patchRes.statusCode());
    assertEquals(
        "Updated Title", MAPPER.readTree(patchRes.body()).path("data").path("title").asText());

    HttpResponse<String> deleteRes =
        CLIENT.send(
            HttpRequest.newBuilder(URI.create(baseUrl + "/api/examples/" + id)).DELETE().build(),
            HttpResponse.BodyHandlers.ofString());
    assertEquals(200, deleteRes.statusCode());

    HttpResponse<String> afterDelete =
        CLIENT.send(
            HttpRequest.newBuilder(URI.create(baseUrl + "/api/examples/" + id)).GET().build(),
            HttpResponse.BodyHandlers.ofString());
    assertEquals(404, afterDelete.statusCode());
  }

  @Test
  void rateLimiterBlocksExcessRequests() throws Exception {
    EnvConfig strictConfig =
        EnvConfig.fromMap(
            Map.of(
                "APP_ENV", "test",
                "PORT", "3000",
                "APP_URL", "http://localhost:3000",
                "API_PREFIX", "/api",
                "SWAGGER_PATH", "/docs",
                "CORS_ORIGIN", "*",
                "RATE_LIMIT_MAX", "2",
                "RATE_LIMIT_WINDOW_MS", "60000"));
    Javalin strictApp = ServerFactory.create(strictConfig).start("127.0.0.1", 0);
    try {
      String url = "http://127.0.0.1:" + strictApp.port() + "/api/health";
      HttpRequest req = HttpRequest.newBuilder(URI.create(url)).GET().build();
      assertEquals(200, CLIENT.send(req, HttpResponse.BodyHandlers.ofString()).statusCode());
      assertEquals(200, CLIENT.send(req, HttpResponse.BodyHandlers.ofString()).statusCode());
      HttpResponse<String> third = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
      assertEquals(429, third.statusCode());
    } finally {
      strictApp.stop();
    }
  }
}
