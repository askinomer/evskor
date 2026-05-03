# EvSkor — House and Landlord Review System

A Spring Boot final-term project. Users can browse, search, and review houses/landlords with photo uploads stored as MySQL `LONGBLOB`.

## Stack
- Spring Boot 3.2 (Web, Data JPA, Validation, Thymeleaf)
- MySQL 8 + Hibernate
- Session-based login via `HandlerInterceptor`
- Bootstrap 5 UI

## Layered architecture
```
com.evskor
├── entity      User, Review
├── repository  Spring Data JPA repos
├── service     business logic + ownership checks
├── controller  AuthController, ReviewController
└── config      LoginInterceptor, WebConfig, SessionUtils
```

## Features
- Login / Register / Logout (HttpSession)
- Add review (only when logged in) — address, description, rating, photo
- Photo stored as `LONGBLOB` in MySQL, streamed back via `/reviews/{id}/image`
- Dynamic search by address (e.g. `Kadikoy`)
- Full CRUD with owner-only edit/delete

## Run
1. Create the database:
   ```sql
   CREATE DATABASE evskor_db CHARACTER SET utf8mb4;
   ```
2. Update `src/main/resources/application.properties` with your MySQL credentials.
3. Start the app:
   ```bash
   mvn spring-boot:run
   ```
4. Open http://localhost:8080
