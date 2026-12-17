package com.template;

import com.template.config.EnvConfig;
import io.javalin.Javalin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Thin application entrypoint. */
public final class App {

  private static final Logger LOG = LoggerFactory.getLogger(App.class);

  private App() {}

  /**
   * Application main entrypoint.
   *
   * @param args CLI arguments
   */
  public static void main(String[] args) {
    EnvConfig envConfig = EnvConfig.load();
    Javalin app = ServerFactory.create(envConfig);

    Runtime.getRuntime()
        .addShutdownHook(
            new Thread(
                () -> {
                  LOG.info("Shutting down Javalin server...");
                  app.stop();
                },
                "javalin-shutdown"));

    app.start("0.0.0.0", envConfig.port());
    LOG.info(
        "Server started: env={}, port={}, url={}, swagger={}{}",
        envConfig.appEnv(),
        app.port(),
        envConfig.appUrl(),
        envConfig.appUrl(),
        envConfig.swaggerPath());
  }
}
