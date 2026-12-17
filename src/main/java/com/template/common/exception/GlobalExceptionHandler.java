package com.template.common.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.template.common.dto.ApiResponse;
import io.javalin.config.RoutesConfig;
import io.javalin.http.HttpResponseException;
import io.javalin.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Registers global exception and HTTP error handlers on Javalin routes. */
public final class GlobalExceptionHandler {

  private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  private GlobalExceptionHandler() {}

  /**
   * Registers all global exception handlers.
   *
   * @param routes Javalin routes configuration
   */
  public static void register(RoutesConfig routes) {
    routes.exception(
        ApiException.class,
        (ex, ctx) -> {
          LOG.warn(
              "API exception: status={}, message={}", ex.getStatus().getCode(), ex.getMessage());
          ctx.status(ex.getStatus()).json(ApiResponse.error(ex.getMessage()));
        });

    routes.exception(
        HttpResponseException.class,
        (ex, ctx) -> {
          LOG.warn("HTTP exception: status={}, message={}", ex.getStatus(), ex.getMessage());
          ctx.status(ex.getStatus()).json(ApiResponse.error(ex.getMessage()));
        });

    routes.exception(
        IllegalArgumentException.class,
        (ex, ctx) -> {
          LOG.warn("Invalid argument: {}", ex.getMessage());
          ctx.status(HttpStatus.BAD_REQUEST).json(ApiResponse.error(ex.getMessage()));
        });

    routes.exception(
        JsonProcessingException.class,
        (ex, ctx) -> {
          LOG.warn("Malformed JSON payload: {}", ex.getOriginalMessage());
          ctx.status(HttpStatus.BAD_REQUEST).json(ApiResponse.error("Invalid JSON request body"));
        });

    routes.exception(
        Exception.class,
        (ex, ctx) -> {
          LOG.error("Unhandled server exception", ex);
          ctx.status(HttpStatus.INTERNAL_SERVER_ERROR)
              .json(ApiResponse.error("Internal server error"));
        });

    routes.error(
        HttpStatus.NOT_FOUND.getCode(),
        ctx -> {
          if (ctx.result() == null) {
            ctx.json(ApiResponse.error("Route not found: " + ctx.path()));
          }
        });
  }
}
