# TaskTracker — Spring Boot + Angular

Full-stack task management application built with Spring Boot, Angular, and Microsoft SQL Server.

## Technology Stack

- Backend: Java 25, Spring Boot, Spring Security, Spring Data JPA
- Frontend: Angular, TypeScript
- Database: Microsoft SQL Server 2022
- Migrations: Flyway
- Infrastructure: Docker, Docker Compose
- CI: GitHub Actions

## Project Structure

- `backend/` — Spring Boot REST API
- `frontend/` — Angular application
- `compose.yaml` — Full-stack Docker Compose configuration
- `.github/workflows/` — Backend and frontend CI workflows

## Run with Docker Compose

1. Copy `.env.example` to `.env`.
2. Set strong values for the environment variables.
3. Start the application:

   `docker compose up --build -d`

### Local URLs

- Angular: http://localhost:8085
- API: http://localhost:8083
- API health: http://localhost:8083/actuator/health
- SQL Server: `localhost,14334`

Stop the application:

`docker compose down`

## Local Development

Backend:

`cd backend`

`.\mvnw.cmd spring-boot:run`

Frontend:

`cd frontend`

`npm ci`

`npm start`

## Configuration

The root `.env` file contains local Docker Compose configuration and must never be committed.

See `.env.example` for the required variables.
