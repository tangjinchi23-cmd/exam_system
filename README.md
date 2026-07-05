# Smart Exam System — Backend

An AI-powered online examination platform backend built with Spring Boot 3. It provides a complete set of RESTful APIs for question banks, paper composition, online exams with AI grading, learning videos, and system content management.

## Features

- **Question management** — CRUD for multiple choice, true/false, and short answer questions; multi-condition paginated queries; category management; popular-question ranking backed by Redis.
- **Batch question operations** — Excel import (with a downloadable template) and **AI question generation** via the Kimi (Moonshot) API.
- **Paper management** — manual paper composition and **AI smart paper composition** based on configurable rules (question type, category, count, score).
- **Online exams** — start an exam, submit answers, and **AI automatic grading** (objective questions scored directly, short answers graded by the AI model) with an AI-generated overall assessment.
- **Exam records & rankings** — exam result storage, detailed answer records, and score leaderboards.
- **Videos** — user-side browsing/viewing/liking/submission and admin-side upload/review/statistics, with hierarchical video categories.
- **System content** — home page banners and system announcements (notices).
- **File storage** — object storage via MinIO, plus local file access.
- **API documentation** — interactive docs powered by Knife4j / OpenAPI 3.

## Tech stack

| Area | Technology |
| --- | --- |
| Language / Runtime | Java 17 |
| Framework | Spring Boot 3.0.5 |
| Persistence | MyBatis-Plus 3.5.3, MySQL 8 |
| Cache | Redis (Spring Data Redis), Redisson |
| Object storage | MinIO |
| AI | Kimi / Moonshot API (via Spring WebFlux `WebClient`) |
| API docs | Knife4j (OpenAPI 3, Jakarta) |
| Utilities | Lombok, Apache POI (Excel), Fastjson |
| Build | Maven |

## Project structure

```
src/main/java/com/atguigu/exam
├── config/            # OpenAPI/Knife4j, MinIO, MyBatis-Plus, Redis, WebClient configuration
├── controller/        # REST controllers (questions, papers, exams, videos, banners, notices, stats, files)
├── entity/            # Database entities (MyBatis-Plus models)
├── vo/                # Request/response value objects (DTOs)
├── mapper/            # MyBatis-Plus mappers
├── service/           # Service interfaces
│   └── impl/          # Service implementations (business logic, AI integration)
├── utils/             # Redis, Excel, and IP utilities
├── common/            # Unified Result wrapper and cache constants
└── ExceptionHandlers/ # Global exception handling
```

## Getting started

### Prerequisites

- JDK 17+
- MySQL 8
- Redis
- MinIO (for file/video upload features)
- A Kimi (Moonshot) API key (for AI question generation and grading)

### Configuration

Create `src/main/resources/application.yml` and provide your own credentials. For example:

```yaml
server:
  port: 8080
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/exam_system_new?useUnicode=true&characterEncoding=utf-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=GMT%2b8
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
minio:
  endpoint: http://localhost:9000
  access-key: your_access_key
  secret-key: your_secret_key
  bucket-name: system-exam
kimi:
  api:
    base-url: https://api.moonshot.cn/v1/chat/completions
    api-key: your_kimi_api_key
    model: moonshot-v1-32k
    max-tokens: 4096
    temperature: 0.3
```

> **Note:** `application.yml` holds secrets (database password, API keys) and is intentionally not committed to version control. Keep it out of source control in your own setup as well.

### Build & run

```bash
# Compile
mvn clean compile

# Package an executable JAR
mvn package -DskipTests

# Run
java -jar target/exam_system_online_server-1.0-SNAPSHOT.jar
```

The application starts on port `8080` by default.

### API documentation

Once running, open the Knife4j UI:

```
http://localhost:8080/doc.html
```

APIs are grouped as: User Information Management, Question Information Management, Exam Information Management, Video Information Management, System Information Management, and Other Content Management.

## License

This project is provided for learning and demonstration purposes.
