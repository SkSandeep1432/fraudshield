# FraudShield — Backend Service

A Spring Boot backend for detecting and managing fraudulent insurance claims. It provides endpoints to ingest claims, define fraud rules, compute risk scores, manage investigative cases, generate fraud reports, and handle user authentication.

## High-level architecture

- Spring Boot application (Maven)
- Layers:
  - Controllers: expose REST endpoints
  - Services: business logic and orchestration
  - Repositories: Spring Data JPA interfaces to the database
  - Entities: JPA entities representing DB tables
  - DTOs: request/response shapes used by controllers
  - Security: JWT-based authentication and role-based authorization

## Main modules and purpose

### Controllers (REST endpoints)
- `ClaimController` (`/claim`)
  - GET `/claim` — list all claims
  - POST `/claim/upload` — upload claims via Excel (multipart) (ADMIN)
  - DELETE `/claim/{claimId}` — delete a claim

- `FraudRuleController` (`/rules`)
  - POST `/rules` — add a fraud rule
  - GET `/rules` — list rules
  - PATCH `/rules/{id}` — patch rule (threshold or blocked hospitals)
  - POST `/rules/apply` — apply rules to NEW claims (runs rule engine)
  - GET `/rules/violation` — list rule violations

- `FraudReportController`
  - GET `/fraud-report` — generate an aggregated fraud report (ADMIN)

- `ClaimCaseController` (`/cases`)
  - GET `/cases` — list all investigative cases (ADMIN)
  - GET `/cases/investigator/{id}` — cases for a specific investigator (INVESTIGATOR)
  - POST `/cases/create` — create cases for high-risk claims (ADMIN)
  - PATCH `/cases/{caseId}/assign/{investigatorId}` — assign investigator (ADMIN)
  - PATCH `/cases/{caseId}/investigate` — update investigation result (INVESTIGATOR)

- `UserController`
  - POST `/auth/register` — register a new user
  - POST `/auth/login` — login and receive JWT
  - GET `/users/invest` — list investigators (ADMIN)
  - GET `/auth` — a simple hello endpoint

- `RiskScoreController` (`/risk-score`)
  - GET `/risk-score` — list risk scores
  - POST `/risk-score/generate` — analyze new claims and create risk scores

### Services (business logic)
- `ClaimService` / `ClaimServiceImpl` — ingestion, validation, deletion of claims, Excel parsing
- `FraudRuleService` / `FraudRuleServiceImpl` — manage fraud rules and the rule application logic
- `RiskScoreService` / `RiskScoreServiceImpl` — analyze claim history and produce risk scores
- `FraudReportService` / `FraudReportServiceImpl` — generate aggregated metrics and trends
- `ClaimCaseService` / `ClaimCaseServiceImpl` — create and manage investigative cases
- `UserService` / `UserServiceImpl` — user registration, authentication bridge to JWT

Services orchestrate repositories and transform entities to DTOs for controllers.

### Repositories
Spring Data JPA repositories under `repository` provide data access methods:
- `ClaimRepository`
- `ClaimCaseRepository`
- `FraudRuleRepository`
- `RiskScoreRepository`
- `RuleViolationRepository`
- `UserRepository`

These expose custom queries (e.g., findByStatus, existsByClaim_ClaimId) used by services.

### Entities
JPA entities live in `entity` and include:
- `Claim`, `ClaimCase`, `FraudRule`, `RiskScore`, `RuleViolation`, `User`, `FraudMetric` etc.

### DTOs
Request and response DTOs exist under `dto/requestDto` and `dto/responseDto`. They define the shapes used by controllers (login responses, claim upload status, risk score responses, etc.).

### Security
- JWT-based auth is implemented (`security/JwtUtil`, `security/JwtAuthenticationFilter`, `security/SecurityConfig`).
- The controllers use `@PreAuthorize` for role-based access (roles like `ADMIN`, `INVESTIGATOR`).

## Configuration & Database
- Main configuration: `src/main/resources/application.properties`
  - Uses MySQL by default (jdbc:mysql://localhost:3306/fraudshield_db)
  - Hibernate `ddl-auto=update`
  - SQL init is disabled in the properties (`spring.sql.init.mode=never`)
- There are `schema.sql` and `data.sql` files in `src/main/resources` (project includes defaults/sample data).

If you run locally, ensure a MySQL instance is available and `application.properties` credentials are correct.

## Logging
- SLF4J (Logger + LoggerFactory) is used across controllers and services for structured logging. Use the logging level configuration in your runtime (e.g., `application.properties` or external logback configuration) to control output.

## Build & Run
Requirements:
- Java 17+ (or project JDK configured in `pom.xml`)
- Maven
- MySQL (or update `application.properties` to use an embedded DB)

From project root (PowerShell):

```powershell
cd 'C:\Users\2457295\Downloads\FraudShield\FraudShield'
# Build (skip tests for a quick compile)
.\mvnw.cmd -DskipTests package

# Run
.\mvnw.cmd spring-boot:run
```

Or run the generated jar:

```powershell
java -jar target/*.jar
```

## Tests
Run unit/integration tests with:

```powershell
.\mvnw.cmd test
```

## Developer notes & next steps
- Currently some classes contain `System.out.println` debug lines — consider replacing all with `logger.debug` (this was partially done).
- The rule-application logic in `FraudRuleServiceImpl` and risk-scoring algorithm in `RiskScoreServiceImpl` are central to fraud detection; they are a good place to add more metrics and tests.
- Consider adding an OpenAPI/Swagger definition for easier API exploration.
- Add integration tests that run against an in-memory DB (H2) and seed data to validate the main flows (ingest -> rule apply -> risk scoring -> cases).

## Where to look in the codebase
- Controllers: `src/main/java/com/security/FraudShield/controller`
- Services: `src/main/java/com/security/FraudShield/service` and `service/impl`
- Repositories: `src/main/java/com/security/FraudShield/repository`
- Entities: `src/main/java/com/security/FraudShield/entity`
- Security: `src/main/java/com/security/FraudShield/security`
- SQL: `src/main/resources/schema.sql`, `src/main/resources/data.sql`
