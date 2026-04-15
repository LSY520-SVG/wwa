# Catering Management System (Spring Boot + Vue)

This project is a fresh implementation for a catering management system built with a Spring Boot backend and a Vue 3 + Vite frontend. It supports customer and admin roles with JWT authentication.

## Structure

- backend/  Spring Boot API (MyBatis Plus, JWT, MySQL)
- frontend/ Vue 3 client (customer + admin pages)
- docs/     API notes

## Backend setup

1. Create database and tables

   - Use `backend/src/main/resources/db/schema.sql`

2. Update database credentials

   - `backend/src/main/resources/application.yml`

3. Run the API

   - `mvn -f backend/pom.xml spring-boot:run`

Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

## Frontend setup

1. Install dependencies

   - `npm install`

2. Start dev server

   - `npm run dev`

Set API base URL with `VITE_API_BASE` if needed.
