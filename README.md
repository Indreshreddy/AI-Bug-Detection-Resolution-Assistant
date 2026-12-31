# AI-Powered Software Bug Detection & Resolution Assistant
## 🚀 Live Demo

Try the deployed application:

👉 [Open Live Demo](https://ai-bug-detection-resolution-assista.vercel.app/)

An AI-assisted, full-stack software bug management and resolution platform built to support real-world collaboration between Admins, Testers, and Developers.

The platform provides centralized project management, bug reporting, developer assignment, status tracking, tester verification, project archiving, analytics, and Google Gemini-powered bug analysis and code assistance.

It is designed to bring the software development and testing workflow into one collaborative workspace.

---

## Project Overview

In software development teams, identifying bugs, assigning them to developers, tracking fixes, and verifying resolutions are important activities.

This application provides a centralized platform where teams can manage these activities through role-based access and a structured bug lifecycle.

It combines traditional bug tracking with AI-assisted analysis to help developers understand potential issues and explore possible solutions.

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, JavaScript, HTML, CSS |
| Backend | Java 21, Spring Boot 3.4.2 |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Authentication | Spring Security, JWT |
| Password Security | BCrypt |
| AI Integration | Google Gemini API |
| Build Tool | Maven |
| API Testing | Postman |
| Version Control | Git, GitHub |
| Development Tools | Eclipse, Visual Studio Code |

## System Architecture

The application follows a frontend-backend-database architecture.

```text
             USERS
       ADMIN / TESTER / DEVELOPER
                 |
                 v
          REACT FRONTEND
                 |
          REST API REQUESTS
                 |
                 v
       JAVA SPRING BOOT BACKEND
                 |
       +---------+----------+
       |         |          |
       v         v          v
   SECURITY   SERVICES   AI SERVICE
   JWT/RBAC   BUSINESS   GEMINI API
              LOGIC
       |
       v
   POSTGRESQL DATABASE
```

- React provides the user interface.
- Spring Boot handles business logic and REST APIs.
- Spring Security and JWT handle authentication and authorization.
- PostgreSQL stores users, projects, bugs, assignments, comments, and verification records.
- Google Gemini provides AI-assisted bug analysis and code checking.

## User Roles and Responsibilities

The application supports three roles with different responsibilities.

### 1. ADMIN

The Admin manages project operations and team coordination.

- Access the admin overview dashboard.
- Monitor users, projects, and bug statistics.
- Manage project membership.
- Add and remove developers from projects.
- Assign developers to reported bugs.
- View project details and project statistics.
- Archive projects that are no longer active.
- Restore previously archived projects.
- Access archived project records.

### 2. TESTER

The Tester handles bug reporting and verification.

- Report software bugs with titles and descriptions.
- Select bug severity.
- View project bug reports.
- Add comments and testing information.
- Create projects where permitted by the application.
- Review fixes submitted by developers.
- Verify whether a reported bug has actually been resolved.
- Mark a fix as resolved or not resolved.
- Provide verification comments and supporting evidence.
- Reopen bugs when the reported issue still exists.

### 3. DEVELOPER

The Developer handles assigned bugs and implementation work.

- View assigned bug reports.
- Understand bug descriptions and severity.
- Update bug progress.
- Move bugs through development stages.
- Add comments and communicate with testers.
- Submit completed fixes for testing.
- Use AI-powered bug analysis.
- Use the AI Code Checker to review code and obtain AI-assisted suggestions.

## Core Features

### Authentication and Security

- User registration and login.
- JWT-based authentication.
- Password hashing using BCrypt.
- Role-based access control.
- Protected API endpoints.
- Project membership and access checks.
- Validation and centralized exception handling.

### Project Management

- Project creation and management.
- Project-specific bug tracking.
- Project membership management.
- Developer addition and removal.
- Project details and statistics.
- Project archiving and restoration.
- Archived projects are separated from active project listings.
- Historical project and bug information is retained.

### Bug Management

- Create and report bugs.
- View and track bug reports.
- Bug severity classification.
- Assign bugs to developers.
- Track bug status.
- Detect potential duplicate bugs using normalized titles within the same project.
- View bug comments and discussion history.
- Manage bugs within their associated projects.

### Bug Verification Workflow

A developer completing a fix does not automatically mean that the bug is resolved.

The application includes a tester verification process.

**Bug lifecycle:**

```text
OPEN
  |
  v
IN_PROGRESS
  |
  v
COMPLETED
  |
  v
READY_FOR_TESTING
  |
  +------ Tester Verification ------+
  |                                 |
  v                                 v
RESOLVED                         NOT_RESOLVED
                                    |
                                    v
                                 REOPENED
                                    |
                                    v
                              Further Fixing
```

- Developers work on assigned bugs and submit completed fixes.
- Testers review the actual application.
- Testers provide verification comments and optional evidence.
- Successful fixes can be marked RESOLVED.
- Unsuccessful fixes can be marked NOT_RESOLVED and reopened for further work.

### AI-Powered Features

The application integrates Google Gemini AI to assist with software debugging activities.

**AI Bug Analysis**
- Analyze reported bug descriptions.
- Help identify possible causes.
- Generate potential debugging approaches.
- Suggest possible solutions.

**AI Code Checker**
- Allows developers to submit code for AI-assisted checking.
- Helps identify potential coding issues.
- Provides suggested corrections and improvements.

AI-generated suggestions are intended to assist developers, not replace engineering judgment. Developers must review generated code before applying changes and maintain backups or Git version history to recover from incorrect modifications.

### Dashboard and Reporting

The application provides dashboard and reporting functionality.

- Admin overview dashboard.
- Total user statistics.
- Role-wise user statistics.
- Total, active, and archived project counts.
- Project-wise bug statistics.
- Bug status information.
- Project details and progress monitoring.
- Database-backed reporting.

### Collaboration

- Bug comments.
- Developer assignments.
- Tester verification feedback.
- Shared project information.
- Role-based collaboration throughout the bug lifecycle.

---

## Database Design

PostgreSQL is used as the primary relational database.

The backend uses Spring Data JPA and Hibernate for persistence and database operations.

The main domain entities include:

- AppUser
- Project
- ProjectMember
- BugReport
- BugComment
- BugVerificationReport

The database maintains relationships between users, projects, project members, bug reports, comments, and verification records.

## Backend API

The backend exposes REST APIs for the application's major operations.

Main API groups include:

| API group | Responsibility |
|---|---|
| `/api/auth` | Registration, login, and user authentication |
| `/api/projects` | Project operations and membership management |
| `/api/bugs` | Bug reporting, tracking, assignment, and comments |
| `/api/bugs` | Bug analysis using AI |
| `/api/bug-verifications` | Bug verification operations |
| `/api/reports` | Dashboard and reporting |
| `/api/ai` | AI-related operations |

All protected operations are handled through the backend security layer and role-based access rules.

## Project Structure

```text
AI-Bug-Detection-Resolution-Assistant/
│
├── backend/
│   ├── src/main/java/com/placement/bugassistant/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   │
│   ├── src/main/resources/
│   │   └── application.properties
│   │
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── main.jsx
│   │   └── style.css
│   │
│   ├── Dockerfile
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
├── docker-compose.yml
├── .gitignore
└── README.md
```

## Local Setup and Execution

### Prerequisites

- Java 21
- Maven
- Node.js 20+
- PostgreSQL
- Google Gemini API key for AI functionality

### 1. Clone the repository

```bash
git clone https://github.com/Indreshreddy/AI-Bug-Detection-Resolution-Assistant.git

cd AI-Bug-Detection-Resolution-Assistant
```

### 2. Configure the database

Create or configure a PostgreSQL database for the application.

Configure the backend database connection using environment variables:

```text
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
```

The database URL and other application settings should match the backend configuration.

### 3. Configure Gemini AI

Set the Gemini API key as an environment variable:

```text
GEMINI_API_KEY=your_gemini_api_key
```

Keep API keys and database credentials private. Never commit them to GitHub.

### 4. Run the backend

Open a terminal:

```bash
cd backend
mvn spring-boot:run
```

Backend:

`http://localhost:8080`

### 5. Run the frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend:

`http://localhost:5173`

### 6. Access the application

Open the frontend in your browser, register or log in, and use the features available to your assigned role.

---

## Deployment and Production Considerations

The project includes Dockerfiles and Docker Compose configuration as deployment building blocks.

For a public deployment, configure:

- A managed PostgreSQL database.
- A hosted Spring Boot backend.
- A hosted React frontend.
- Environment variables and secret management.
- HTTPS and appropriate CORS settings.
- Persistent database storage and backups.
- Monitoring and application logs.
- Production authentication and authorization settings.

Additional production hardening should include email verification, password recovery, account protection, audit logging, token lifecycle improvements, security scans, and automated integration tests.

**Deployment status:** Local development and GitHub source control are established. Public hosting and production configuration are the next deployment phase.

---

## Future Improvements

- Automated testing and CI/CD pipelines.
- Email notifications for assignments and bug status changes.
- Advanced bug analytics and reporting.
- Audit trails for important project operations.
- Enhanced AI debugging workflows.
- Production monitoring and observability.
- Additional automated security and integration tests.

## Project Objective

The goal of this project is to demonstrate how modern full-stack technologies and AI can be combined to build a collaborative software engineering platform.

It brings together backend development, frontend development, relational database management, authentication, authorization, REST APIs, AI integration, project management, and software testing workflows in one application.

## Repository

GitHub: https://github.com/Indreshreddy/AI-Bug-Detection-Resolution-Assistant

**Project:** AI-Powered Software Bug Detection & Resolution Assistant

**Developer:** Indreshreddy
