# PostgreSQL setup

The backend uses PostgreSQL, Spring Data JPA, and Flyway. Flyway owns schema
creation and upgrades; Hibernate validates the resulting schema with
`ddl-auto=validate`. SQL initialization is disabled and Flyway's destructive
`clean` operation is disabled.

## Local PostgreSQL with pgAdmin

1. Connect to your PostgreSQL server in pgAdmin.
2. Right-click **Databases > Create > Database** and name it `sahaya`.
3. Create a dedicated login role or choose a role with permission to create and
   alter objects in the target schema.
4. In the same PowerShell terminal from which you run the backend, set:

   ```powershell
   $env:DB_URL = "jdbc:postgresql://localhost:5432/sahaya"
   $env:DB_USERNAME = "<database-role>"
   $env:DB_PASSWORD = "<database-password>"
   $env:CORS_ALLOWED_ORIGINS = "http://localhost:5173"
   ```

5. Generate and set `JWT_SECRET_BASE64` as explained in
   [`ENVIRONMENT.md`](./ENVIRONMENT.md).
6. Start the API from `backend/` with `.\mvnw.cmd spring-boot:run`.
7. Confirm `http://localhost:8080/api/health` returns HTTP 200 and the database
   reports `UP`. Inspect backend logs if migration or schema validation fails.

## Managed PostgreSQL (Neon)

1. Create a database and least-privilege app role in Neon.
2. Use the pooled connection hostname if appropriate for the provider's serverless
   connection limits, and require TLS.
3. Set Render's `DB_URL` to
   `jdbc:postgresql://<host>/<database>?sslmode=require`; set
   `DB_USERNAME` and `DB_PASSWORD` separately from the Neon connection details.
4. Keep credentials only in Render's environment settings. The frontend does
   not connect to PostgreSQL.
5. Deploy the backend and verify `/api/health` reports the database `UP`.

## Migration operations

Migration files live in `backend/src/main/resources/db/migration` and use
Flyway's versioned naming format, for example `V4__add_new_field.sql`. Add a
new migration for each schema change; do not rewrite a migration already
applied to a shared database. Review and test migrations before deployment,
and take a database backup before production schema changes.

The automated integration suite uses H2 in PostgreSQL compatibility mode. It
checks API and persistence logic, not the availability, TLS, credentials, or
permissions of a real PostgreSQL server.
