# Reclaim

**Lost and Found Management System** · CST8319 Software Development Project · Group 8

![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-6-3178C6?logo=typescript&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-8-646CFF?logo=vite&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-4-06B6D4?logo=tailwindcss&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)

Reclaim is an internal lost and found system for organizations like schools, hotels and businesses. Staff log found items, record lost-item inquiries, match the two and record the return when the owner picks the item up.

The repo has two parts:

- `frontend/` is the website (React, TypeScript, Vite)
- `backend/` is the API (Java, Spring Boot, PostgreSQL)

## What it does so far

After Sprint 4, logged-in staff can:

- add and rename categories and locations (under Settings in the sidebar)
- record found items and search them by description, category, location found, date found and status
- record inquiries from people who lost something, and filter them by status
- link a found item to an inquiry as a possible match, or clear the match with a note
- record a return once the claimant proves the item is theirs, with a note on how they proved it. This closes the inquiry, marks the item Returned and adds it to the Returns page

Admins can also create, edit and disable staff accounts, and enable a disabled account again.

## Run with Docker

The quickest way to run Reclaim is with Docker. One command starts the database, the backend and the frontend together, so you don't need Java, Node.js or PostgreSQL on your computer.

You need [Docker Desktop](https://docs.docker.com/get-started/get-docker/) and the code. Get the code with `git clone https://github.com/roynulrohan/reclaim.git`, or download the ZIP and unzip it.

In the `reclaim` folder, make a copy of `.env.example` named `.env`:

```bash
cp .env.example .env
```

PowerShell:

```powershell
Copy-Item .env.example .env
```

Open `.env` and fill in your values:

| Variable | What to put |
| --- | --- |
| `POSTGRES_DB` / `POSTGRES_USER` | Leave as `reclaim` |
| `POSTGRES_PASSWORD` | A password for the database. Docker sets it up for you |
| `JWT_SECRET` | Random text, at least 32 characters (step 3 under Getting started shows how to generate one) |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` | The first admin account, created on the first start |

Then, with Docker Desktop running, build and start everything:

```bash
docker compose up --build
```

The first build downloads a lot, so it takes a few minutes. When it's done, open <http://localhost:3000>, click **Log in** and use the admin username and password from `.env`.

To stop Reclaim, press Ctrl+C in that terminal, or run `docker compose down` in the `reclaim` folder. The data is kept in a Docker volume, so it's still there the next time you start. `docker compose down -v` also deletes the volume, and with it all the data.

This runs on plain HTTP. On a real server, the organization's own web server or reverse proxy should sit in front of Reclaim and provide HTTPS. There, also set `CORS_ALLOWED_ORIGINS` in `.env` to the address people use to open Reclaim.

To work on the code, use the setup below instead. It runs the frontend and backend on their own so your changes show up right away.

## What you need

Install these first:

- [Git](https://git-scm.com/downloads)
- [Java 21](https://adoptium.net/temurin/releases/?version=21) (Eclipse Temurin)
- [Node.js 24 LTS](https://nodejs.org/) (comes with npm)
- [PostgreSQL 17](https://www.postgresql.org/download/)
- [IntelliJ IDEA](https://www.jetbrains.com/idea/download/) for the backend
- [VS Code](https://code.visualstudio.com/) for the frontend

Commands are written for macOS, Linux and Git Bash. Where PowerShell is different, the PowerShell version comes right after.

## Recommended setup

Not required, but this is the smoothest way to work on the project:

- **VS Code on the repo root** (`reclaim/`) for frontend coding and Git. Run the frontend from VS Code's terminal inside `frontend/`.
- **IntelliJ IDEA on the `backend/` folder only** for Spring Boot coding. Opening just this folder lets IntelliJ pick up the Maven project and your `backend/.env`.

## Getting started

### 1. Get the code

```bash
git clone https://github.com/roynulrohan/reclaim.git
cd reclaim
```

### 2. Create the database

In PostgreSQL, create an empty database called `reclaim`. You can do this in pgAdmin or with:

```sql
CREATE DATABASE reclaim;
```

That's all. The backend creates the tables for you the first time it starts.

### 3. Start the backend

Make a copy of `backend/.env.example` and name it `.env`:

```bash
cd backend
cp .env.example .env
```

PowerShell:

```powershell
cd backend
Copy-Item .env.example .env
```

Open `backend/.env` and fill in your values:

| Variable | What to put |
| --- | --- |
| `DB_URL` | Leave as is if PostgreSQL runs on your computer with the default port |
| `DB_USERNAME` / `DB_PASSWORD` | Your PostgreSQL login (often `postgres` and the password you picked when installing) |
| `JWT_SECRET` | Random text, at least 32 characters. Used to sign login tokens (generate one below) |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` | The first admin account, created on the first start |
| `CORS_ALLOWED_ORIGINS` | Leave as is |

To generate a `JWT_SECRET`, run this and paste the output in as the value:

```bash
openssl rand -base64 32
```

PowerShell:

```powershell
$bytes = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes); [Convert]::ToBase64String($bytes)
```

> [!IMPORTANT]
> `.env` holds your passwords and is ignored by Git. Never commit it.

Now run the backend. Either:

- **IntelliJ (recommended):** with the `backend` folder open, run `BackendApplication`
- **Terminal:** from the `backend` folder, run `./mvnw spring-boot:run` (PowerShell: `.\mvnw.cmd spring-boot:run`)

On the first start it creates the tables and your admin account. The API runs at <http://localhost:8080>.

### 4. Start the frontend

In VS Code's terminal, go into `frontend`, make a copy of `.env.example` named `.env` (the default value already points at your local backend), then install and run:

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

PowerShell:

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

Open <http://localhost:5173>, click **Log in** and use the admin username and password from `backend/.env`. After logging in you land on the Found items page.

## Everyday commands

**Frontend** (run in `frontend/`)

| Command | What it does |
| --- | --- |
| `npm run dev` | Starts the site at localhost:5173 and reloads on save |
| `npm run build` | Type-checks and builds for production |
| `npm run lint` | Checks the code with oxlint |
| `npm run format` | Formats every file with Prettier |

**Backend** (run in `backend/`)

| Command | PowerShell | What it does |
| --- | --- | --- |
| `./mvnw spring-boot:run` | `.\mvnw.cmd spring-boot:run` | Starts the API at localhost:8080 |
| `./mvnw test` | `.\mvnw.cmd test` | Runs the tests (uses the database in your `.env`) |
| `./mvnw spring-javaformat:apply` | `.\mvnw.cmd spring-javaformat:apply` | Formats the Java code with Spring Java Format |

## How it works

### Folder layout

```
backend/src/main/
├── java/com/reclaim/backend/
│   ├── auth/        login and the current-user endpoint
│   ├── category/    item categories
│   ├── config/      security, JWT and CORS settings
│   ├── founditem/   found items and the search filters
│   ├── inquiry/     lost-item inquiries and possible matches
│   ├── location/    places where items are found or stored
│   ├── returnrecord/  returns of found items to their owners
│   └── user/        staff accounts and first-admin setup
└── resources/
    ├── application.properties
    └── db/migration/    Flyway migrations (V1, V2, ...)

frontend/src/
├── routes/          one file per page (TanStack Router)
├── components/
│   ├── categories/ ... staff/   dialogs and filters for each page
│   ├── layout/      sidebar, navigation and page header
│   └── ui/          shadcn/ui components
├── lib/api.ts       axios setup and the API response types
└── auth.tsx         who is logged in
```

The `category`, `founditem`, `inquiry`, `location`, `returnrecord` and `user` packages each have an entity, a repository, a service, a controller, and request and response records.

### Logging in

1. The login form sends the username and password to `POST /api/auth/login`.
2. The backend checks them and sends back a token (a JWT).
3. The frontend saves the token and adds it to every request after that.
4. Pages that need a login check for the user first and send you to the login page if there isn't one.

### Pages and file-based routing

The frontend uses **file-based routing** from TanStack Router. Instead of listing routes in code, every file in `frontend/src/routes/` is a page, and where the file sits decides its URL:

| File | URL |
| --- | --- |
| `routes/_public/index.tsx` | `/` |
| `routes/_public/about.tsx` | `/about` |
| `routes/login.tsx` | `/login` |
| `routes/_authenticated/found-items.tsx` | `/found-items` |
| `routes/_authenticated/inquiries.tsx` | `/inquiries` |
| `routes/_authenticated/returns.tsx` | `/returns` |
| `routes/_authenticated/categories.tsx` | `/categories` |
| `routes/_authenticated/locations.tsx` | `/locations` |
| `routes/_authenticated/staff.tsx` | `/staff` (admins only) |

Names that start with `_` are layouts. They wrap the pages inside them but don't show up in the URL:

- `_public/` pages use the landing page navbar
- `_authenticated/` pages need a login and use the sidebar

TanStack Router builds `src/routeTree.gen.ts` from these files automatically while `npm run dev` is running, so never edit that file by hand.

To add a page for logged-in users, create a file in `_authenticated/` and add it to the sidebar list in `components/layout/nav-main.tsx`.

The staff data pages (found items, inquiries, returns, categories, locations and staff) load their data in the route's `loader`. On the paged pages, the page number and filters are kept in the URL search params. After a dialog saves something, it calls `router.invalidate()` so the page loads the new data.

### API endpoints

Every endpoint except login needs the token in an `Authorization: Bearer <token>` header. In the Who column, "Staff" means any logged-in user and "Admin" means admins only.

| Method | Path | Who | What it does |
| --- | --- | --- | --- |
| POST | `/api/auth/login` | Anyone | Checks the username and password and returns a JWT |
| GET | `/api/auth/me` | Staff | Returns the logged-in user |
| GET | `/api/users` | Admin | Lists staff accounts (paged) |
| POST | `/api/users` | Admin | Creates a staff account |
| PUT | `/api/users/{id}` | Admin | Changes the username, role or password (not your own role) |
| POST | `/api/users/{id}/disable` | Admin | Disables an account (not your own) |
| POST | `/api/users/{id}/enable` | Admin | Enables a disabled account again |
| GET | `/api/categories` | Staff | Lists categories |
| POST | `/api/categories` | Staff | Adds a category |
| PUT | `/api/categories/{id}` | Staff | Renames a category |
| GET | `/api/locations` | Staff | Lists locations |
| POST | `/api/locations` | Staff | Adds a location |
| PUT | `/api/locations/{id}` | Staff | Renames a location |
| GET | `/api/found-items` | Staff | Searches found items, newest first (paged). Filters: `description`, `categoryId`, `locationId`, `dateFrom`, `dateTo`, `status` |
| POST | `/api/found-items` | Staff | Records a found item |
| PUT | `/api/found-items/{id}` | Staff | Updates a found item |
| GET | `/api/inquiries` | Staff | Lists inquiries, newest first (paged). Filter: `status` |
| POST | `/api/inquiries` | Staff | Records an inquiry |
| PUT | `/api/inquiries/{id}` | Staff | Updates an inquiry |
| POST | `/api/inquiries/{id}/link` | Staff | Links a found item as the possible match, with `{ "itemId": 1 }`. Only for Open inquiries and items still in storage |
| POST | `/api/inquiries/{id}/clear` | Staff | Removes the possible match. Send `{}` without a note, or `{ "note": "..." }` to add one |
| GET | `/api/returns` | Staff | Lists returns, newest first (paged) |
| POST | `/api/returns` | Staff | Records a return for an Open inquiry with a linked match, with `{ "inquiryId": 1, "verificationNotes": "..." }` |

Paged lists take `page` (starting at 0), `size` and `sort` in the query string, and return the rows in `content` with the totals in `page`.

### Database changes

Tables are managed by Flyway using the SQL files in `backend/src/main/resources/db/migration/`. To change the database, add a new file with the next number. The last one is `V8__create_return_records.sql`, so the next starts with `V9__`.

> [!WARNING]
> Never edit a migration that has already run, not even to reformat it. The backend will refuse to start. Always add a new file instead.

### Tests

The backend tests are integration tests in `backend/src/test/`, one class per controller. They start the app with `@SpringBootTest`, send requests with `MockMvcTester` and use the PostgreSQL database from your `backend/.env`. Each of these classes is `@Transactional`, so every test's changes are rolled back afterwards. Starting the tests still runs the migrations, and creates the first admin if the users table is empty.

To run them, make sure PostgreSQL is running, then run `./mvnw test` in `backend/` (PowerShell: `.\mvnw.cmd test`). In IntelliJ you can also right-click the `src/test/java` folder and pick **Run**.

## Common problems

**`'url' must start with "jdbc"`** when starting the backend
The backend can't find your `.env`. Check that `backend/.env` exists and that you opened the `backend` folder in IntelliJ, not the whole repo.

**`Migration checksum mismatch`**
A migration file was changed after it ran. Undo the change with `git checkout -- <file>`.

**Login says "Invalid username or password" with the right details**
The admin account is only created on the very first start. Changing `ADMIN_USERNAME` or `ADMIN_PASSWORD` later doesn't update it.

**The site loads but login does nothing, or shows "Something went wrong!"**
Make sure the backend is running and `frontend/.env` exists.

**`Port 8080 was already in use`**
Another copy of the backend is already running. Stop it first.

## Feedback and support

If you find a bug or have an idea for Reclaim, open an issue on the [Issues page](https://github.com/roynulrohan/reclaim/issues). For a bug, say what you did, what you expected and what happened instead.

## References

These are the docs and examples this project follows.

**Backend**

- [Spring Boot reference](https://docs.spring.io/spring-boot/reference/)
- [Spring Boot: Externalized configuration](https://docs.spring.io/spring-boot/reference/features/external-config.html) (how `.env` is loaded)
- [Spring Security: Username/password authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/index.html)
- [Spring Security: Password storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html)
- [Spring Security: OAuth 2.0 Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
- [Spring Security: Authorize HTTP requests](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)
- [Spring Security: CORS](https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html)
- [Spring Security samples: JWT login](https://github.com/spring-projects/spring-security-samples/tree/main/servlet/spring-boot/java/jwt/login)
- [Spring Data JPA reference](https://docs.spring.io/spring-data/jpa/reference/)
- [Spring Data JPA: Specifications](https://docs.spring.io/spring-data/jpa/reference/jpa/specifications.html) (found item search filters)
- [Spring Data: Web support](https://docs.spring.io/spring-data/jpa/reference/repositories/core-extensions.html#core.web) (`Pageable` and `PagedModel`)
- [Spring Framework: MockMvcTester](https://docs.spring.io/spring-framework/reference/testing/mockmvc/assertj.html)
- [Spring Java Format](https://github.com/spring-io/spring-javaformat)
- [Flyway documentation](https://documentation.red-gate.com/flyway)
- [OWASP Authentication Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html)

**Frontend**

- [React](https://react.dev/)
- [Vite: Env variables and modes](https://vite.dev/guide/env-and-mode)
- [TanStack Router: File-based routing](https://tanstack.com/router/latest/docs/framework/react/routing/file-based-routing)
- [TanStack Router: Authenticated routes](https://tanstack.com/router/latest/docs/framework/react/guide/authenticated-routes)
- [TanStack Router: Router context](https://tanstack.com/router/latest/docs/framework/react/guide/router-context)
- [TanStack Router: Data loading](https://tanstack.com/router/latest/docs/framework/react/guide/data-loading)
- [TanStack Router: Data mutations](https://tanstack.com/router/latest/docs/framework/react/guide/data-mutations)
- [shadcn/ui: Vite installation](https://ui.shadcn.com/docs/installation/vite)
- [shadcn/ui: Dark mode with Vite](https://ui.shadcn.com/docs/dark-mode/vite)
- [shadcn/ui: Table](https://ui.shadcn.com/docs/components/base/table), [Select](https://ui.shadcn.com/docs/components/base/select) and [Badge](https://ui.shadcn.com/docs/components/base/badge)
- [shadcn/ui blocks](https://ui.shadcn.com/blocks) (login-01, sidebar-07)
- [shadcn-admin](https://github.com/satnaing/shadcn-admin) (layout and structure)
- [Base UI](https://base-ui.com/)
- [Tailwind CSS](https://tailwindcss.com/docs)
- [axios: Instance and interceptors](https://axios-http.com/docs/interceptors)
- [Oxlint](https://oxc.rs/docs/guide/usage/linter) and [Prettier](https://prettier.io/docs/)

**Docker and CI**

- [Docker: Multi-stage builds](https://docs.docker.com/build/building/multi-stage/)
- [Docker Compose file reference](https://docs.docker.com/reference/compose-file/services/)
- [Docker Compose: Control startup order](https://docs.docker.com/compose/how-tos/startup-order/) (waiting for the database health check)
- Docker Hub image pages: [postgres](https://hub.docker.com/_/postgres), [eclipse-temurin](https://hub.docker.com/_/eclipse-temurin) and [nginx](https://hub.docker.com/_/nginx)
- [nginx: proxy_pass](https://nginx.org/en/docs/http/ngx_http_proxy_module.html#proxy_pass)
- [GitHub Actions: Building and testing Java with Maven](https://docs.github.com/en/actions/tutorials/build-and-test-code/java-with-maven)
- [GitHub Actions: Building and testing Node.js](https://docs.github.com/en/actions/tutorials/build-and-test-code/nodejs)
- [GitHub Actions: Creating PostgreSQL service containers](https://docs.github.com/en/actions/tutorials/use-containerized-services/create-postgresql-service-containers)
