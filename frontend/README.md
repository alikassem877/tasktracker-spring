# TaskTracker Angular

An Angular frontend for the [TaskTracker Spring Boot API](https://github.com/alikassem877/tasktracker-spring).

## Tech Stack

- Angular 22
- TypeScript
- RxJS and Angular Signals
- Reactive Forms
- Spring Boot REST API
- JWT Authentication
- PostgreSQL
- Docker, Nginx

## Features

- User registration and login
- JWT authentication
- Protected routes
- Create, view, complete, and delete tasks
- Task search
- Loading, error, and empty states
- Responsive dashboard

## Run Locally

```powershell
npm install
npm run start
```

## Run with Docker

```powershell
docker compose up --build -d
```

Open: http://localhost:8084

## Tests

```powershell
npm run lint
npm test -- --watch=false
npm run build
```

**Current results:** 18 tests passing across 5 files.

## Docker Images

| Image | Size |
|---|---:|
| Angular + Nginx | 92.7 MB |
| Spring Boot API | 557 MB |

## API Endpoints

| Method | Endpoint |
|---|---|
| POST | `/api/auth/register` |
| POST | `/api/auth/login` |
| GET | `/api/tasks` |
| GET | `/api/tasks/{id}` |
| POST | `/api/tasks` |
| PUT | `/api/tasks/{id}/complete` |
| DELETE | `/api/tasks/{id}` |

Task endpoints require JWT authentication.

## Known Limitations

- Access tokens are stored in memory.
- Refresh tokens are not implemented.
- Search is client-side.
- Production API deployment is pending; Docker Compose runs the Spring Boot API locally.

## Related Projects

- [TaskTracker Spring Boot](https://github.com/alikassem877/tasktracker-spring)
- [TaskTracker .NET](https://github.com/alikassem877/TaskTracker)


## React vs Angular: What I Noticed

- **State:** React uses hooks such as `useState`; Angular provides Signals for reactive state.
- **Forms:** React commonly uses controlled inputs; Angular provides Reactive Forms with built-in validation.
- **HTTP:** Angular `HttpClient` works with RxJS Observables. In React, TanStack Query can manage server state, caching, and refetching.
- **Dependency Injection:** Angular has built-in services and `inject()`. React commonly shares dependencies through Context and custom hooks.

Both frameworks solve similar problems, but Angular provides more built-in structure, while React gives developers more flexibility in choosing libraries.
