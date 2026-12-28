# TaskTracker – Spring Boot

A RESTful task management API built with Spring Boot, PostgreSQL, and JWT authentication. This project is a Spring Boot implementation of my TaskTracker API, focusing on secure authentication, user-owned tasks, automated testing, and containerized deployment.

## Tech Stack

- Java 25
- Spring Boot 4
- Spring Security and JWT
- Spring Data JPA / Hibernate
- PostgreSQL 17
- Flyway database migrations
- Maven
- JUnit 5, Testcontainers
- Docker and Docker Compose
- GitHub Actions

## API Endpoints

Base URL: `http://localhost:8083`

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/api/auth/register` | Register a user | Public |
| POST | `/api/auth/login` | Authenticate and receive a JWT | Public |
| GET | `/api/tasks` | Get the current user's tasks | Required |
| GET | `/api/tasks/{id}` | Get a task by ID | Required |
| POST | `/api/tasks` | Create a task | Required |
| PUT | `/api/tasks/{id}/complete` | Mark a task as complete | Required |
| DELETE | `/api/tasks/{id}` | Delete a task | Required |
| GET | `/actuator/health` | Health check | Public |

Protected endpoints require a bearer token:

`Authorization: Bearer <your-token>`

## Run with Docker Compose

### Prerequisites

- Docker Desktop
- Git

### 1. Clone the repository

```bash
git clone https://github.com/alikassem877/tasktracker-spring.git
cd tasktracker-spring
```

### 2. Configure environment variables

Copy the example environment file:

```powershell
Copy-Item .env.example .env
```

Edit `.env` and replace the placeholder database password and JWT secret with strong, unique values.

Never commit `.env`.

### 3. Start the application

```bash
docker compose up --build -d
```

The API will be available at:

`http://localhost:8083`

Health check:

`http://localhost:8083/actuator/health`

View logs:

```bash
docker compose logs -f api
```

## Run Tests

Run the complete Maven verification lifecycle:

```powershell
.\mvnw.cmd -B verify
```

Integration tests use Testcontainers with PostgreSQL.

## Architecture and Security Decisions

- **JWT authentication:** Stateless bearer-token authentication.
- **Password security:** Passwords are hashed using BCrypt.
- **Login behavior:** A dummy BCrypt hash is used for unknown email addresses to reduce timing differences between authentication failures.
- **Task ownership:** Users can access only their own tasks. Requests for another user's task return 404.
- **Database migrations:** Flyway manages schema changes; Hibernate uses `ddl-auto=validate`.
- **Testing:** PostgreSQL integration tests run through Testcontainers.
- **Container security:** Multi-stage Docker build with a non-root runtime user.
- **CI:** GitHub Actions runs Maven verification on pushes and pull requests targeting `main`.

## Known Gaps and Future Improvements

- Login rate limiting is not implemented in this Spring Boot version.
- Role-based authorization.
- Refresh-token support.
- Additional API documentation and integration coverage.

## CI Status

[![CI](https://github.com/alikassem877/tasktracker-spring/actions/workflows/ci.yml/badge.svg)](https://github.com/alikassem877/tasktracker-spring/actions/workflows/ci.yml)

## Related Project

A .NET version of the same TaskTracker API is available in my `TaskTracker` repository.

## License

This project is intended for learning and portfolio demonstration.

The Angular frontend is available in the [TaskTracker Angular](https://github.com/alikassem877/tasktracker-angular) repository.
