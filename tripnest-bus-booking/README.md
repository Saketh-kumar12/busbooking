# TripNest Bus Booking System

TripNest is an enterprise-style Bus Booking and Bus Operator Management
System developed using Spring Boot, Thymeleaf and MySQL.

The application contains two independent portals:

1. Customer / User Portal
2. Admin / Operator Portal


## Technology Stack

- Java 21
- Spring Boot 3.5.x
- Spring MVC
- Spring Data JPA
- Hibernate
- Spring Security
- Thymeleaf
- MySQL 8+
- Maven
- HTML5
- CSS3
- Bootstrap 5
- JavaScript
- Fetch API / AJAX
- Jakarta Bean Validation
- BCrypt


## Architecture

The application follows a modular monolithic layered architecture.

Controller
    ↓
Service
    ↓
Repository
    ↓
Entity
    ↓
MySQL


## Main Features

### Customer Portal

- User registration
- User login
- Bus search
- Bus filtering
- Bus sorting
- Seat selection
- Passenger details
- Offers
- Mock payment
- Booking confirmation
- Ticket
- My bookings
- Booking cancellation
- User profile
- Saved passengers


### Admin Portal

- Dashboard
- Bus management
- City management
- Route management
- Schedule management
- Seat management
- Booking management
- Customer management
- Passenger management
- Payment management
- Offer management
- Revenue
- Reports
- System settings


## Security

The application will use:

- Spring Security
- HTTP Session authentication
- BCrypt password hashing
- ROLE_USER
- ROLE_ADMIN
- CSRF protection
- Session fixation protection
- Server-side authorization

JWT authentication is intentionally not used.


## Database

Database name:

tripnest_db


## Requirements

Install the following before running the application:

- JDK 21
- Maven 3.6.3+
- MySQL 8+
- IntelliJ IDEA / Eclipse / Spring Tool Suite / VS Code


## Database Setup

Start MySQL.

Run:

```sql
CREATE DATABASE tripnest_db;