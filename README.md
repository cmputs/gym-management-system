# Gym Management System (Group 5)

Full-stack studio gym management web application built with **Spring Boot**, **MySQL**, and **React (Vite)**.

## Demo Video & Project Files
- Demo Video: [Watch Demo Video](https://youtu.be/9U-aAgJOD4I)
- All supporting artifacts (ERD, MySQL tables screenshot, Thunder Client API collection, and Permissions Table) are located in `media_and_thunder_client/`.

---

## How to Run Locally

### 1. Database Setup (MySQL)
1. Create a database named `gym_db` in MySQL Workbench:
   ```sql
   CREATE DATABASE gym_db;
   ```
2. Run the server using a MySQL account that has permission to access `gym_db`. From PowerShell, in `server\gym`, set your own credentials and start the app:
   ```powershell
   $env:DB_USERNAME = "your_mysql_username"
   $env:DB_PASSWORD = "your_mysql_password"
   .\mvnw.cmd spring-boot:run
   ```

   The database URL defaults to `jdbc:mysql://localhost:3306/gym_db`. If your MySQL server uses a different address, set `DB_URL` in the same PowerShell session before starting the app.

   These environment variables are local to your terminal session. Do not put database credentials in project files or share your MySQL password. Each person running the app should use their own MySQL account; your local MySQL account will not work on someone else's computer unless they have access to your MySQL server.