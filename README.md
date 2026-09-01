# Resource Booking System

A RESTful Resource Booking System built using Spring Boot, Spring Security, JWT, Spring Data JPA, and MySQL.

The application allows authenticated users to create and manage reservations for resources, while administrators have additional privileges for managing and filtering reservations.

---

## Features

- User authentication using JWT
- Role-based authorization
- USER and ADMIN roles
- BCrypt password encryption
- Resource management
- Reservation creation
- Reservation retrieval
- Reservation update
- Reservation deletion
- Reservation status management
- Reservation ownership validation
- Filtering by status and price
- Pagination
- Sorting
- Global exception handling
- Swagger/OpenAPI documentation
- MySQL database persistence
- Unit testing with JUnit and Mockito

---

## Technologies Used

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- JWT
- MySQL
- Maven
- JUnit 5
- Mockito
- Swagger / OpenAPI

---

## How to Run

Make sure MySQL is running and the database configuration is available in:

`src/main/resources/application.properties`

Run the tests:

```powershell
.\mvnw.cmd clean test


## Assignment Submission

This project was developed as part of the Exelynt Backend Developer Assignment.