# Hospital Appointment Management System

A RESTful backend application developed using **Spring Boot** to manage hospital appointments, doctors, patients, and medical specializations. The system provides appointment booking, scheduling, status tracking, and secure access based on user roles.

## Overview

The Hospital Appointment Management System simplifies the management of hospital appointments through a role-based application.

It supports three types of users:

- **Admin:** Manages doctors and specializations and has access to all appointments.
- **Doctor:** Views assigned appointments and updates their appointment status.
- **Patient:** Registers, views doctors, books appointments, manages their profile, and tracks appointment history.

The application follows a layered architecture and uses MySQL for persistent data storage.

## Features

### 1. User Authentication and Authorization
- User registration and login.
- JWT-based authentication.
- Secure password storage using BCrypt.
- Logout functionality using JWT token blacklisting.
- Role-based access control for Admin, Doctor, and Patient.

### 2. Doctor Management
- Create, retrieve, update, and delete doctor records.
- Associate doctors with medical specializations.
- View doctors based on specialization.

### 3. Patient Management
- Patient registration.
- View and update patient profile.
- Secure access to individual patient information.

### 4. Appointment Management
- Book appointments with available doctors.
- Schedule appointments using date and time slots.
- Prevent duplicate bookings for the same doctor and time slot.
- View appointment history.
- Track appointment status:
  - PENDING
  - CONFIRMED
  - COMPLETED
  - CANCELLED
- Validate appointment status transitions.
- Allow patients to cancel their own appointments.

### 5. Specialization Management
- Create, retrieve, update, and delete medical specializations.
- Associate multiple doctors with a specialization.

### 6. Validation and Exception Handling
- Request validation using Jakarta Bean Validation.
- Custom exception handling.
- Appropriate HTTP response codes and error messages.
- Validation of appointment dates and phone numbers.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot | Backend application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Relational database |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| BCrypt | Password hashing |
| Maven | Dependency management |
| Lombok | Reducing boilerplate code |
| Postman | API testing |
| IntelliJ IDEA | Development environment |

## Project Architecture

The application follows a layered architecture to maintain separation of concerns.

```text
src/main/java/com/hospital/appointment/
│
├── config/
│   ├── SecurityConfig
│   └── DataInitializer
│
├── controller/
│   ├── AuthController
│   ├── DoctorController
│   ├── PatientController
│   ├── SpecializationController
│   ├── DoctorPortalController
│   └── AdminAppointmentController
│
├── service/
│   ├── AuthService
│   ├── DoctorService
│   ├── PatientService
│   ├── SpecializationService
│   └── AppointmentService
│
├── repository/
│
├── entity/
│
├── dto/
│
├── exception/
│
└── security/
    ├── JwtUtil
    ├── JwtAuthFilter
    └── CustomUserDetailsService
```

*Note: This represents the logical package structure. Individual class names should be checked against the actual project.*

## Database Design

The application uses MySQL with JPA entity relationships.

| Entity | Description |
|---|---|
| User | Stores login credentials and user roles |
| Doctor | Stores doctor information |
| Patient | Stores patient information |
| Specialization | Stores medical specializations |
| Appointment | Stores appointment details and status |
| BlacklistedToken | Stores invalidated JWT tokens for logout |

### Entity Relationships

- User – Doctor: One-to-One
- User – Patient: One-to-One
- Specialization – Doctor: One-to-Many
- Patient – Appointment: One-to-Many
- Doctor – Appointment: One-to-Many

## REST API Endpoints

Base URL: `http://localhost:8081`

### Authentication

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/api/auth/register` | Register a patient | Public |
| POST | `/api/auth/login` | Authenticate a user | Public |
| POST | `/api/auth/logout` | Logout and invalidate token | Authenticated |

### Admin APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/admin/specializations` | Create specialization |
| GET | `/api/admin/specializations` | View all specializations |
| GET | `/api/admin/specializations/{id}` | View specialization |
| PUT | `/api/admin/specializations/{id}` | Update specialization |
| DELETE | `/api/admin/specializations/{id}` | Delete specialization |
| POST | `/api/admin/doctors` | Add doctor |
| GET | `/api/admin/doctors` | View all doctors |
| GET | `/api/admin/doctors/{id}` | View doctor |
| PUT | `/api/admin/doctors/{id}` | Update doctor |
| DELETE | `/api/admin/doctors/{id}` | Delete doctor |
| GET | `/api/admin/appointments` | View all appointments |

### Patient APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/patient/profile` | View profile |
| PUT | `/api/patient/profile` | Update profile |
| GET | `/api/patient/specializations` | Browse specializations |
| GET | `/api/patient/doctors` | Browse doctors |
| POST | `/api/patient/appointments` | Book appointment |
| GET | `/api/patient/appointments` | View own appointments |
| PATCH | `/api/patient/appointments/{id}/cancel` | Cancel own appointment |

### Doctor APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/doctor/appointments` | View assigned appointments |
| PATCH | `/api/doctor/appointments/{id}/status` | Update appointment status |

Protected endpoints require a valid JWT access token in the Authorization header:

```http
Authorization: Bearer <your-token>
```

## Getting Started

### Prerequisites

Install the following:

- JDK 17 or later
- MySQL Server
- IntelliJ IDEA
- Maven (or use the included Maven Wrapper)

### 1. Clone the Repository

```bash
git clone <your-repository-url>
cd <your-project-folder>
```

### 2. Create the MySQL Database

Open MySQL Workbench or MySQL command line and execute:

```sql
CREATE DATABASE hospital_db;
```

### 3. Configure Database Credentials

Open:

`src/main/resources/application.properties`

Configure the following properties:

```properties
spring.application.name=appointment-system
server.port=8081

spring.datasource.url=jdbc:mysql://localhost:3306/hospital_db
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Set `DB_USERNAME` and `DB_PASSWORD` as environment variables in IntelliJ IDEA under:

**Run → Edit Configurations → Environment Variables**

### 4. Run the Application

Using IntelliJ IDEA, open the main Spring Boot application class and click Run.

Alternatively, use the Maven Wrapper:

Windows:

```bash
mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

The application will start at:

`http://localhost:8081`

### 5. Test the APIs

Use Postman to test the REST endpoints.

For protected endpoints:

1. Log in using the appropriate credentials.
2. Copy the JWT token from the login response.
3. Select the Authorization tab in Postman.
4. Choose Bearer Token.
5. Paste the token and send the request.

## Security

The application implements:

- BCrypt password hashing.
- JWT-based stateless authentication.
- Role-based endpoint authorization.
- Ownership checks for patient and doctor appointments.
- Token blacklisting during logout.
- Unauthorized access handling (HTTP 401).
- Forbidden access handling (HTTP 403).

## Future Enhancements

- Swagger/OpenAPI API documentation.
- Pagination and sorting for listing endpoints.
- Automated cleanup of expired blacklisted tokens.
- Doctor availability and working-hour management.
- Appointment reminders and notifications.

## Author

Developed as an academic project using Java, Spring Boot, and MySQL.
