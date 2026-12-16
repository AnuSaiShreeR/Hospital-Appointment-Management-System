# Hospital Appointment Management System

A REST API built with Spring Boot and MySQL for managing doctors, patients, specializations and appointments. It supports appointment booking, scheduling against a date and time slot, and appointment status tracking, with separate functionality for three roles: Admin, Doctor and Patient.

## Technologies

The application uses Java 17 or higher, Spring Boot, Spring Web, Spring Data JPA with Hibernate, MySQL 8, Spring Security with JWT (jjwt), Bean Validation, Lombok, Maven, and springdoc-openapi for Swagger documentation.

## Architecture

The code follows a layered structure. Controllers receive requests and return responses, services hold the business rules, and repositories are Spring Data JPA interfaces that talk to MySQL. DTO classes carry request and response data so entities are never exposed directly, and a global exception handler turns errors into clean JSON responses.

```
com.hospital.appointment
    controller    REST endpoints for each role
    service       business logic and ownership checks
    repository    Spring Data JPA interfaces
    entity        JPA entities and enums
    dto           request and response objects with validation rules
    exception     custom exceptions and the global handler
    security      JWT utility, authentication filter, user details service
    config        security configuration, OpenAPI configuration, admin seeding
```

## Database design

There are six tables. The users table stores the username, a BCrypt-hashed password and a role. Each doctor and each patient has a one-to-one link to a user account. A doctor belongs to one specialization, so one specialization has many doctors. An appointment links one patient and one doctor through many-to-one relationships and stores the date, time, reason and status. The status is one of PENDING, CONFIRMED, COMPLETED or CANCELLED. A sixth table, blacklisted_token, stores tokens that were logged out so they can no longer be used. Hibernate creates all tables automatically from the entity classes.

## Setup

Install Java 17 or higher and MySQL 8, then create an empty database:

```sql
CREATE DATABASE hospital_db;
```

Database credentials are read from the environment variables DB_USERNAME and DB_PASSWORD, which default to root and root. Set them in your run configuration if your MySQL credentials are different, or edit `src/main/resources/application.properties` directly. The server runs on port 8081.

Start the application from the IDE by running the main class, or from the command line:

```
mvn spring-boot:run
```

On first startup an admin account is created automatically with the username `admin` and the password `admin123`. Change this password in `DataInitializer` before any real use.

Interactive API documentation is available at `http://localhost:8081/swagger-ui/index.html`.

## Authentication

Send a POST request to `/api/auth/login` with a username and password to receive a JWT. For every protected endpoint, send it in the header `Authorization: Bearer <token>`. Tokens expire after one hour. Calling `/api/auth/logout` with a token adds it to the blacklist, after which it is rejected. New patients can register themselves through `/api/auth/register`, while doctor accounts can only be created by an admin.

## Roles

An Admin manages specializations and doctors and can view every appointment. A Doctor can see only their own appointments and can confirm, complete or cancel them. A Patient can update their own profile, browse specializations and doctors, book appointments, view their own appointment history and cancel their own appointments. Access is enforced both in the security configuration by URL prefix and in the service layer through ownership checks, so a doctor or patient can never act on another person's appointment.

## Endpoints

| Method | URL | Access | Purpose |
| --- | --- | --- | --- |
| POST | /api/auth/register | Public | Register a new patient |
| POST | /api/auth/login | Public | Log in and receive a JWT |
| POST | /api/auth/logout | Logged in | Invalidate the current token |
| POST | /api/admin/specializations | Admin | Create a specialization |
| GET | /api/admin/specializations | Admin | List specializations |
| GET | /api/admin/specializations/{id} | Admin | Get one specialization |
| PUT | /api/admin/specializations/{id} | Admin | Update a specialization |
| DELETE | /api/admin/specializations/{id} | Admin | Delete a specialization with no doctors |
| POST | /api/admin/doctors | Admin | Create a doctor and their login account |
| GET | /api/admin/doctors | Admin | List doctors (paginated) |
| GET | /api/admin/doctors/{id} | Admin | Get one doctor |
| PUT | /api/admin/doctors/{id} | Admin | Update a doctor |
| DELETE | /api/admin/doctors/{id} | Admin | Delete a doctor and their account |
| GET | /api/admin/appointments | Admin | List all appointments (paginated) |
| GET | /api/doctor/appointments | Doctor | List the doctor's own appointments (paginated) |
| PATCH | /api/doctor/appointments/{id}/status | Doctor | Confirm, complete or cancel an own appointment |
| GET | /api/patient/profile | Patient | View own profile |
| PUT | /api/patient/profile | Patient | Update own profile |
| GET | /api/patient/specializations | Patient | List specializations |
| GET | /api/patient/doctors | Patient | List doctors, optionally filtered by specializationId (paginated) |
| POST | /api/patient/appointments | Patient | Book an appointment |
| GET | /api/patient/appointments | Patient | List own appointments (paginated) |
| PATCH | /api/patient/appointments/{id}/cancel | Patient | Cancel own appointment |

## Business rules

A new appointment always starts as PENDING. A doctor cannot be booked twice at the same date and time unless the earlier appointment was cancelled. Appointment dates must be in the future. Status changes follow fixed rules: PENDING can become CONFIRMED or CANCELLED, CONFIRMED can become COMPLETED or CANCELLED, and COMPLETED and CANCELLED are final. A specialization that still has doctors cannot be deleted.

## Validation and error handling

Request bodies are validated with Bean Validation, covering required fields, a minimum password length, a ten-digit phone number, valid age ranges and future appointment dates. Errors are returned as JSON with a timestamp, status, error name and message. The main status codes are 400 for invalid input or an illegal status change, 401 for a missing or invalid token, 403 for insufficient permission, 404 for a missing resource, and 409 for a duplicate username, a duplicate specialization or an already booked slot.