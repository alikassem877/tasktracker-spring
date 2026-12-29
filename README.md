# TaskTracker — Spring Boot + Angular

A full-stack task management application built with **Spring Boot, Angular, and relational databases**. The application includes JWT-based authentication and task management, with Docker-based local development and cloud deployment.

## Live Demo

- **Frontend:** https://tasktracker-spring-frontend.onrender.com
- **Backend API:** https://tasktracker-spring-api.onrender.com
- **API Health:** https://tasktracker-spring-api.onrender.com/actuator/health

> The backend is hosted on Render's free instance and may take 50 seconds or more to respond after inactivity.

## Technology Stack

### Backend
- Java 25
- Spring Boot 4
- Spring Security
- Spring Data JPA
- JWT Authentication
- Maven

### Frontend
- Angular
- TypeScript

### Database & Infrastructure
- PostgreSQL — production deployment
- Microsoft SQL Server 2022 — local Docker Compose environment
- Flyway database migrations
- Docker and Docker Compose
- GitHub Actions CI

## Architecture

The application uses a separate frontend and backend:

- **Angular:** Provides the user interface.
- **Spring Boot:** Exposes REST API endpoints and handles authentication and application logic.
- **PostgreSQL:** Stores production application data.
- **SQL Server:** Supports the local Docker Compose environment.

## Project Structure

```text
tasktracker-spring/
├── .github/
│   └── workflows/
├── backend/
│   └── Spring Boot application
├── frontend/
│   └── Angular application
├── compose.yaml
├── .env.example
├── .gitignore
└── README.md
```

## Run with Docker Compose

The local Docker Compose environment uses Microsoft SQL Server.

1. Copy `.env.example` to `.env`.
2. Configure strong values for the environment variables.
3. Start the application:

```bash
docker compose up --build -d
```

### Local URLs

| Service | URL |
|---|---|
| Angular | http://localhost:8085 |
| Spring Boot API | http://localhost:8083 |
| API Health | http://localhost:8083/actuator/health |
| SQL Server | localhost,14334 |

Stop the application:

```bash
docker compose down
```

## Local Development

### Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Configure the required database and application environment variables for your local setup.

### Frontend

```powershell
cd frontend
npm ci
npm start
```

## Database Migrations

Flyway manages database schema changes.

The application validates the database schema through Hibernate and applies migrations through Flyway.

PostgreSQL and SQL Server use their respective migration configurations.

## Continuous Integration

GitHub Actions runs automated backend and frontend CI workflows to validate changes.

## Deployment

The application is deployed using Render:

- Angular frontend: Render Static Site
- Spring Boot backend: Render Web Service using Docker
- PostgreSQL: Render managed database

Production configuration is supplied through Render environment variables. Secrets and database credentials are not stored in the repository.

## Configuration & Security

- The root `.env` file is for local Docker Compose configuration and must never be committed.
- Use `.env.example` as the configuration template.
- Production secrets are configured through Render environment variables.
- CORS is configured to allow the deployed frontend origin.
- JWT authentication protects secured API endpoints.
