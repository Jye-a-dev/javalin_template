package com.template.common.middleware;

import com.template.common.exception.TooManyRequestsException;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/** Thread-safe in-memory sliding-window rate limiter middleware keyed by client IP. */
public final class RateLimitMiddleware {

  private static final int CLEANUP_THRESHOLD = 10_000;

  private final int maxRequests;
  private final long windowMs;
  private final ConcurrentHashMap<String, Deque<Long>> buckets = new ConcurrentHashMap<>();

  /**
   * Creates a {@link RateLimitMiddleware}.
   *
   * @param maxRequests maximum requests allowed per window
   * @param windowMs sliding window duration in milliseconds
   */
  public RateLimitMiddleware(int maxRequests, long windowMs) {
    if (maxRequests <= 0) {
      throw new IllegalArgumentException("maxRequests must be > 0");
    }
    if (windowMs <= 0) {
      throw new IllegalArgumentException("windowMs must be > 0");
    }
    this.maxRequests = maxRequests;
    this.windowMs = windowMs;
  }

  /**
   * Returns a Javalin before-handler enforcing the sliding-window rate limit.
   *
   * @return Javalin {@link Handler}
   */
  public Handler handler() {
    return this::handle;
  }

  private void handle(Context ctx) {
    String clientKey = resolveClientIp(ctx);
    long now = System.currentTimeMillis();
    long windowStart = now - windowMs;

    if (buckets.size() > CLEANUP_THRESHOLD) {
      evictExpiredBuckets(windowStart);
    }

    Deque<Long> timestamps = buckets.computeIfAbsent(clientKey, k -> new ArrayDeque<>());
    int remaining;
    long resetEpochSeconds;
    boolean allowed;

    synchronized (timestamps) {
      while (!timestamps.isEmpty() && timestamps.peekFirst() <= windowStart) {
        timestamps.pollFirst();
      }
      if (timestamps.size() < maxRequests) {
        timestamps.addLast(now);
        allowed = true;
        remaining = Math.max(0, maxRequests - timestamps.size());
      } else {
        allowed = false;
        remaining = 0;
      }
      long oldest = timestamps.isEmpty() ? now : timestamps.peekFirst();
      resetEpochSeconds = (oldest + windowMs) / 1000L;
    }

    ctx.header("X-RateLimit-Limit", String.valueOf(maxRequests));
    ctx.header("X-RateLimit-Remaining", String.valueOf(remaining));
    ctx.header("X-RateLimit-Reset", String.valueOf(resetEpochSeconds));

    if (!allowed) {
      throw new TooManyRequestsException("Rate limit exceeded. Please retry later.");
    }
  }

  private void evictExpiredBuckets(long windowStart) {
    buckets
        .entrySet()
        .removeIf(entry -> {
          Deque<Long> deque = entry.getValue();
          synchronized (deque) {
            while (!deque.isEmpty() && deque.peekFirst() <= windowStart) {
              deque.pollFirst();
            }
            return deque.isEmpty();
          }
        });
  }

  private static String resolveClientIp(Context ctx) {
    String forwarded = ctx.header("X-Forwarded-For");
    if (forwarded != null && !forwarded.isBlank()) {
      return forwarded.split(",")[0].trim();
    }
    return ctx.ip();
  }
}
