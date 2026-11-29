# SAHAYA backend

Spring Boot REST API for the SAHAYA Women Empowerment & Community Awareness
Platform. The backend targets Java 21 and uses Spring Boot 3.5, Maven,
PostgreSQL, Spring Data JPA, and Flyway.

## Requirements

- JDK 21
- PostgreSQL 15+
- Maven 3.9+ (or the included Maven Wrapper)

## Create and connect the database with pgAdmin

1. Connect to your PostgreSQL server in pgAdmin.
2. Right-click **Databases** and choose **Create > Database**.
3. Enter `sahaya` as the database name and save.
4. Create or choose a PostgreSQL role permitted to connect to `sahaya` and
   create/alter tables in its schema.
5. In the PowerShell terminal used to start the backend, set connection values:

   ```powershell
   $env:DB_URL = "jdbc:postgresql://localhost:5432/sahaya"
   $env:DB_USERNAME = "<your-postgres-role>"
   $env:DB_PASSWORD = "<your-postgres-password>"
   ```

The values are read from environment variables and are not stored in source.
On startup Flyway applies versioned migrations; Hibernate validates the schema
and does not create or alter production tables. To evolve a database, add a new
versioned file under `src/main/resources/db/migration`; do not edit an
already-applied migration. Spring SQL script initialization is disabled and
Flyway's destructive `clean` operation is disabled.

## Run and test

From the `backend` folder:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

The test profile uses H2 in PostgreSQL compatibility mode and runs Flyway
migrations. It does not need a local PostgreSQL server. The integration tests
exercise REST requests, validation, DTO responses, pagination, and relationship
checks. Set the PostgreSQL environment variables before starting the app to
verify the real database connection.

To confirm the live PostgreSQL connection after starting the application,
open another PowerShell terminal and run:

```powershell
Invoke-RestMethod http://localhost:8080/api/health
```

An available database returns `status: UP` and `database: UP`. If PostgreSQL
isn't reachable or the credentials are incorrect, the application reports a
startup error rather than falling back to an in-memory database.

## Authentication and authorization

The API uses stateless bearer tokens signed with HS256. Registration creates a
`COMMUNITY_MEMBER` account; clients cannot choose their own role. Passwords are
stored as BCrypt hashes and are never included in profile or token responses.
Access tokens expire after 15 minutes by default.

Before starting the backend, set a private JWT signing key in the same terminal.
Generate a cryptographically random 32-byte value and encode it as Base64; for
example, in PowerShell:

```powershell
$bytes = [byte[]]::new(32)
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
$env:JWT_ISSUER = "sahaya-api"
$env:JWT_ACCESS_TOKEN_TTL = "PT15M"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:5173"
```

Keep the generated key private, use a separate value per environment, and load
it from a managed secret store in deployed environments. The test profile
contains an isolated test-only key and must never be used for deployment.
`CORS_ALLOWED_ORIGINS` is a comma-separated allowlist; only list trusted
frontend origins. Cross-origin credentials are disabled because authentication
uses the `Authorization: Bearer ...` header.

Available authentication endpoints:

| Method and path | Access | Purpose |
|---|---|---|
| `POST /api/auth/register` | Public | Create a community-member account and receive a token |
| `POST /api/auth/login` | Public | Verify credentials and receive a token |
| `GET /api/auth/profile` | Authenticated | Read the current user's safe profile |
| `PUT /api/auth/profile` | Authenticated | Update the current user's name/email |
| `PUT /api/auth/password` | Authenticated | Change password; invalidates all existing tokens |
| `POST /api/auth/logout` | Authenticated | Revoke the current token |

Send the access token as `Authorization: Bearer <access-token>`. Logout records
the token ID in the database until its expiration, so it cannot be reused.
Password, email, activation, and role changes increment a token version to
invalidate previously issued tokens. Expired revocation records are periodically
cleaned up.

Only `ADMIN` can manage users, learning content, schemes, programs, and surveys.
`VOLUNTEER` and `ADMIN` can manage attendance. Members and volunteers can submit
their own survey responses, program registrations, feedback, and saved
resources; identity is taken from the authenticated token rather than a
client-supplied user ID.

To provision the first administrator, explicitly enable the bootstrap runner
and provide its credentials as environment variables:

```powershell
$env:APP_SECURITY_BOOTSTRAP_ADMIN_ENABLED = "true"
$env:SAHAYA_BOOTSTRAP_ADMIN_EMAIL = "admin@example.org"
$env:SAHAYA_BOOTSTRAP_ADMIN_PASSWORD = "<a-unique-strong-password>"
```

This creates an administrator only if that email does not exist. It will not
silently promote an existing account. Disable the bootstrap option after
initial provisioning and manage the account through protected administrative
operations.

## API overview

All collection endpoints are paginated (`page`, `size`, optional `sort`); page
size is capped at 100. Responses use DTOs rather than returning JPA entities.
Create endpoints return `201 Created` with a `Location` header; deletes return
`204 No Content`. Invalid request bodies return `400`, missing records return
`404`, and uniqueness/business-rule conflicts return `409`.

| Area | Endpoints |
|---|---|
| Health | `GET /api/health` (checks PostgreSQL with `SELECT 1`) |
| Users | `/api/users` |
| Learning categories | `/api/learning-categories` (seeded with SAHAYA's six topics) |
| Learning resources | `/api/learning-resources` |
| Learning progress | `GET` and `POST /api/learning-progress` (current user's completed resources) |
| Government schemes | `/api/government-schemes` (category, benefits, documents and application link) |
| Surveys | `/api/surveys`; nested `/api/surveys/{id}/questions` and `/api/surveys/{id}/responses` (published surveys/questions are readable; response analytics are admin-only) |
| Survey responses | `/api/survey-responses` |
| Community programs | `/api/community-programs` |
| Program registrations | `/api/program-registrations` |
| Attendance | `/api/attendance` |
| Feedback | `/api/feedback` |
| Saved resources | `/api/saved-resources` (members see only their own; administrators may filter by `userId`) |

Use the standard REST methods for each resource: `GET` collection/item,
`POST` collection, `PUT` item, and `DELETE` item. Survey responses are
write-once; they can be listed, retrieved, submitted to published surveys, and
deleted.

For learning completion, an authenticated client sends
`POST /api/learning-progress` with `{"resourceId":"<uuid>"}`. Repeating the
request is safe and returns the existing completion record. Survey questions
can include choices for `MULTIPLE_CHOICE` question types. Anonymous survey
responses store no respondent account link; a non-anonymous response requires
an authenticated account. Volunteers and administrators can access registration
rosters and mark attendance.

## Architecture

- `controller/` handles HTTP and status codes.
- `service/` and `service/impl/` hold business rules and transactions.
- `repository/` contains Spring Data persistence interfaces.
- `entity/` models the database tables and relationships.
- `dto/` defines validated API requests and response shapes.
- `mapper/` maps entities to API DTOs.
- `exception/` translates expected errors into RFC 9457 Problem Details.
- `config/` and `util/` configure shared API behavior.
- `security/` validates JWTs against account status, token version, and
  revocation state, and applies role-based access rules.

The automated integration suite uses H2 and covers persistence/API behavior,
registration, BCrypt hashing, login, profile access, logout revocation, CORS,
and administrator-only operations. It does not prove connectivity to a live
PostgreSQL instance; set the `DB_*` values and call `/api/health` to validate
your PostgreSQL connection.

## Production

See the repository's [deployment guide](../docs/DEPLOYMENT.md),
[environment variable reference](../docs/ENVIRONMENT.md),
[database guide](../docs/DATABASE.md), and [API documentation](../docs/API.md).
The `prod` profile requires explicit PostgreSQL credentials, JWT key, and
trusted CORS origins; use `SPRING_PROFILES_ACTIVE=prod`. The backend Dockerfile
runs `mvn verify` before packaging the executable JAR.
