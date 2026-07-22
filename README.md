# Task Management REST API

A robust, production-ready RESTful API built with Spring Boot and PostgreSQL. This project serves as a comprehensive backend system for managing tasks, featuring secure JWT-based authentication, database migrations via Flyway, and containerized infrastructure using Docker.

## 🚀 Features

* **Secure Authentication:** User registration and login utilizing JSON Web Tokens (JWT) and Spring Security.
* **Task Management (CRUD):** Create, read, update, and delete tasks.
* **Data Validation:** Strict input validation and custom exception handling for robust API responses.
* **Priority Tracking:** Tasks include a mapped `priority` Enum (LOW, MEDIUM, HIGH).
* **Database Version Control:** Schema changes and initial seed data managed deterministically via Flyway migrations.
* **Containerized Infrastructure:** Local database and API environments managed seamlessly via Docker Compose.

## 🛠️ Tech Stack

* **Language:** Java 21
* **Framework:** Spring Boot 3.x, Spring Security, Spring Data JPA
* **Database:** PostgreSQL 15
* **Migrations:** Flyway
* **Build Tool:** Maven
* **Infrastructure:** Docker & Docker Compose
* **Documentation:** OpenAPI / Swagger UI

## 🏗️ Architecture & Database

The application completely decouples the database schema lifecycle from Hibernate's automatic generation (`ddl-auto=validate`). Instead, Flyway handles all table creation and updates, ensuring a reliable, production-mimicking environment.

**Core Entities:**
* `User`: Manages authentication credentials and maps One-to-Many with Tasks.
* `Task`: Tracks task details, completion status, and priority levels.

## ⚙️ Local Setup & Installation

### Prerequisites
* Java 21 installed
* Docker & Docker Desktop running
* Maven installed

### 1. Clone and Configure
Clone the repository to your local machine. The application relies on environment variables for security. You will need to provide the following variables in your IDE run configuration or export them to your terminal:
```env
DB_URL=jdbc:postgresql://localhost:5232/task_db
DB_USERNAME=amigoscode
DB_PASSWORD=password