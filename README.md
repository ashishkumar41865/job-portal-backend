# Job Portal Backend (Spring Boot Capstone)

A production-style REST API where **employers** post jobs and **candidates** search and apply. Secured with JWT, documented with Swagger/OpenAPI, deployable for free with one Dockerfile.

**Live demo:** `<YOUR_RENDER_URL>` | **Swagger UI:** `<YOUR_RENDER_URL>/swagger-ui.html` | **Demo video:** `<YOUR_VIDEO_URL>`

## Tech stack
Java 17 · Spring Boot 3.3 · Spring Web · Spring Data JPA (Hibernate) · Spring Security + JWT (jjwt) · Bean Validation · H2 (default) / PostgreSQL (optional) · springdoc-openapi · JUnit 5 + MockMvc · Docker · Render

## Architecture (multi-tier)
```
Client (Swagger / Postman / Frontend)
        |  HTTP + JSON (Bearer JWT)
        v
[ Security layer ]  JwtAuthFilter -> SecurityFilterChain -> @PreAuthorize (role checks)
        v
[ Controller layer ]  AuthController, JobController, ApplicationController   (HTTP, validation)
        v
[ Service layer ]     AuthService, JobService, ApplicationService            (business rules, ownership, transactions)
        v
[ Repository layer ]  UserRepository, JobRepository, ApplicationRepository   (Spring Data JPA)
        v
[ Database ]          H2 in-memory (default)  /  PostgreSQL (via env vars)
```
Cross-cutting: `GlobalExceptionHandler` (uniform JSON errors), DTO records (entities never exposed), `DataSeeder` (demo data).

```
com.jobportal
 ├── config/      SecurityConfig, OpenApiConfig, DataSeeder
 ├── controller/  REST endpoints
 ├── dto/         request/response records
 ├── entity/      JPA entities + enums
 ├── exception/   custom exceptions + global handler
 ├── repository/  Spring Data interfaces
 ├── security/    JwtService, JwtAuthFilter
 └── service/     business logic
```

## Database relations
```mermaid
erDiagram
    USERS ||--o{ JOBS : "posts (employer)"
    USERS ||--o{ APPLICATIONS : "submits (candidate)"
    JOBS  ||--o{ APPLICATIONS : "receives"
    USERS { bigint id PK
            string name
            string email UK
            string password "BCrypt"
            string role "EMPLOYER|CANDIDATE" }
    JOBS { bigint id PK
           string title
           string description
           string company
           string location
           double salary
           bigint employer_id FK
           datetime created_at }
    APPLICATIONS { bigint id PK
                   bigint job_id FK
                   bigint candidate_id FK
                   string cover_letter
                   string status "APPLIED|SHORTLISTED|REJECTED|HIRED"
                   datetime applied_at }
```
- One employer → many jobs; one job → many applications; one candidate → many applications.
- `applications` has a unique constraint on `(job_id, candidate_id)` so nobody can apply twice.
- Schema is generated automatically by Hibernate (`ddl-auto=update`).

## API summary
| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | public | Register as EMPLOYER or CANDIDATE |
| POST | `/api/auth/login` | public | Get JWT |
| GET | `/api/jobs?keyword=&location=&page=&size=` | public | Search/paginate jobs |
| GET | `/api/jobs/{id}` | public | Job details |
| POST | `/api/jobs` | EMPLOYER | Create job |
| PUT/DELETE | `/api/jobs/{id}` | EMPLOYER (owner) | Update / delete job |
| GET | `/api/employer/jobs` | EMPLOYER | My posted jobs |
| POST | `/api/jobs/{id}/apply` | CANDIDATE | Apply with cover letter |
| GET | `/api/jobs/{id}/applications` | EMPLOYER (owner) | See applicants |
| PATCH | `/api/applications/{id}/status` | EMPLOYER (owner) | Shortlist / reject / hire |
| GET | `/api/applications/me` | CANDIDATE | My applications |

Demo accounts (seeded): `employer@demo.com` / `candidate@demo.com`, password `Password@123`.

## Build & run locally
Requirements: JDK 17+ and Maven 3.9+ (or Docker).
```bash
mvn clean package          # compile + run tests
java -jar target/job-portal-backend-1.0.0.jar
# open http://localhost:8080  ->  Swagger at /swagger-ui.html
```
Docker: `docker build -t job-portal . && docker run -p 8080:8080 job-portal`

## Configuration (env vars)
| Var | Default | Notes |
|---|---|---|
| `PORT` | 8080 | set by host |
| `JWT_SECRET` | dev value | **set a 32+ char secret in production** |
| `DATABASE_URL`, `DB_USER`, `DB_PASS` | H2 in-memory | e.g. `jdbc:postgresql://host/db` for a free Neon/Supabase Postgres (data then persists) |

## Deploy free on Render (no credit card)
1. Push this folder to GitHub.
2. render.com → New → **Blueprint** (or Web Service) → pick the repo → it detects `render.yaml`/`Dockerfile` → Free plan → Deploy.
3. Wait ~5–8 min for the build. Your URL: `https://job-portal-backend-xxxx.onrender.com`.
Note: the free tier sleeps after ~15 min idle (first request takes ~30–60 s) and H2 data resets on restart. Seed data is recreated on each start, so the demo always works.

## Demo walkthrough (for the video, ~4 min)
1. Open the live URL → Swagger UI.
2. `POST /api/auth/login` as employer → copy token → **Authorize**.
3. `POST /api/jobs` to create a job; `GET /api/employer/jobs`.
4. Register a new candidate → login → authorize with the new token.
5. `GET /api/jobs?keyword=java`, then `POST /api/jobs/{id}/apply`; apply twice to show the duplicate error.
6. Switch back to employer → `GET /api/jobs/{id}/applications` → `PATCH /api/applications/{id}/status` = SHORTLISTED.
7. Candidate → `GET /api/applications/me` shows the new status.
8. Show a 403 (candidate calling `POST /api/jobs`) and a 401 (no token). Briefly show the code layers and ER diagram.
