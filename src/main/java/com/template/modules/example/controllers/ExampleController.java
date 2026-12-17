package com.template.modules.example.controllers;

import com.template.common.dto.ApiResponse;
import com.template.common.exception.BadRequestException;
import com.template.common.openapi.OpenApiConfig;
import com.template.modules.example.dto.CreateExampleRequest;
import com.template.modules.example.dto.ExampleResponse;
import com.template.modules.example.dto.UpdateExampleRequest;
import com.template.modules.example.services.ExampleService;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiParam;
import io.javalin.openapi.OpenApiRequestBody;
import io.javalin.openapi.OpenApiResponse;
import io.javalin.openapi.OpenApiSecurity;
import java.util.List;

/** HTTP controller exposing CRUD endpoints for {@code /api/examples}. */
public final class ExampleController {

  private final ExampleService exampleService;

  /**
   * Creates an {@link ExampleController}.
   *
   * @param exampleService domain service
   */
  public ExampleController(ExampleService exampleService) {
    this.exampleService = exampleService;
  }

  /**
   * Lists all examples.
   *
   * @param ctx Javalin request context
   */
  @OpenApi(
      path = "/api/examples",
      methods = HttpMethod.GET,
      summary = "List all examples",
      description = "Returns all stored example resources sorted by creation time.",
      tags = {"Examples"},
      security = {@OpenApiSecurity(name = OpenApiConfig.BEARER_AUTH_SCHEME)},
      responses = {
        @OpenApiResponse(
            status = "200",
            description = "Examples retrieved successfully",
            content = {@OpenApiContent(from = ApiResponse.class)})
      })
  public void getAll(Context ctx) {
    List<ExampleResponse> items = exampleService.findAll();
    ctx.json(ApiResponse.ok(items, "Examples retrieved successfully"));
  }

  /**
   * Retrieves one example by ID.
   *
   * @param ctx Javalin request context
   */
  @OpenApi(
      path = "/api/examples/{id}",
      methods = HttpMethod.GET,
      summary = "Get example by ID",
      description = "Returns a single example resource matching the provided ID.",
      tags = {"Examples"},
      security = {@OpenApiSecurity(name = OpenApiConfig.BEARER_AUTH_SCHEME)},
      pathParams = {
        @OpenApiParam(
            name = "id",
            description = "Example unique identifier",
            required = true,
            example = "ex-1")
      },
      responses = {
        @OpenApiResponse(
            status = "200",
            description = "Example retrieved successfully",
            content = {@OpenApiContent(from = ApiResponse.class)}),
        @OpenApiResponse(
            status = "404",
            description = "Example not found",
            content = {@OpenApiContent(from = ApiResponse.class)})
      })
  public void getById(Context ctx) {
    String id = ctx.pathParam("id");
    ExampleResponse item = exampleService.findById(id);
    ctx.json(ApiResponse.ok(item, "Example retrieved successfully"));
  }

  /**
   * Creates a new example resource.
   *
   * @param ctx Javalin request context
   */
  @OpenApi(
      path = "/api/examples",
      methods = HttpMethod.POST,
      summary = "Create a new example",
      description = "Validates and stores a new example resource.",
      tags = {"Examples"},
      security = {@OpenApiSecurity(name = OpenApiConfig.BEARER_AUTH_SCHEME)},
      requestBody =
          @OpenApiRequestBody(
              required = true,
              description = "Example creation payload",
              content = {@OpenApiContent(from = CreateExampleRequest.class)}),
      responses = {
        @OpenApiResponse(
            status = "201",
            description = "Example created successfully",
            content = {@OpenApiContent(from = ApiResponse.class)}),
        @OpenApiResponse(
            status = "400",
            description = "Validation failed",
            content = {@OpenApiContent(from = ApiResponse.class)})
      })
  public void create(Context ctx) {
    CreateExampleRequest body = parseBody(ctx, CreateExampleRequest.class);
    ExampleResponse created = exampleService.create(body);
    ctx.status(HttpStatus.CREATED).json(ApiResponse.ok(created, "Example created successfully"));
  }

  /**
   * Partially updates an existing example resource.
   *
   * @param ctx Javalin request context
   */
  @OpenApi(
      path = "/api/examples/{id}",
      methods = HttpMethod.PATCH,
      summary = "Update an existing example",
      description = "Applies partial updates to an existing example resource.",
      tags = {"Examples"},
      security = {@OpenApiSecurity(name = OpenApiConfig.BEARER_AUTH_SCHEME)},
      pathParams = {
        @OpenApiParam(
            name = "id",
            description = "Example unique identifier",
            required = true,
            example = "ex-1")
      },
      requestBody =
          @OpenApiRequestBody(
              required = true,
              description = "Partial update payload",
              content = {@OpenApiContent(from = UpdateExampleRequest.class)}),
      responses = {
        @OpenApiResponse(
            status = "200",
            description = "Example updated successfully",
            content = {@OpenApiContent(from = ApiResponse.class)}),
        @OpenApiResponse(
            status = "400",
            description = "Validation failed",
            content = {@OpenApiContent(from = ApiResponse.class)}),
        @OpenApiResponse(
            status = "404",
            description = "Example not found",
            content = {@OpenApiContent(from = ApiResponse.class)})
      })
  public void update(Context ctx) {
    String id = ctx.pathParam("id");
    UpdateExampleRequest body = parseBody(ctx, UpdateExampleRequest.class);
    ExampleResponse updated = exampleService.update(id, body);
    ctx.json(ApiResponse.ok(updated, "Example updated successfully"));
  }

  /**
   * Deletes an existing example resource.
   *
   * @param ctx Javalin request context
   */
  @OpenApi(
      path = "/api/examples/{id}",
      methods = HttpMethod.DELETE,
      summary = "Delete an example",
      description = "Removes an example resource by ID.",
      tags = {"Examples"},
      security = {@OpenApiSecurity(name = OpenApiConfig.BEARER_AUTH_SCHEME)},
      pathParams = {
        @OpenApiParam(
            name = "id",
            description = "Example unique identifier",
            required = true,
            example = "ex-1")
      },
      responses = {
        @OpenApiResponse(
            status = "200",
            description = "Example deleted successfully",
            content = {@OpenApiContent(from = ApiResponse.class)}),
        @OpenApiResponse(
            status = "404",
            description = "Example not found",
            content = {@OpenApiContent(from = ApiResponse.class)})
      })
  public void delete(Context ctx) {
    String id = ctx.pathParam("id");
    exampleService.delete(id);
    ctx.json(ApiResponse.ok(null, "Example deleted successfully"));
  }

  private static <T> T parseBody(Context ctx, Class<T> type) {
    String raw = ctx.body();
    if (raw == null || raw.isBlank()) {
      throw new BadRequestException("Request body must not be empty");
    }
    try {
      return ctx.bodyAsClass(type);
    } catch (Exception ex) {
      throw new BadRequestException("Invalid JSON request body");
    }
  }
}
