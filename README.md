# Gym Management System — Group 5

A full-stack gym management application for classes, registrations, memberships, and revenue reports.

## Technology

- Backend: Java 21, Spring Boot, Spring Security, Spring Data JPA
- Database: MySQL
- Frontend: React and Vite

## Demo and project files

- Demo video: [Watch the demo](https://youtu.be/9U-aAgJOD4I)
- Supporting files: `media_and_thunder_client/`
  - ERD and MySQL table screenshots
  - Thunder Client collection: `thunder-collection_Gym API.json`
  - Thunder Client run-results screenshot: `thunder_run_results.png`
  - Permissions table

## Run locally

### Requirements

Install Java 21, Node.js/npm, and MySQL.

### 1. Create the database

In MySQL Workbench, create the database:

CREATE DATABASE gym_db;


The application creates or updates its tables when it starts. The default database URL is `jdbc:mysql://localhost:3306/gym_db`.

### 2. Start the backend

From the repository root, open PowerShell:

cd server\gym
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
.\mvnw.cmd spring-boot:run


If your MySQL server uses a different URL, set `DB_URL` in the same PowerShell session before starting the server:

$env:DB_URL = "jdbc:mysql://your-host:3306/gym_db"


The backend runs at `http://localhost:8080`.

Use your own local MySQL credentials. Do not commit credentials to the repository or share them. Public signup creates `MEMBER` accounts only; it does not create administrator or trainer accounts. Provision those roles only in a controlled development or deployment setup.

### 3. Start the frontend

In a second PowerShell window, from the repository root:

cd client
npm install
npm run dev


Open the Vite URL printed in the terminal, normally `http://localhost:5173`. The backend currently allows browser requests from that origin. If Vite selects a different port, update the allowed origin in `SecurityConfig` to match.

The frontend keeps authentication state in memory, so refreshing the page signs the user out.

## Features and business rules

- Public users can view the class schedule and register for an account.
- New accounts are always assigned the `MEMBER` role; the client cannot choose a role.
- Administrators can create, update, and delete classes and view revenue reports.
- Trainers and administrators can view class rosters.
- Members can register for classes and view or cancel their own registrations. Administrators can manage any member registration.
- Registration requires an active membership that has not expired. Duplicate registrations are rejected.
- When a class is full, a new registration is waitlisted. A confirmed registration consumes a punch-card entry when applicable.
- Registration and cancellation operations are transactional. When a confirmed registration is cancelled, the next eligible waitlisted member is promoted.
- A punch-card entry is refunded only when a confirmed registration is cancelled more than three hours before the class.
- Administrators can create a membership and its associated approved payment record. This records a payment in the application; it does not process a real payment through a payment provider.

## Data model overview

- **User and role:** The `user` table stores accounts with the `ADMIN`, `TRAINER`, or `MEMBER` role.
- **Trainer and class:** One trainer can teach multiple classes; each class has an assigned trainer.
- **Member and membership:** A member can have membership records over time. A membership stores its type, dates, status, and any remaining punch-card entries.
- **Membership and payment:** Payment records are associated with memberships.
- **Member and class registration:** `registration` is the join entity between a member and a class. It stores registration status and time. Status values include `CONFIRMED`, `WAITLIST`, and `CANCELLED`.

## API access

The API uses HTTP Basic authentication for protected routes.

| Endpoint | Access |
|---|---|
| `POST /api/auth/register` | Public |
| `POST /api/auth/login` | Authenticated |
| `GET /api/classes` and `GET /api/classes/{id}` | Public |
| `POST`, `PUT`, `DELETE /api/classes/**` | Admin |
| `GET /api/classes/{id}/registrations` | Trainer or admin |
| `/api/registrations/**` | Member or admin; members are additionally restricted to their own registrations |
| `/api/admin/**` | Admin |
| `/api/reports/**` | Admin |

Unauthenticated requests to protected endpoints should receive `401`; authenticated users without permission should receive `403`.

## Responses and validation

Request DTOs use validation annotations, and invalid request payloads return `400`. Other important responses include:

- `201` — resource created
- `204` — class deleted
- `404` — resource not found
- `409` — conflict, such as a duplicate registration or a class that cannot be deleted because it has registrations
- `401` — authentication required or failed
- `403` — authenticated user lacks permission
- `500` — unexpected server error; the response is generic and details are logged by the server

## Testing

Run the backend tests from `server\gym`:

.\mvnw.cmd test

Run the frontend lint and production build from `client`:

npm run lint
npm run build

The Thunder Client collection is in `media_and_thunder_client/thunder-collection_Gym API.json`. Its Basic Auth values and resource IDs must match the local test database. The checked-in collection is a partial set of requests; it does not yet demonstrate every endpoint, invalid-input case, and permission-matrix outcome. Run it against a development database, then update the collection and screenshot with the actual results. Some requests create or modify data.

## Requirements traceability

| Requirement | Implementation | Verification status |
|---|---|---|
| Public registration always assigns `MEMBER` | `AuthController` | Implemented; add/run a request that submits `"role": "ADMIN"` and verifies the returned role is `MEMBER` |
| Role-based API access | `SecurityConfig`, `RegistrationService` | Implemented; the collection does not yet cover the full permission matrix |
| Admin class create, update, and delete | `GymClassController`, `GymClassService` | Implemented; add/run success and failure cases for each operation |
| Class request validation | `GymClassRequest`, `GymClassController` | Implemented; add/run invalid-payload cases expecting `400` |
| Registration rules and waitlist | `RegistrationController`, `RegistrationService` | Implemented; add/run success, duplicate, membership, and waitlist scenarios |
| Registration ownership and cancellation rules | `RegistrationController`, `RegistrationService` | Implemented; verify member-own, other-member, admin, and refund-window cases |
| Trainer/admin class rosters | `GymClassController`, `RegistrationService` | Implemented; verify allowed roles and not-found behavior |
| Membership/payment creation and revenue reports | `AdminMembershipController`, `MembershipService`, `ReportController` | Implemented; add/run membership success, invalid-input, and forbidden-role cases |
| Consistent error responses | `GlobalExceptionHandler` | Implemented; add/run representative `400`, `401`, `403`, `404`, `409`, and generic `500` cases |
| Role-aware frontend and in-memory authentication | React pages, `AuthContext`, `Navbar`, `ProtectedRoute` | Implemented; browser verification should be recorded separately |
