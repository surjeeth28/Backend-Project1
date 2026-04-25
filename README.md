# Workout Tracker API

Spring Boot REST API for a workout tracker application with:

- JWT authentication
- SQL persistence with JPA
- seeded exercise catalog
- workout scheduling and ownership rules
- progress reports
- OpenAPI documentation
- unit/integration tests

## Tech Stack

- Java 23
- Spring Boot
- Spring Security
- Spring Data JPA
- H2 SQL database
- JWT via `jjwt`
- OpenAPI via `springdoc`

## Database Schema

### `users`

Stores account data used for authentication and workout ownership.

| Column | Type | Notes |
| --- | --- | --- |
| `id` | bigint | Primary key |
| `full_name` | varchar | User display name |
| `email` | varchar | Unique login |
| `password_hash` | varchar | BCrypt encoded password |
| `created_at` | timestamp | Audit field |

### `exercises`

Seeded exercise catalog used when building workouts.

| Column | Type | Notes |
| --- | --- | --- |
| `id` | bigint | Primary key |
| `name` | varchar | Exercise name |
| `description` | varchar | Short explanation |
| `category` | varchar | cardio, strength, flexibility |
| `muscle_group` | varchar | chest, back, legs, etc. |

### `workouts`

A scheduled or completed workout plan owned by one user.

| Column | Type | Notes |
| --- | --- | --- |
| `id` | bigint | Primary key |
| `user_id` | bigint | FK to `users` |
| `title` | varchar | Workout title |
| `notes` | text | Comments from user |
| `status` | varchar | `PLANNED`, `COMPLETED`, `CANCELLED` |
| `scheduled_at` | timestamp | Scheduled date/time |
| `completed_at` | timestamp | Completion timestamp |
| `created_at` | timestamp | Audit field |
| `updated_at` | timestamp | Audit field |

### `workout_exercises`

Exercises attached to a workout, including performance targets.

| Column | Type | Notes |
| --- | --- | --- |
| `id` | bigint | Primary key |
| `workout_id` | bigint | FK to `workouts` |
| `exercise_id` | bigint | FK to `exercises` |
| `exercise_order` | int | Display order |
| `sets_count` | int | Number of sets |
| `reps_count` | int | Number of reps |
| `weight` | decimal | Weight in kg |
| `notes` | varchar | Optional item comment |

## REST API Endpoints

### Auth

- `POST /api/auth/signup`
- `POST /api/auth/login`
- `POST /api/auth/logout`

### Exercises

- `GET /api/exercises`

### Workouts

- `POST /api/workouts`
- `GET /api/workouts?status=PLANNED`
- `GET /api/workouts/{id}`
- `PUT /api/workouts/{id}`
- `PATCH /api/workouts/{id}/status`
- `DELETE /api/workouts/{id}`

### Reports

- `GET /api/reports/progress?from=2026-04-01T00:00:00&to=2026-04-30T23:59:59`

## Example Requests

### Sign Up

```http
POST /api/auth/signup
Content-Type: application/json

{
  "fullName": "Alex Carter",
  "email": "alex@example.com",
  "password": "StrongPass123"
}
```

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "alex@example.com",
  "password": "StrongPass123"
}
```

### Logout

```http
POST /api/auth/logout
Authorization: Bearer <jwt>
```

This API uses stateless JWT authentication, so logout is implemented as a client-side token discard. The endpoint is included for completeness and future extension if you later want token blacklisting or refresh-token revocation.

### Create Workout

```http
POST /api/workouts
Authorization: Bearer <jwt>
Content-Type: application/json

{
  "title": "Push Day",
  "notes": "Increase bench press by 2.5kg",
  "scheduledAt": "2026-04-27T18:30:00",
  "items": [
    {
      "exerciseId": 1,
      "sets": 4,
      "reps": 8,
      "weight": 60.0,
      "notes": "Controlled tempo"
    },
    {
      "exerciseId": 2,
      "sets": 3,
      "reps": 12,
      "weight": 22.5,
      "notes": "Warm up shoulders"
    }
  ]
}
```

## OpenAPI

When the app is running:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Running Locally

This environment does not currently have Maven installed, so the source code is scaffolded but not executed here.

Once Maven is available, run:

```bash
mvn spring-boot:run
```

Then run tests with:

```bash
mvn test
```
