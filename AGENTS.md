# AGENTS.md — Javalin 7 + Java 21 Project Rules

## Architecture & Conventions
- **Java 21 LTS**: Use `record` for immutable DTOs, models, and config (`EnvConfig`, `ApiResponse`). Prefer `var` only when the concrete type is obvious.
- **Javalin 7 Upfront Config**: Register all plugins, CORS, middlewares, exception handlers, and routes inside `Javalin.create(config -> ...)` via `ServerFactory`. Never call `app.get(...)` or `app.exception(...)` after creation.
- **Package-by-Feature**: Keep `App.java` thin (`EnvConfig.load()` + `ServerFactory.create()`). Put cross-cutting utilities in `common/` and features in `modules/<feature>/` (`controllers/`, `services/`, `dto/`, `models/`, `<Feature>Routes.java`).
- **Controller -> Service Separation**: Controllers only parse/validate HTTP input and return `ApiResponse<T>` envelopes; business logic and thread-safe state live in `services/`.
- **DTO Validation**: Validate request payloads inside DTO `record` methods and throw `BadRequestException` on invalid input.
- **Fail-Fast Config**: Read config exclusively through `EnvConfig` (process env overrides `.env`). Never scatter `System.getenv()` calls across modules.
- **Consistent Responses**: Return `ApiResponse<T>` (`{ success, data, message, timestamp }`) for every endpoint and global error handler.
- **Security & Observability**: Keep `RequestIdMiddleware` (MDC `requestId`), `SecurityHeadersMiddleware`, and `RateLimitMiddleware` enabled before feature routes.

## Mandatory OpenAPI 3.1 Annotations
- **Every endpoint MUST have `@OpenApi`** (`io.javalin.openapi.*`) specifying `path`, `methods`, `summary`, `tags`, `responses`, and `requestBody`/`pathParams`/`queryParams` as applicable.
- Protected or mutating endpoints must declare `security = {@OpenApiSecurity(name = "BearerAuth")}`.
- Use compile-time `openapi-annotation-processor`; verify `/docs` and `/docs-json` after adding or modifying routes.

## Strictly Forbidden
- **NO `javax.*` imports**: Javalin 7 runs on Jetty 12 / Jakarta EE 10 (use `jakarta.*` if servlet types are ever needed; prefer Javalin `Context`).
- **NO legacy Swagger 1/2**: Never add `io.swagger.*`, Springfox, or runtime reflection Swagger scanners.
- **NO monolithic `Main.java`**: Never dump routes, business logic, or exception handling into `App.java`.
- **NO `System.out.println`**: Always use SLF4J (`LoggerFactory.getLogger(...)`) so logs emit structured JSON with `X-Request-ID` MDC context.
- **NO committing `.env`**: Only commit `.env.example`; keep `PORT=3000` in `.env` and `.env.example`.

## Verification & Testing
- Follow Google Java Format (2-space indent, 100-char line limit) and keep methods small with early returns.
- Write concise Javadoc on public classes, records, and methods; avoid wildcard imports (`import ...*`).
- Write JUnit 5 unit tests for services/config and HTTP integration tests for every new route.
- Format code: `npm run format` (Spotless Google Java Format)
- Type-check & OpenAPI compile: `npm run type-check`
- Lint & style check: `npm run lint` (Spotless + Checkstyle)
- Full build & tests: `npm run build`
