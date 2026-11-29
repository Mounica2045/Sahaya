# Environment variables

Set secrets in the hosting provider's secret/environment settings. Keep local
`.env.local` files and all credential values out of Git. The backend requires
database and JWT signing values; production CORS has no localhost fallback.

## Backend

| Variable | Required | Purpose |
|---|---:|---|
| `SPRING_PROFILES_ACTIVE` | Production | Set to `prod` on Render/Railway. |
| `PORT` | Provider supplied | HTTP listen port; defaults to `8080` locally. |
| `DB_URL` | Yes | JDBC PostgreSQL URL. For Neon require TLS with `sslmode=require`. |
| `DB_USERNAME` | Yes | Dedicated PostgreSQL application role. |
| `DB_PASSWORD` | Yes | Password for the application role. |
| `DB_POOL_MAX_SIZE` | No | Hikari maximum pool size; production default `5`. |
| `DB_POOL_MIN_IDLE` | No | Minimum idle connections; production default `1`. |
| `JWT_SECRET_BASE64` | Yes | Base64-encoded random key of at least 32 bytes. |
| `JWT_ISSUER` | No | Token issuer; defaults to `sahaya-api`. |
| `JWT_ACCESS_TOKEN_TTL` | No | Access-token lifespan; defaults to `PT15M`. |
| `CORS_ALLOWED_ORIGINS` | Production | Comma-separated exact trusted frontend origins. |
| `APP_SECURITY_BOOTSTRAP_ADMIN_ENABLED` | No | Set `true` only for temporary first-admin provisioning. |
| `SAHAYA_BOOTSTRAP_ADMIN_EMAIL` | Conditional | Email for the one-time admin bootstrap. |
| `SAHAYA_BOOTSTRAP_ADMIN_PASSWORD` | Conditional | Unique bootstrap password; remove after provisioning. |

Generate a signing key without printing or persisting it in source. In
PowerShell, generate and copy its output directly into the provider's secret
field:

```powershell
$bytes = [byte[]]::new(32)
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

Use a unique key per environment. Anyone with the key can mint valid tokens.
Keep `CORS_ALLOWED_ORIGINS` to exact origins such as
`https://sahaya-example.vercel.app`; do not use `*`.

## Frontend

| Variable | Required | Purpose |
|---|---:|---|
| `VITE_API_BASE_URL` | Production | HTTPS base URL for the deployed API, without a trailing slash. |

`VITE_*` values are public build-time configuration. Never put secrets, database
URLs with credentials, or JWT keys into them. For local work, copy
`frontend/.env.example` to `.env.local`; for Vercel, configure the production
variable in project settings and rebuild.

See [`DEPLOYMENT.md`](./DEPLOYMENT.md) for provider-specific setup.
