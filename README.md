# SAHAYA

SAHAYA is a women empowerment and community awareness platform. The project
contains a React + TypeScript frontend and a Spring Boot 3 / Java 21 REST API
backed by PostgreSQL and Flyway.

## Project layout

- [`frontend/`](./frontend/) — Vite, React, TypeScript, responsive interface.
- [`backend/`](./backend/) — Spring Boot REST API, JWT security, JPA, migrations.
- [`docs/DEPLOYMENT.md`](./docs/DEPLOYMENT.md) — deploy to Vercel, Render, and Neon.
- [`docs/ENVIRONMENT.md`](./docs/ENVIRONMENT.md) — variable definitions and secrets.
- [`docs/DATABASE.md`](./docs/DATABASE.md) — PostgreSQL/Neon setup and migrations.
- [`docs/API.md`](./docs/API.md) — API routes, authorization, and examples.

## Run locally

Install Node.js 20.19+ or 22.12+, JDK 21, and PostgreSQL 15+. Create the
`sahaya` database, then in PowerShell configure the backend environment:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/sahaya"
$env:DB_USERNAME = "<your-postgres-role>"
$env:DB_PASSWORD = "<your-postgres-password>"
$bytes = [byte[]]::new(32)
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
$env:CORS_ALLOWED_ORIGINS = "http://localhost:5173"
```

In one terminal, run the API from `backend/`:

```powershell
.\mvnw.cmd spring-boot:run
```

In another terminal, run the UI from `frontend/`:

```powershell
npm ci
npm run dev
```

The UI defaults to `http://localhost:8080` for the API. Configure
`VITE_API_BASE_URL` in `frontend/.env.local` if it is hosted elsewhere.

## Verify before release

```powershell
Set-Location backend
.\mvnw.cmd verify
Set-Location ..\frontend
npm ci
npm test
npm run lint
$env:VITE_API_BASE_URL = "https://<your-api-host>"
npm run build
```

The backend tests use H2 and do not prove that a hosted PostgreSQL service is
reachable. Verify a running API with `GET /api/health`, then complete the live
smoke checks in [`docs/DEPLOYMENT.md`](./docs/DEPLOYMENT.md). No live service is
considered deployed or verified merely because the project builds.
