# Javalin Template — Java 21 & Javalin 7 REST API

Template khởi tạo dịch vụ REST API chuẩn Production với **Java 21 LTS** và **Javalin 7.3.0**, áp dụng kiến trúc **Package-by-Feature**, sinh tài liệu **OpenAPI 3.1 + Swagger UI** tại compile-time, logging JSON có cấu trúc kèm `X-Request-ID`, và đầy đủ công cụ kiểm soát chất lượng cho cả làm việc solo lẫn team.

## Công nghệ & Phiên bản chính

| Thành phần | Phiên bản | Vai trò |
| :--- | :--- | :--- |
| Java LTS | `21` (`.java-version`) | Record DTO/Model, Virtual Threads ready |
| Javalin | `7.3.0` | Web framework gọn nhẹ trên Jetty 12 (`jakarta.*`) |
| OpenAPI & Swagger | `7.3.0` | `javalin-openapi-plugin`, `javalin-swagger-plugin`, `openapi-annotation-processor` |
| Jackson | `2.21.0` | `jackson-databind` + `jackson-datatype-jsr310` (ISO-8601 UTC) |
| dotenv-java | `3.3.0` | Đọc `.env` và validate fail-fast qua `EnvConfig` |
| Logback + Logstash | `1.5.18` / `8.0` | Structured JSON logging kèm MDC `requestId` |
| JUnit Jupiter | `5.12.1` | Unit test & HTTP integration test |
| Spotless / Checkstyle | `3.12.0` / `14.5.0` | Google Java Format & Checkstyle (`maven-checkstyle-plugin 3.6.0`) |
| Husky / lint-staged / Commitlint | `9.1.7` / `17.7.0` / `21.3.0` | Git hooks & chuẩn hóa Conventional Commits |

## Bắt đầu nhanh (Quick Start)

1. **Cài đặt JDK 21** (script `scripts/run.mjs` tự động dò tìm JDK 21 nếu `JAVA_HOME` chưa trỏ tới bản 21) và **Node.js >= 20**.
2. **Tạo file môi trường & cài đặt tooling:**

```bash
cp .env.example .env
npm install
```

3. **Chạy môi trường phát triển:**

```bash
npm run dev
```

4. **Build uber-JAR và chạy Production:**

```bash
npm run build
npm start
```

5. **Truy cập dịch vụ:**
   - Health Check: `http://localhost:3000/api/health`
   - Swagger UI (hỗ trợ nút **Authorize** với `BearerAuth`): `http://localhost:3000/docs`
   - OpenAPI 3.1 JSON Spec: `http://localhost:3000/docs-json`

## Biến môi trường (`.env`)

Biến môi trường của hệ điều hành (`process.env`) luôn được ưu tiên cao hơn `.env`. Server tự động bind `0.0.0.0` và kiểm tra hợp lệ fail-fast khi khởi động.

| Biến | Mặc định | Mô tả |
| :--- | :--- | :--- |
| `APP_ENV` | `development` | Môi trường chạy: `development`, `staging`, `production`, `test` |
| `PORT` | `3000` | Cổng HTTP server lắng nghe (`1`–`65535`) |
| `APP_URL` | `http://localhost:3000` | URL công khai hiển thị trong OpenAPI Server |
| `API_PREFIX` | `/api` | Tiền tố chung cho các endpoint API (bắt đầu bằng `/`) |
| `SWAGGER_PATH` | `/docs` | Đường dẫn Swagger UI (spec JSON nằm tại `<SWAGGER_PATH>-json`) |
| `CORS_ORIGIN` | `*` | `*` cho tất cả origin hoặc danh sách phân tách bằng dấu phẩy |
| `RATE_LIMIT_MAX` | `100` | (Tuỳ chọn) Số request tối đa mỗi IP trong một cửa sổ trượt |
| `RATE_LIMIT_WINDOW_MS` | `60000` | (Tuỳ chọn) Độ dài cửa sổ trượt tính bằng mili-giây |

## Cấu trúc thư mục & Phân tầng kiến trúc

```text
javalin_template/
├── .github/pull_request_template.md
├── .husky/                         # pre-commit (lint-staged + type-check), commit-msg
├── .vscode/                        # Cấu hình formatOnSave & extension khuyến nghị
├── scripts/run.mjs                 # Cross-platform wrapper (mvnw.cmd / ./mvnw + JDK 21)
├── src/main/java/com/template/
│   ├── App.java                    # Entrypoint mỏng: load EnvConfig, start & shutdown hook
│   ├── ServerFactory.java          # Lắp ráp Javalin 7, OpenAPI, CORS, middleware & routes
│   ├── config/
│   │   └── EnvConfig.java          # Fail-fast validation cho biến môi trường
│   ├── common/
│   │   ├── dto/ApiResponse.java    # Envelope chuẩn { success, data, message, timestamp }
│   │   ├── exception/              # ApiException & GlobalExceptionHandler
│   │   ├── middleware/             # RequestId (MDC), SecurityHeaders, RateLimit (sliding window)
│   │   └── openapi/                # OpenApiConfig (Swagger UI /docs + BearerAuth)
│   └── modules/
│       ├── health/                 # GET /api/health
│       └── example/                # CRUD /api/examples (controllers, services, dto, models)
└── src/test/java/com/template/     # Unit & Integration tests (JUnit 5)
```

- **Controller (`controllers/`)**: Chỉ đọc/validate request HTTP, gọi service và trả về `ApiResponse<T>`; mọi endpoint đều phải gắn `@OpenApi`.
- **Service (`services/`)**: Chứa business logic và thao tác dữ liệu, độc lập với HTTP `Context`.
- **DTO & Model (`dto/`, `models/`)**: Dùng Java `record` bất biến; validation nằm gọn trong DTO.

## Danh sách npm scripts

| Lệnh | Tác dụng |
| :--- | :--- |
| `npm run dev` | Compile và chạy ứng dụng ở chế độ phát triển (`mvnw compile exec:java`) |
| `npm run build` | Chạy toàn bộ test và đóng gói uber-JAR tại `target/javalin-template.jar` |
| `npm start` | Khởi chạy uber-JAR đã build (`java -jar target/javalin-template.jar`) |
| `npm test` | Chạy unit test & integration test với JUnit 5 |
| `npm run type-check` | Biên dịch Java 21 + sinh schema OpenAPI tại compile-time (`test-compile`) |
| `npm run lint` | Kiểm tra định dạng Spotless và quy tắc Checkstyle |
| `npm run format` | Tự động format mã nguồn Java theo Google Java Format |

## Quy chuẩn Git Commit (Conventional Commits)

Mỗi commit được kiểm tra tự động qua Husky + Commitlint (`commitlint.config.mjs`):

```text
<type>(<scope>): <mô tả ngắn gọn>
```

Các `type` phổ biến: `feat`, `fix`, `refactor`, `docs`, `test`, `chore`, `ci`. Ví dụ: `feat(example): add pagination to list examples`.
