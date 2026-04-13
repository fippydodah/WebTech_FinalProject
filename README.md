# Project Pulse

A full-stack peer-evaluation tool for senior design sections (TCU CS).
Implements the use cases described in `3 Use Cases.pdf`.

## Stack
- **Frontend:** Vue 3 + Vuetify 3 (Vite)
- **Backend:** Spring Boot 3.3 (Java 21) — Spring Boot 4 was specified but is not yet GA; 3.3 is the latest stable release and uses the same programming model. Upgrade the `spring-boot.version` in `backend/pom.xml` when 4.x ships.
- **Database:** PostgreSQL 16
- **Auth:** JWT (stateless)
- **Deployment:** Azure App Service (backend) + Azure Static Web Apps (frontend) + Azure Database for PostgreSQL

## Quick start (local)

```bash
# 1. Start Postgres
docker compose up -d db

# 2. Backend
cd backend
./mvnw spring-boot:run
# API on http://localhost:8080

# 3. Frontend (new terminal)
cd frontend
npm install
npm run dev
# UI on http://localhost:5173
```

A default admin is seeded on first boot:
- email: `admin@tcu.edu`
- password: `admin123`  (change immediately)

## Use-case coverage

| Area | Use Cases | Status |
|---|---|---|
| Rubrics | UC-1 | ✅ |
| Sections | UC-2..UC-6 | ✅ |
| Teams | UC-7..UC-10, UC-14 | ✅ |
| Team membership | UC-12, UC-13, UC-19, UC-20 | ✅ |
| Student mgmt | UC-11, UC-15..UC-17, UC-25, UC-26 | ✅ |
| Instructor mgmt | UC-18, UC-21..UC-24, UC-30 | ✅ |
| WAR | UC-27 | ✅ |
| Peer Eval | UC-28, UC-29 | ✅ |
| Reports | UC-31..UC-34 | ✅ |

## Azure deployment

See `docs/DEPLOYMENT.md` for a step-by-step Azure deployment using:
- `az webapp up` for the Spring Boot jar
- `az staticwebapp create` for the Vue bundle
- Azure Database for PostgreSQL Flexible Server

## Repo layout
```
backend/   Spring Boot REST API
frontend/  Vue 3 SPA
docker-compose.yml
```
