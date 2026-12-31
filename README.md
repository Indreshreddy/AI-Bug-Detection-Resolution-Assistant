# AI-Powered Software Bug Detection & Resolution Assistant

A full-stack portfolio project starter with React, Spring Boot 3, Java 21, PostgreSQL, JWT security, project roles, bug tracking, duplicate detection, comments, assignments, SQL dashboard reports, and optional OpenAI analysis/chat.

## Included
- Registration/login with BCrypt + JWT
- `ADMIN` and `DEVELOPER` roles
- Project membership checks on project/bug endpoints
- Projects, bug reports, status/severity, assignments, comments
- Duplicate detection using normalized title + project
- Dashboard SQL aggregates
- OpenAI bug analysis and chat endpoints (optional; app works without a key)
- Validation, centralized error responses, request limits for AI endpoints
- Docker Compose for PostgreSQL and Dockerfiles for backend/frontend
- React dashboard with login/register, project/bug list, bug creation, status, AI analysis

## Requirements
- Java 21
- Maven 3.9+
- Node.js 20+
- Docker Desktop (recommended) OR PostgreSQL 15+

## Run with Docker database
From project root:
```bash
docker compose up -d
```
Database:
- database: `bug_assistant`
- username: `buguser`
- password: `change-this-local-password`
- port: `5432`

## Run backend
```bash
cd backend
mvn spring-boot:run
```
API: http://localhost:8080

Optional PowerShell environment variables:
```powershell
$env:JWT_SECRET="replace-with-a-long-random-secret-at-least-32-bytes"
$env:OPENAI_API_KEY="your-api-key"
$env:OPENAI_MODEL="gpt-4.1-mini"
mvn spring-boot:run
```
Do not put secrets in source files or commit them to GitHub. `OPENAI_API_KEY` is optional; AI endpoints return a clear error when it is not configured.

## Run frontend
Open another terminal:
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173

## First use
1. Register the first account. The first registered user is automatically `ADMIN`; later users are `DEVELOPER`.
2. Create a project.
3. Add bugs and use the AI analysis button if an API key is configured.
4. Add team members to a project with the admin membership endpoint.

## Main API routes
- `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me`
- `POST /api/projects`, `GET /api/projects`, `POST /api/projects/{id}/members`
- `POST /api/bugs`, `GET /api/bugs?projectId=`, `GET /api/bugs/{id}`, `PATCH /api/bugs/{id}/status`, `PATCH /api/bugs/{id}/assignee`
- `POST /api/bugs/{id}/comments`, `GET /api/bugs/{id}/comments`
- `POST /api/bugs/{id}/analyze`
- `POST /api/ai/chat`
- `GET /api/reports/dashboard?projectId=`

## Security and deployment checklist
This is a production-oriented learning starter, not a security-certified production service. Before public deployment:
- Set strong secrets through your hosting provider's secret manager.
- Configure HTTPS, allowed frontend origins, database backups, monitoring and log retention.
- Add email verification, password reset, account lockout, refresh-token rotation/revocation and audit logging.
- Review authorization rules and run dependency/security scans and automated integration tests.
- Set provider-side OpenAI budget alerts; the backend also applies per-user request throttling.
- Never expose the OpenAI key in React, browser storage, or GitHub.

The Dockerfiles are deployment building blocks; actual hosting requires creating accounts and configuring environment variables on your chosen host.
