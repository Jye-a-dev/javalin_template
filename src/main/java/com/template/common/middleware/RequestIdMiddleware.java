package com.template.common.middleware;

import io.javalin.http.Handler;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/** Propagates {@code X-Request-ID} headers, populates SLF4J MDC, and logs HTTP access metrics. */
public final class RequestIdMiddleware {

  public static final String REQUEST_ID_HEADER = "X-Request-ID";
  private static final String START_NANOS_ATTR = "requestStartNanos";
  private static final Logger LOG = LoggerFactory.getLogger(RequestIdMiddleware.class);

  private RequestIdMiddleware() {}

  /**
   * Before-filter that attaches or generates {@code X-Request-ID} and populates logging MDC.
   *
   * @return Javalin {@link Handler}
   */
  public static Handler before() {
    return ctx -> {
      String incomingId = ctx.header(REQUEST_ID_HEADER);
      String requestId =
          (incomingId != null && !incomingId.isBlank())
              ? incomingId.trim()
              : UUID.randomUUID().toString();

      ctx.header(REQUEST_ID_HEADER, requestId);
      ctx.attribute(START_NANOS_ATTR, System.nanoTime());

      MDC.put("requestId", requestId);
      MDC.put("method", ctx.method().name());
      MDC.put("path", ctx.path());
    };
  }

  /**
   * After-filter that logs completed HTTP requests and clears SLF4J MDC.
   *
   * @return Javalin {@link Handler}
   */
  public static Handler after() {
    return ctx -> {
      try {
        Long startNanos = ctx.attribute(START_NANOS_ATTR);
        long durationMs = startNanos != null ? (System.nanoTime() - startNanos) / 1_000_000L : -1L;
        LOG.info(
            "HTTP {} {} -> {} ({} ms)",
            ctx.method().name(),
            ctx.path(),
            ctx.status().getCode(),
            durationMs);
      } finally {
        MDC.clear();
      }
    };
  }
}
