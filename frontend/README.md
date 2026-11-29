# SAHAYA frontend

The SAHAYA React and TypeScript application uses Vite and connects to the
Spring Boot API for authentication and member/admin modules.

## Requirements

- Node.js 20.19+ or 22.12+
- npm

## Run locally

From this `frontend` folder, install dependencies and start Vite:

```powershell
npm ci
Copy-Item .env.example .env.local
npm run dev
```

Open the local URL printed by Vite (normally `http://localhost:5173`).
Set `VITE_API_BASE_URL` in `.env.local` if the backend is not at
`http://localhost:8080`. Start the backend separately and configure its
database, JWT secret, and CORS allowlist as described in
[`../backend/README.md`](../backend/README.md).

## Modules

- **Dashboard:** completed learning resources, saved resources, upcoming
  registrations, and recent learning activity.
- **Learning Hub:** API-provided categories and published resources, filtering,
  saving, and server-recorded completion.
- **Government schemes:** searchable active schemes with category, eligibility,
  benefits, documents, and official links.
- **Community Hub:** published surveys (including anonymous and multiple-choice
  responses), programme registration, feedback, and volunteer/admin attendance.
- **Admin:** role-gated user management, content/scheme/programme/survey
  management, survey response distributions, and feedback analytics.

The access token is kept in `sessionStorage` for the current browser session.
Protected views and write actions require sign-in; the navigation only exposes
the admin link to an `ADMIN` profile.

Dedicated scored learning quizzes and a complete activity audit timeline do
not exist in the current backend API, so the interface does not fabricate them.

## Checks

```powershell
npm test
npm run lint
$env:VITE_API_BASE_URL = "https://<your-api-host>"
npm run build
```

## Main files

- `src/App.tsx` assembles the homepage, authentication state, and feature pages.
- `src/components/` contains reusable homepage sections, login/register dialog,
  and API-backed modules.
- `src/lib/api.ts` defines API data contracts, bearer-token requests, pagination,
  and error handling.
- `src/App.css` defines the visual design, color tokens, responsive layouts and
  reduced-motion behavior. Tailwind CSS is also configured through Vite for
  utility styling as the project grows.
- `src/App.test.tsx` and `src/components/Platform.test.tsx` exercise homepage
  and feature-module interactions against mocked API responses.
- `vite.config.ts` configures React, Tailwind CSS and Vitest.

Confirm scheme eligibility and application requirements with the linked
official government source.

## Production

Set `VITE_API_BASE_URL` to the deployed HTTPS API origin in Vercel's Production
environment and rebuild after changing it. This value is public in the
generated frontend bundle; never use `VITE_*` for secrets. See the repository's
[deployment guide](../docs/DEPLOYMENT.md) and
[environment reference](../docs/ENVIRONMENT.md).
Production builds fail if `VITE_API_BASE_URL` is missing, to avoid accidentally
shipping a frontend configured for a local API.
