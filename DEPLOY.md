# Project Pulse — Deployment Guide

## Local Development

### Prerequisites
- JDK 21, Maven 3.9+
- Node 20+
- Docker (optional, for Postgres)

### 1. Start Postgres
```
docker compose up -d
```

### 2. Run the backend
```
cd backend
./mvnw spring-boot:run
# or for in-memory H2:
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```
Backend listens on `http://localhost:8080`. Default seeded admin: `admin@tcu.edu / admin123`.

### 3. Run the frontend
```
cd frontend
npm install
npm run dev
```
Frontend serves at `http://localhost:5173` and proxies `/api` to `localhost:8080`.

## Microsoft Azure Deployment

### Architecture
- **Backend**: Azure App Service for Containers (Linux) — runs `backend/Dockerfile`
- **Frontend**: Azure Static Web Apps (or App Service) — built `frontend/dist`
- **Database**: Azure Database for PostgreSQL — Flexible Server

### Steps

#### 1. Provision PostgreSQL
```
az postgres flexible-server create \
  --resource-group rg-pulse \
  --name pulse-db \
  --location southcentralus \
  --admin-user pulse \
  --admin-password '<strong-password>' \
  --sku-name Standard_B1ms --tier Burstable \
  --version 16 --public-access 0.0.0.0
az postgres flexible-server db create -g rg-pulse -s pulse-db -d pulse
```

#### 2. Build & push backend image
```
az acr create -g rg-pulse -n pulseacr --sku Basic
az acr login -n pulseacr
docker build -t pulseacr.azurecr.io/pulse-backend:latest backend
docker push pulseacr.azurecr.io/pulse-backend:latest
```

#### 3. Deploy backend to App Service
```
az appservice plan create -g rg-pulse -n pulse-plan --is-linux --sku B1
az webapp create -g rg-pulse -p pulse-plan -n pulse-api \
  --deployment-container-image-name pulseacr.azurecr.io/pulse-backend:latest

az webapp config appsettings set -g rg-pulse -n pulse-api --settings \
  DB_URL='jdbc:postgresql://pulse-db.postgres.database.azure.com:5432/pulse?sslmode=require' \
  DB_USER='pulse' DB_PASSWORD='<strong-password>' \
  JWT_SECRET='<random-32+ byte string>' \
  MAIL_HOST='smtp.sendgrid.net' MAIL_PORT='587' \
  MAIL_USER='apikey' MAIL_PASSWORD='<sendgrid-api-key>' \
  MAIL_AUTH='true' MAIL_TLS='true' \
  REGISTRATION_BASE_URL='https://pulse-web.azurestaticapps.net/register'
```

#### 4. Deploy frontend to Static Web Apps
```
cd frontend
npm install
VITE_API_BASE='https://pulse-api.azurewebsites.net/api/v1' npm run build
az staticwebapp create -g rg-pulse -n pulse-web -l eastus2 \
  --source ./dist --branch main
```

Or push `frontend/dist` to an Azure Storage static site, fronted by Azure CDN.

#### 5. Verify
- Backend health: `https://pulse-api.azurewebsites.net/actuator/health`
- Frontend: `https://pulse-web.azurestaticapps.net`
- Sign in with the seeded admin and start adding rubrics, sections, teams, and inviting users.

## Environment Variables Reference

| Variable | Purpose |
|---|---|
| `DB_URL` | JDBC URL for PostgreSQL |
| `DB_USER` / `DB_PASSWORD` | Database credentials |
| `JWT_SECRET` | HMAC key for JWT signing (≥32 bytes) |
| `MAIL_HOST`/`MAIL_PORT`/`MAIL_USER`/`MAIL_PASSWORD` | SMTP for invitation emails |
| `REGISTRATION_BASE_URL` | Frontend registration URL embedded in invitations |
| `PORT` | Backend listen port (App Service injects this automatically) |
