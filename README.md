# FindBack: Smart Campus Lost & Found

FindBack helps people on a campus report lost and found items, see likely matches,
and return items to their owners through a reviewed claim process.

The repository holds two applications:

| Folder | What it is |
|---|---|
| `backend/` + `frontend/` | **FindBack V2**: web application (Spring Boot API, PostgreSQL, React). |
| `src/` + `data/` | **FindBack V1**: the original Java console application. Kept unchanged. |

## Features

- **Report** lost or found items (name, category, location, date, description, private contact).
- **Browse and search** items without an account. Contact details are never shown publicly.
- **Smart matching**: each item gets suggestions scored on category, location, date and name (the V1 scoring rules, threshold 40).
- **Claims**: a signed-in user submits proof of ownership for an open found item. One pending claim per item.
- **Admin review**: approve a claim, or reject it with a required reason. Mark approved items as returned, or close items that are no longer needed.
- **User dashboard**: your items, your claims and their decisions, profile, password change.
- **Admin dashboard**: totals, pending claims, claim review, item management.
- **Accounts and roles**: `USER` and `ADMIN`. Passwords are stored as BCrypt hashes. Sessions use JWT.
- **Light, Dark and System themes**, saved in the browser.

## Technology

- **Backend:** Java 21, Spring Boot 3.5, Spring Security (JWT), Spring Data JPA, Flyway, PostgreSQL, Maven.
- **Frontend:** React 19, Vite, Tailwind CSS 4, React Router 7.
- **Tests:** JUnit 5 and Spring MockMvc against a real PostgreSQL.

## Folder structure

```
FindBack/
  backend/                     Spring Boot API
    src/main/java/com/findback/
      config/                  SecurityConfig (rules, CORS, BCrypt)
      controller/              REST controllers
      dto/                     request and response records
      entity/ repository/      JPA entities and Spring Data repositories
      service/                 business logic (items, claims, matching, auth)
      security/                JWT service and filter
      exception/               one JSON error format
    src/main/resources/
      application.yml          local development defaults
      application-prod.yml     production profile, no defaults
      db/migration/            Flyway: V1 schema, V2 nullable links, V3 user contact
    docker-compose.yml         local PostgreSQL
    docker-compose.prod.yml    PostgreSQL for a deployment
  frontend/                    React app (src/pages, src/components, src/lib)
  src/ data/                   FindBack V1 console application
```

## Requirements

- JDK 21 or newer. `JAVA_HOME` must point to it (a JDK 17 `JAVA_HOME` makes Maven fail with "release version 21 not supported").
- Maven 3.9+ (or the included `mvnw` wrapper), Node.js 20+ with npm, and Docker.

## Database setup (local)

```bash
cd backend
docker compose up -d
```

This starts PostgreSQL 18 as container `findback-postgres` on **host port 5434** (database, user and password are all `findback`; development only).
Port 5434 avoids clashes with a PostgreSQL already installed on 5432. Flyway creates the tables the first time the backend starts. Your data is kept in the Docker volume `findback-pgdata`. `docker compose down` keeps it; `docker compose down -v` deletes it.

## Backend setup

```bash
cd backend
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

The API runs on http://localhost:8080. Check it with `curl http://localhost:8080/actuator/health`.

### Admin account

There is no public way to become an admin. Create the first admin by starting the backend with both variables set:

```powershell
# PowerShell
$env:FINDBACK_ADMIN_EMAIL = "admin@campus.edu"
$env:FINDBACK_ADMIN_PASSWORD = "choose-a-long-password"   # 12 to 72 characters
./mvnw spring-boot:run
```

```bash
# bash
FINDBACK_ADMIN_EMAIL=admin@campus.edu FINDBACK_ADMIN_PASSWORD='choose-a-long-password' ./mvnw spring-boot:run
```

The account is created if the email is new. An existing account is never changed or promoted. Everyone who registers on the website is a `USER`.

## Frontend setup

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The dev server forwards `/api` to the backend on port 8080, so no CORS setup is needed. To use another backend port, set `VITE_BACKEND_URL` (see `frontend/.env.example`).

If `npm run dev` fails with "Cannot find module '@rolldown/binding-...'" on Windows, run `npm install --no-save @rolldown/binding-win32-x64-msvc` once.

Production build: `npm run build` writes static files to `frontend/dist/`.

## Environment variables

Defaults in `application.yml` exist for **local development only**. A deployment runs with `SPRING_PROFILES_ACTIVE=prod`, where these have no defaults and the server refuses to start if one is missing.

| Variable | Required in prod | Purpose |
|---|---|---|
| `DB_URL` | yes | JDBC URL, e.g. `jdbc:postgresql://postgres:5432/findback` |
| `DB_USERNAME`, `DB_PASSWORD` | yes | database login |
| `JWT_SECRET` | yes | signs tokens. At least 32 bytes, random. The development default is refused in `prod`. |
| `JWT_EXPIRATION_MINUTES` | no | token lifetime, default 120 |
| `CORS_ALLOWED_ORIGINS` | no | exact browser origins allowed to call the API, comma separated, no `*`. Empty means none. |
| `FINDBACK_ADMIN_EMAIL`, `FINDBACK_ADMIN_PASSWORD`, `FINDBACK_ADMIN_NAME` | no | first admin (see above) |
| `SERVER_PORT` | no | default 8080 |
| `VITE_BACKEND_URL` | no | dev proxy target (frontend, development) |
| `VITE_API_BASE_URL` | no | API origin baked into a production build, only if the API is on a different origin than the site |

Copy `backend/.env.example` and `frontend/.env.example` for the full list. Only the `.example` files are committed. Real `.env` files are git-ignored. Never commit real passwords or secrets.

## Preparing a deployment (no deployment is done by this repository)

1. Database: `cd backend`, copy `.env.example` to `.env`, set `DB_USERNAME` and `DB_PASSWORD`, then `docker compose -f docker-compose.prod.yml --env-file .env up -d`. It has no default password and does not publish the port.
2. Generate a secret: `openssl rand -base64 48`.
3. Run the backend with `SPRING_PROFILES_ACTIVE=prod` and the variables above (`mvn package`, then `java -jar target/findback-backend-0.0.1-SNAPSHOT.jar`).
4. Serve `frontend/dist/` and `/api` from one origin through a reverse proxy with HTTPS. If they are on different origins, build the frontend with `VITE_API_BASE_URL` and set `CORS_ALLOWED_ORIGINS` on the backend.

## API overview

All errors share one JSON shape: `{timestamp, status, error, message, fieldErrors?}`.

| Access | Endpoints |
|---|---|
| Public | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/items` (`type`, `status`, `category`, `q`), `GET /api/items/{code}`, `GET /api/items/{code}/matches`, `GET /api/matches`, `GET /actuator/health` |
| Signed-in user | `POST /api/items`, `POST /api/claims`, `GET /api/me`, `PUT /api/me`, `POST /api/me/password`, `GET /api/me/items`, `GET /api/me/claims`, `GET /api/me/claims/{code}` |
| Admin only | `GET /api/admin/claims` (`status`), `GET /api/admin/claims/{code}`, `POST /api/admin/claims/{code}/approve`, `POST /api/admin/claims/{code}/reject`, `POST /api/admin/items/{code}/return`, `POST /api/admin/items/{code}/close` |

Send the token as `Authorization: Bearer <token>`. Public responses never include contact details.

## Running the tests

```bash
cd backend
docker compose up -d        # the tests need PostgreSQL
./mvnw test
```

The tests use a separate database, `findback_test`, which they create and empty themselves. They never touch the `findback` database.

The frontend has no automated tests yet. `npm run build` is the check.

## Screenshots

Add real screenshots here.

| Page | Screenshot |
|---|---|
| Landing and browse | _placeholder: `docs/screenshots/landing.png`_ |
| Report an item | _placeholder: `docs/screenshots/report.png`_ |
| Item details with matches | _placeholder: `docs/screenshots/item-details.png`_ |
| User dashboard | _placeholder: `docs/screenshots/dashboard.png`_ |
| Admin claim review | _placeholder: `docs/screenshots/admin-claims.png`_ |
| Dark theme | _placeholder: `docs/screenshots/dark.png`_ |

## FindBack V1 (console)

```bash
javac -d out src/model/*.java src/service/*.java src/Main.java
java -cp out Main
```

Run it from the project root: it stores data under `data/`. The V1 admin password is hardcoded (`admin123`) and the console app is not part of V2.

## Known limitations and future improvements

- No rate limiting or lockout on login or password changes.
- Tokens cannot be revoked: changing a password does not end other sessions, and they last until they expire.
- Registering with an existing email reveals that the account exists.
- No email verification, password reset, or email change.
- Lists are not paginated, and matching compares every open lost item with every open found item. Fine for one campus, not for very large data.
- No photos, notifications, or audit log of admin decisions beyond the reviewer and time on each claim.
- Users cannot edit, withdraw or close their own reports or claims.
- No frontend automated tests.
