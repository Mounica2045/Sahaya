# SAHAYA API

The API base URL is `http://localhost:8080` locally or the HTTPS Render service
URL after deployment. JSON errors use Spring Problem Details. Collection
endpoints use `page` (zero-based), `size` (maximum 100), and optional `sort`,
for example `?page=0&size=20&sort=createdAt,desc`.

## Health

| Method | Path | Access | Description |
|---|---|---|---|
| GET | `/api/health` | Public | Checks application and PostgreSQL connectivity with `SELECT 1`. |
| GET | `/actuator/health` | Public | Minimal Spring health response; no details. |
| GET | `/livez` | Public | Liveness probe. |
| GET | `/readyz` | Public | Readiness probe. |

## Authentication

| Method | Path | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Creates a community-member account and returns a token. |
| POST | `/api/auth/login` | Public | Verifies credentials and returns a token. |
| GET | `/api/auth/profile` | Authenticated | Reads the caller's safe profile. |
| PUT | `/api/auth/profile` | Authenticated | Updates the caller's name/email. |
| PUT | `/api/auth/password` | Authenticated | Changes password and invalidates prior tokens. |
| POST | `/api/auth/logout` | Authenticated | Revokes the current token. |

Send the access token as `Authorization: Bearer <accessToken>`. Registration
request:

```json
{
  "fullName": "Example Member",
  "email": "member@example.org",
  "password": "<at-least-12-characters>"
}
```

Login request uses `email` and `password`. Responses include `accessToken`,
`tokenType`, `expiresIn`, and a safe `user` object. Public registration never
accepts a role; it creates `COMMUNITY_MEMBER`.

## Platform endpoints

| Resource | Collection/item paths | Access |
|---|---|---|
| Users | `/api/users[/{id}]` | ADMIN only |
| Learning categories | `/api/learning-categories[/{id}]` | Public GET; ADMIN writes |
| Learning resources | `/api/learning-resources[/{id}]` | Public GET of published items; ADMIN writes |
| Learning progress | `/api/learning-progress` | Authenticated; current user's records |
| Government schemes | `/api/government-schemes[/{id}]` | Public GET of active items; ADMIN writes |
| Surveys | `/api/surveys[/{id}]` | Public GET of published surveys; ADMIN writes |
| Survey questions | `/api/surveys/{surveyId}/questions[/{questionId}]` | Public GET of published questions; ADMIN writes |
| Survey results | `/api/surveys/{surveyId}/responses` | ADMIN only |
| Survey submissions | `POST /api/survey-responses` | Anonymous or authenticated |
| Survey response lookup | `/api/survey-responses/{responseId}` | ADMIN only |
| Community programs | `/api/community-programs[/{id}]` | Public GET; ADMIN writes |
| Program registrations | `/api/program-registrations[/{id}]` | Authenticated; members see own, volunteers/admin can view roster |
| Attendance | `/api/attendance[/{id}]` | VOLUNTEER or ADMIN |
| Feedback | `/api/feedback[/{id}]` | Authenticated writes; ADMIN reads |
| Saved resources | `/api/saved-resources[/{id}]` | Authenticated; members see own, ADMIN can filter by `userId` |

Collection responses are paginated. Creates return `201 Created` with a
`Location` header; deletes return `204 No Content`. Invalid input returns `400`,
missing records `404`, and business conflicts `409`. Use GET/POST/PUT/DELETE
according to the resource operations; submissions and learning completion use
POST.

## Functional flow examples

- Mark a resource complete: authenticated
  `POST /api/learning-progress` with `{"resourceId":"<resource-uuid>"}`.
- Register for a program: authenticated `POST /api/program-registrations` with
  the program identifier in the request body.
- Submit an anonymous survey response: `POST /api/survey-responses`; set
  `anonymous` to `true`. A non-anonymous response requires a bearer token.

Consult request DTO validation and returned response fields in
`backend/src/main/java/com/sahaya/dto/ApiDtos.java` and
`AuthDtos.java`. Use only test accounts and disposable data for write tests.
