# SAHAYA deployment guide

This repository prepares a Vercel frontend, a Dockerized Spring Boot API on
Render, and a managed PostgreSQL database on Neon. Deployment must be performed
from your provider accounts; this guide does not publish services or verify a
live deployment.

## 1. Create the production database on Neon

1. Create a Neon project and database named `sahaya`.
2. Create or use a dedicated application role with permission to create and
   modify tables in the application's schema. Do not use a personal/admin role.
3. Copy the pooled PostgreSQL connection details from Neon. Use the SSL
   connection and keep its username/password private.
4. Construct `DB_URL` in JDBC form:
   `jdbc:postgresql://<neon-host>/<database>?sslmode=require`
5. Record the separate database username and password. Add all three values to
   Render as secrets; never commit them or place them in frontend variables.

Flyway applies versioned schema migrations at application startup. Hibernate is
configured to validate (not create or update) the schema. Back up production
data before deploying a migration and add a new migration rather than editing
one already applied.

## 2. Deploy the API on Render

1. Push this repository to a Git provider connected to Render.
2. In Render, choose **New > Blueprint**, select the repository, and let Render
   read [`../render.yaml`](../render.yaml). It creates the `sahaya-api` Docker
   web service. Its Docker build runs `mvn verify` before creating the runtime
   image.
3. In the service's **Environment** settings, add the Neon values for
   `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.
4. Generate a new 32-byte random JWT key, Base64-encode it, and set it as
   `JWT_SECRET_BASE64`. Do not reuse the development or test key. For
   PowerShell:

   ```powershell
   $bytes = [byte[]]::new(32)
   [System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
   [Convert]::ToBase64String($bytes)
   ```

5. Set `CORS_ALLOWED_ORIGINS` to the exact Vercel origin, for example
   `https://sahaya-example.vercel.app` (no path or trailing slash). Add a
   custom domain only when it is configured and trusted.
6. Confirm `SPRING_PROFILES_ACTIVE=prod`. Render supplies `PORT`; the app
   listens on it. Wait for the deployment and check the Render logs for Flyway
   migration and startup errors.
7. For reliable production uptime, select an always-on Render instance and
   review its current pricing/limits. The included Blueprint uses the free
   plan as a no-cost starting point; free instances may sleep and are not an
   availability guarantee.

The Render health check calls `/api/health`. It checks the database using
`SELECT 1`; a failed database check returns an unsuccessful HTTP response.
Spring Actuator also exposes health and readiness/liveness probes.

### Optional first administrator

Registration intentionally creates only `COMMUNITY_MEMBER` accounts. To
provision the first administrator, temporarily add these Render environment
variables before the first deployment:

- `APP_SECURITY_BOOTSTRAP_ADMIN_ENABLED=true`
- `SAHAYA_BOOTSTRAP_ADMIN_EMAIL=<admin email>`
- `SAHAYA_BOOTSTRAP_ADMIN_PASSWORD=<unique password of 12-72 UTF-8 bytes>`

The bootstrap creates the account only if the email does not exist. Remove the
variables (or set the enable flag to `false`) after confirming the first admin
can log in. Never store the password in this repository.

## 3. Deploy the frontend on Vercel

1. In Vercel, import the same repository and set **Root Directory** to
   `frontend`.
2. Vercel reads `frontend/vercel.json`; the build is `npm run build`, install
   uses `npm ci`, and output is `dist`.
3. Add the production environment variable
   `VITE_API_BASE_URL=https://<your-render-service>.onrender.com` for the
   Production environment. Vite embeds this value at build time, so redeploy
   after changing it.
4. Deploy and copy the final HTTPS frontend origin.
5. Add that exact origin to Render's `CORS_ALLOWED_ORIGINS` and redeploy the
   backend if it changed.

Do not put database credentials, JWT signing keys, or other secrets in Vercel
`VITE_*` variables: Vite makes those values public in the browser bundle.

## 4. Live smoke test and release checklist

Use the real deployed URLs only after both deployments report ready:

1. `GET https://<api-host>/api/health` returns HTTP 200 and
   `{"status":"UP","database":"UP"}`.
2. `GET https://<api-host>/actuator/health` returns HTTP 200 without exposing
   component details.
3. Open the Vercel HTTPS URL, hard-refresh it, and inspect browser console and
   network errors. Test the home, learning, schemes, community, login, and
   admin navigation at desktop and mobile viewport widths.
4. Register a disposable community account, sign in, fetch its profile, and
   sign out. Verify a member cannot access `GET /api/users` (403).
5. Use the provisioned administrator to confirm `GET /api/users` succeeds;
   never promote the disposable account for this check.
6. With an authenticated test member, test learning-resource reads and
   completion, submit an anonymous or signed-in survey response, register for
   an available programme, and read the member dashboard.
7. With the admin account, test the admin dashboard and one safe management
   operation. Use disposable test data and remove it through the API if
   appropriate.
8. Confirm the Vercel frontend can call the Render API (CORS), and check both
   providers' logs for errors. Record the frontend/API/database URLs and test
   date in your release notes.

Avoid testing writes against real community data. Automated backend tests use
H2, and frontend tests mock the API; they do not replace these live checks.
Do not describe the deployment as production-ready until database health,
authentication, role boundaries, module operations, and cross-origin browser
requests have been tested against the actual deployed services.

## Rollback

For an application-only regression, redeploy the last known-good commit from
Render and Vercel. Database schema changes may not be reversible; inspect the
migration and restore from a provider backup if data or schema rollback is
required. Never run Flyway `clean` against production.
