# Hospital Appointment Management System

A Spring Boot and MySQL application for managing doctors, patients, specializations and appointments. It supports appointment booking, scheduling against a date and time slot, and appointment status tracking, with separate functionality for three roles: Admin, Doctor and Patient. It offers a REST API secured with JWT, interactive Swagger documentation, and a simple web interface built with Thymeleaf.

## Technologies

The application uses Java 17 or higher, Spring Boot, Spring Web, Spring Data JPA with Hibernate, MySQL 8, Spring Security (JWT for the REST API and session login for the web pages), Thymeleaf, Bean Validation, Lombok, Maven, and springdoc-openapi for Swagger documentation.

## Architecture

The code follows a layered structure. Controllers receive requests and return responses, services hold the business rules, and repositories are Spring Data JPA interfaces that talk to MySQL. DTO classes carry request and response data so entities are never exposed directly, and a global exception handler turns errors into clean JSON responses.

```
com.hospital.appointment
    controller    REST endpoints for each role
    web           Thymeleaf page controllers for each role
    service       business logic and ownership checks
    repository    Spring Data JPA interfaces
    entity        JPA entities and enums
    dto           request and response objects with validation rules
    exception     custom exceptions and the global handler
    security      JWT utility, authentication filter, user details service
    config        security configuration, OpenAPI configuration, admin seeding
```

## Database design

There are six tables. The users table stores the username, a BCrypt-hashed password and a role. Each doctor and each patient has a one-to-one link to a user account. A doctor belongs to one specialization, so one specialization has many doctors. An appointment links one patient and one doctor through many-to-one relationships and stores the date, time, reason and status. The status is one of PENDING, CONFIRMED, COMPLETED or CANCELLED. A sixth table, blacklisted_token, stores tokens that were logged out so they can no longer be used. Hibernate creates all tables automatically from the entity classes, so no SQL scripts are needed.

## Setup and running the project

### 1. Prerequisites

You need a JDK, version 17 or higher, which you can check with `java --version`. You need MySQL 8 installed and running, along with a way to run SQL such as MySQL Workbench or the `mysql` command line. You also need an IDE such as IntelliJ IDEA. A separate Maven installation is not required, because IntelliJ includes Maven and the project can also be run with the Maven wrapper. Postman is optional, since Swagger and the web pages can be used for testing.

### 2. Get the code

Download or clone the project and open the folder that contains `pom.xml` in IntelliJ, using File and then Open. Wait for the Maven import to finish and the dependencies to download, which can take a few minutes the first time. Under File, Project Structure, check that the Project SDK is set to your JDK 17 or higher.

### 3. Create the database

Open MySQL and run the following. Only the empty database is needed, because the application creates the tables itself on startup.

```sql
CREATE DATABASE hospital_db;
```

### 4. Configure the database connection

The connection settings are in `src/main/resources/application.properties`. The database username and password are read from the environment variables DB_USERNAME and DB_PASSWORD, and fall back to root and root when those are not set. If your MySQL password is different, either set DB_PASSWORD in the IntelliJ run configuration under Run, Edit Configurations, Environment variables, or edit the password directly in the properties file. The JDBC URL points to `localhost:3306/hospital_db`, so change it if your MySQL runs elsewhere. The application runs on port 8081, which can be changed with the `server.port` property if that port is already in use on your machine.

### 5. Run the application

In IntelliJ, open the main class `AppointmentSystemApplication` and press the green run button. Alternatively, run this from the project folder in a terminal:

```
mvn spring-boot:run
```

If Maven is not installed separately, use the wrapper instead: `./mvnw spring-boot:run` on Linux or macOS, and `mvnw.cmd spring-boot:run` on Windows. The start is successful when the console shows that Tomcat started on port 8081 and there are no red errors. On first start, Hibernate creates the tables and an admin account is created automatically.

### 6. Log in and try it

Open `http://localhost:8081` in a browser to reach the login page. The built-in admin account has the username `admin` and the password `admin123`. Doctors cannot register themselves, so log in as admin first, add a specialization, and then add a doctor. Patients can register from the link on the login page. Interactive API documentation is available at `http://localhost:8081/swagger-ui/index.html`, where you can log in through `/api/auth/login`, copy the token, and press the Authorize button to try the protected endpoints.

A good first run is to log in as admin and add a specialization and a doctor, register a patient in another browser window, book an appointment as that patient, log in as the doctor to confirm it, and then check the status in the patient's page.

### Troubleshooting

An error mentioning "Access denied for user" means the database username or password is wrong, so check DB_PASSWORD. An error mentioning "Communications link failure" means MySQL is not running, which can be checked in Windows Services or with the MySQL service manager on other systems. "Unknown database" means the `hospital_db` database was not created in step 3. "Port 8081 was already in use" means another program is using the port, so change `server.port` or stop that program. If dependencies are shown as missing in the IDE, reload the Maven project from the Maven tool window. For real use, change the default admin password in the `DataInitializer` class and replace the `jwt.secret` value in `application.properties` with a long random string.

## Web interface

The application includes a simple server-rendered interface built with Thymeleaf. Pages use a normal session login and are protected by their own security chain, while the REST API under `/api` continues to use JWT tokens.

| URL | Access | Purpose |
| --- | --- | --- |
| /login | Public | Log in |
| /register | Public | Patient registration |
| /patient/dashboard | Patient | Book appointments, view and cancel own appointments |
| /doctor/dashboard | Doctor | View own appointments, confirm, complete or cancel them |
| /admin/dashboard | Admin | Add specializations and doctors, view all appointments |

After login, each user is sent to the dashboard for their role. Forms are protected against cross-site request forgery with automatic tokens.

## Authentication for the REST API

Send a POST request to `/api/auth/login` with a username and password to receive a JWT. For every protected endpoint, send it in the header `Authorization: Bearer <token>`. Tokens expire after one hour. Calling `/api/auth/logout` with a token adds it to the blacklist, after which it is rejected. New patients can register themselves through `/api/auth/register`, while doctor accounts can only be created by an admin.

## Roles

An Admin manages specializations and doctors and can view every appointment. A Doctor can see only their own appointments and can confirm, complete or cancel them. A Patient can update their own profile, browse specializations and doctors, book appointments, view their own appointment history and cancel their own appointments. Access is enforced both in the security configuration by URL prefix and in the service layer through ownership checks, so a doctor or patient can never act on another person's appointment.

## REST endpoints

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
| GET | /api/admin/doctors | Admin | List doctors |
| GET | /api/admin/doctors/{id} | Admin | Get one doctor |
| PUT | /api/admin/doctors/{id} | Admin | Update a doctor |
| DELETE | /api/admin/doctors/{id} | Admin | Delete a doctor and their account |
| GET | /api/admin/appointments | Admin | List all appointments |
| GET | /api/doctor/appointments | Doctor | List the doctor's own appointments |
| PATCH | /api/doctor/appointments/{id}/status | Doctor | Confirm, complete or cancel an own appointment |
| GET | /api/patient/profile | Patient | View own profile |
| PUT | /api/patient/profile | Patient | Update own profile |
| GET | /api/patient/specializations | Patient | List specializations |
| GET | /api/patient/doctors | Patient | List doctors, optionally filtered by specializationId |
| POST | /api/patient/appointments | Patient | Book an appointment |
| GET | /api/patient/appointments | Patient | List own appointments |
| PATCH | /api/patient/appointments/{id}/cancel | Patient | Cancel own appointment |

## Business rules

A new appointment always starts as PENDING. A doctor cannot be booked twice at the same date and time unless the earlier appointment was cancelled. Appointment dates must be in the future. Status changes follow fixed rules: PENDING can become CONFIRMED or CANCELLED, CONFIRMED can become COMPLETED or CANCELLED, and COMPLETED and CANCELLED are final. A specialization that still has doctors cannot be deleted.

## Validation and error handling

Request bodies and form inputs are validated with Bean Validation, covering required fields, a minimum password length, a ten-digit phone number, valid age ranges and future appointment dates. In the REST API, errors are returned as JSON with a timestamp, status, error name and message. The main status codes are 400 for invalid input or an illegal status change, 401 for a missing or invalid token, 403 for insufficient permission, 404 for a missing resource, and 409 for a duplicate username, a duplicate specialization or an already booked slot. In the web pages, validation messages appear next to the fields and other errors appear at the top of the page.