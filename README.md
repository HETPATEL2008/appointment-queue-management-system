# Clinic Appointment Scheduling and Queue Management System

## About the Project

The **Clinic Appointment Scheduling and Queue Management System** is a full-stack web application designed to simplify appointment booking and patient queue management for a small private clinic.

The system provides a centralized platform where patients can book appointments with doctors, receptionists can manage appointments and walk-in registrations, and doctors can view their schedules and manage patient queues.

The main goal is to reduce manual administrative work, improve appointment organization, and provide patients with better visibility into their appointment and queue status.

This project is developed as an academic Software Group Project using a hypothetical small private clinic as its pilot environment. All demonstration data will be synthetic.

## Objectives

- Provide an online platform for patient registration and authentication.
- Allow patients to view available doctors, services, and appointment slots.
- Enable patients to book, view, and manage appointments.
- Allow receptionists to manage appointments and register walk-in patients.
- Provide doctors with access to their schedules and queue information.
- Maintain an organized queue with status tracking.
- Provide role-based access to different system functionalities.

## Technology Stack

### Backend
- Java 21+
- Spring Boot 4.x
- Spring Security
- JWT Authentication
- Spring Data JPA / Hibernate
- MySQL
- Flyway Database Migration
- Maven
- MapStruct

### Frontend
- HTML5
- CSS3
- JavaScript
- Bootstrap

### Development and Testing Tools
- IntelliJ IDEA
- Visual Studio Code
- Git and GitHub
- Postman
- JUnit 5
- Mockito
- Swagger / OpenAPI

## User Roles

The system is designed around four primary roles:

1. **Patient:** Registers, views available doctors and services, books appointments, and tracks appointment and queue status.
2. **Doctor:** Views assigned appointments, manages appointment-related status, and monitors the patient queue.
3. **Receptionist:** Manages patient appointments, registers walk-in patients, and handles daily queue operations.
4. **Administrator:** Manages users and oversees the clinic's system operations.

## Main Functional Modules

- User Registration and Authentication
- Role-Based Access Control
- Patient Profile Management
- Doctor and Clinic Service Management
- Doctor Availability Management
- Appointment Scheduling and Management
- Walk-in Patient Registration
- Queue Management and Status Tracking
- Patient Queue Tracking
- Doctor and Receptionist Dashboards
- Administrative Dashboard and Reports

## System Architecture

The application follows a **modular monolithic architecture** with a feature-oriented package structure and layered backend design.

The frontend communicates with the Spring Boot backend through REST APIs. The backend handles business logic, authentication, authorization, and database operations.

MySQL is used for persistent data storage.

## Project Scope

The initial implementation focuses on the core appointment and queue operations of a single small private clinic.

### Included
- Patient and staff account management.
- Doctor and service management.
- Appointment booking and cancellation.
- Doctor availability management.
- Walk-in registration.
- Queue generation and tracking.
- Role-based dashboards.

### Not Included
- Electronic medical records and diagnosis.
- Prescription and pharmacy management.
- Laboratory management.
- Billing and insurance processing.
- Medical triage and emergency prioritization.
- Hospital admission and bed management.
- Video consultations.
- AI-based medical advice.
- Multi-branch clinic management.

## Repository Structure

```text
appointment-queue-management-system/
├── backend/
├── frontend/
├── docs/
├── README.md
└── .gitignore
```
