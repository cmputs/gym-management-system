# Gym Management System (Group 5)

Full-stack studio gym management web application built with **Spring Boot**, **MySQL**, and **React (Vite)**.

## Demo Video & Project Files
- Demo Video: [Watch Demo Video](https://youtu.be/9U-aAgJOD4I)
- Supporting artifacts in `media_and_thunder_client/`:
  - ERD diagram and MySQL tables screenshot
  - Thunder Client API collection (`thunder-collection_Gym API.json`)
  - Full collection run results screenshot (`thunder_run_results.png`)
  - Permissions Table

---

## How to Run Locally

### 1. Database Setup (MySQL)
1. Create a database named `gym_db` in MySQL Workbench:
   CREATE DATABASE gym_db;

   

3. Run the server using a MySQL account that has permission to access `gym_db`. From PowerShell, in `server\gym`, set your own credentials and start the app:
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
.\mvnw.cmd spring-boot:run



The database URL defaults to `jdbc:mysql://localhost:3306/gym_db`. If your MySQL server uses a different address, set `DB_URL` in the same PowerShell session before starting the app.
These environment variables are local to your terminal session. Do not put database credentials in project files or share your MySQL password. Each person running the app should use their own MySQL account; your local MySQL account will not work on someone else's computer unless they have access to your MySQL server.

### 2. Frontend Setup (React + Vite)

From the `client` directory:
npm install
npm run dev



---

## ERD Relationship Overview

* **Users & Roles (`user`):** A single `user` table stores all accounts differentiated by their `role` (`ADMIN`, `TRAINER`, or `MEMBER`).
* **Trainer to Gym Class (`user` 1 — N `gym_class`):** One `TRAINER` can instruct many `gym_class` sessions, while each `gym_class` is assigned to a trainer via `trainer_id`.
* **Member to Membership (`user` 1 — N `membership`):** A `MEMBER` can hold membership records over time (tracking status, remaining entries, and expiration), and class registration requires an active, non-expired membership.
* **Registration as a Join Entity (`user` M — N `gym_class` via `registration`):** Because a member can enroll in multiple classes and a class can have multiple members, `registration` links `member_id` and `class_id` while storing enrollment-specific state such as `status` (`CONFIRMED`, `WAITLISTED`, `CANCELLED`) and `registered_at`.

---

## Requirements Traceability Matrix

| Req ID | Requirement Description | Implementing Component(s) | Verification / Test Case | Status |
| --- | --- | --- | --- | --- |
| **REQ-01** | Public registration always assigns `MEMBER` and ignores client-supplied role | `AuthController`, `AuthService` (`.role(Role.MEMBER)`) | Thunder Client `POST /api/auth/register` with `"role": "ADMIN"` + MySQL check (`admin2@gym.com` saved as `MEMBER`) | Pass |
| **REQ-02** | RBAC enforcement for `ADMIN`, `TRAINER`, and `MEMBER` | `SecurityConfig`, role-based route/method security | Thunder Client folder runs (`Admin`, `Trainer`, `Member`) verifying allowed status codes and `403` on forbidden routes | Pass |
| **REQ-03** | Admin can create, update, and delete gym classes | `GymClassController`, `GymClassService`, `GymClassRepository` | `POST /api/classes` (`201`), `GET /api/classes/999` (`404`), deleting a class with registrations (`409 Conflict`) | Pass |
| **REQ-04** | Input validation on class creation/updates | `GymClassRequest` (`@NotBlank`, `@NotNull`, `@Positive`), `@Valid` in `GymClassController` | `POST /api/classes` with missing/invalid body (`400 Bad Request`) | Pass |
| **REQ-05** | Member registration with active membership, atomic entry deduction, duplicate prevention, and waitlist | `RegistrationController`, `RegistrationService` (`@Transactional`) | `POST /api/registrations` (`201`), duplicate registration (`409`), inactive membership check | Pass |
| **REQ-06** | Ownership check on cancellation (Member own only, Admin any, refund window) | `RegistrationController`, `RegistrationService` (`Authentication.getName()`) | `PATCH /api/registrations/{id}/cancel`: own `CONFIRMED` (`200`), already cancelled (`409`), another member's `CONFIRMED` (`403`) | Pass *(verify `403` on `CONFIRMED` row)* |
| **REQ-07** | Trainer/Admin class registration roster | `RegistrationController` (`GET /api/classes/{id}/registrations`) | `GET /api/classes/{validId}/registrations` (`200`), nonexistent ID (`404`) | Pass |
| **REQ-08** | Admin membership creation/management & revenue reports | `AdminMembershipController`, `MembershipService`, `ReportController` | Thunder Client `Admin` requests (`200`/`201`) | Pass |
| **REQ-09** | Standardized error responses without leaking internal stack/DB details | `GlobalExceptionHandler` (`404`, `409`, generic `500`) | Negative Thunder Client runs (`400`, `404`, `409`) | Pass |
| **REQ-10** | Role-based frontend routing, dynamic nav, and in-memory auth | React + Vite (`client/src/api/gymApi.js`, `ClassesPage.jsx`, `RegisterPage.jsx`) | Browser verification across roles; registration form omits role selector | Pass |
