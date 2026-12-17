package com.template.common.middleware;

import io.javalin.http.Handler;

/** Applies standard HTTP security response headers on all requests. */
public final class SecurityHeadersMiddleware {

  private SecurityHeadersMiddleware() {}

  /**
   * Before-filter setting defensive security headers.
   *
   * @param apiPrefix configured API path prefix (e.g., {@code /api})
   * @return Javalin {@link Handler}
   */
  public static Handler before(String apiPrefix) {
    return ctx -> {
      ctx.header("X-Content-Type-Options", "nosniff");
      ctx.header("X-Frame-Options", "DENY");
      ctx.header("Referrer-Policy", "strict-origin-when-cross-origin");
      ctx.header("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
      ctx.header("X-XSS-Protection", "0");
      if (ctx.path().startsWith(apiPrefix)) {
        ctx.header("Cache-Control", "no-store");
      }
    };
  }
}
