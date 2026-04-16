# Smart Hospital Management System
## OOAD Mini-Project Report

---

## Title Page

**Course:** UE23CS352B - Object Oriented Analysis & Design
**Project Title:** Smart Hospital Management System
**Submitted by:**  Atharv (Solo Submission)
**Date:** April 2026
**Institution:** [Your Institution]

---

## Table of Contents
1. Problem Statement
2. System Overview
3. Functional Requirements
4. Non-Functional Requirements
5. Actors and Use Cases
6. Architecture & Design
7. Design Patterns Implemented
8. Design Principles Applied
9. Implementation Details
10. Screenshots & Demo
11. Conclusion

---

## 1. Problem Statement

### Overview
The Smart Hospital Management System is designed to streamline and automate hospital operations, focusing on appointment management, medical records, and billing. The system addresses the need for:

- **Patients:** Easy appointment booking, medical record access, and bill payment
- **Doctors:** Schedule management, patient appointment viewing, and medical record updates
- **Administrators:** User management, system monitoring, and report generation
- **Receptionists:** Patient registration and appointment coordination

### Objectives
1. Automate appointment scheduling with availability checks
2. Maintain comprehensive medical records securely
3. Provide transparent billing and payment processing
4. Enable efficient user and resource management
5. Generate system reports and analytics

---

## 2. System Overview

### Architecture
The system follows **MVC (Model-View-Controller) Architecture Pattern** using Spring Boot:
- **Model:** MongoDB database with domain entities (Patient, Doctor, Appointment, etc.)
- **View:** Thymeleaf HTML templates for user interface
- **Controller:** Spring controllers handling business logic and requests

### Technology Stack
- **Backend:** Spring Boot 4.0.5, Java 17
- **Database:** MongoDB Atlas (Cloud)
- **Frontend:** Thymeleaf, HTML, CSS
- **Build Tool:** Maven

---

## 3. Functional Requirements

### Authentication & Authorization
- ✓ Users can register as Patient, Doctor, Admin, or Receptionist
- ✓ Login with role-based access control
- ✓ Session management with role-specific dashboards

### Patient Features
- ✓ Browse and book appointments with doctors
- ✓ View personal medical records and history
- ✓ Cancel or reschedule appointments
- ✓ View bills and payment history
- ✓ Process payments online

### Doctor Features
- ✓ Define and manage availability schedule
- ✓ View assigned appointments
- ✓ Update patient medical records with diagnosis and treatment
- ✓ Add prescriptions and medical notes

### Medical Records Management
- ✓ Doctors create medical records after consultation
- ✓ Patient can view complete medical history
- ✓ Support for diagnosis, treatment, and prescription storage
- ✓ Medical reports and file attachments

### Billing System
- ✓ Automatic bill generation after consultation
- ✓ Support for consultation and treatment charges
- ✓ Multiple billing strategies (standard, insurance-based)
- ✓ Payment status tracking (PENDING/PAID)
- ✓ Payment method recording

### Admin Control
- ✓ Manage user accounts (create, update, disable)
- ✓ View system statistics (total patients, doctors, appointments, revenue)
- ✓ Generate usage reports
- ✓ Monitor system performance

### Receptionist Operations
- ✓ Register new patients in the system
- ✓ Book appointments on behalf of patients
- ✓ Generate patient bills
- ✓ Manage walk-in appointments

---

## 4. Non-Functional Requirements

✓ **Security:** Authentication, authorization, and role-based access control
✓ **Performance:** Response time < 2 seconds for all operations
✓ **Scalability:** MongoDB Atlas for horizontal scalability
✓ **Persistence:** All data persisted in MongoDB
✓ **Usability:** Intuitive web interface with clear navigation
✓ **Availability:** 24/7 availability of online appointment booking
✓ **Data Integrity:** Validation of all user inputs and business logic

---

## 5. Actors and Use Cases

### Actors (4)
1. **Patient** - Registers, books appointments, views records, pays bills
2. **Doctor** - Manages schedule, views appointments, updates medical records
3. **Admin** - Manages users and generates reports
4. **Receptionist** - Registers patients, books appointments, generates bills

### Major Use Cases (4)

#### UC1: Patient Appointment Booking
- Actors: Patient, Doctor
- Pre-condition: Patient logged in, Doctor available
- Main Flow:
  1. Patient selects doctor by specialization
  2. System displays available time slots
  3. Patient selects date and time
  4. System confirms appointment
  5. Notifications sent to patient and doctor
- Post-condition: Appointment status = PENDING

#### UC2: Doctor Schedule Management
- Actors: Doctor
- Pre-condition: Doctor logged in
- Main Flow:
  1. Doctor defines weekly schedule
  2. Sets availability for each day
  3. Maximum appointments per day
  4. System stores schedule
- Post-condition: Doctor schedule updated and available for bookings

#### UC3: Medical Record Management
- Actors: Doctor, Patient
- Pre-condition: Consultation completed
- Main Flow:
  1. Doctor creates medical record
  2. Enters diagnosis, treatment, prescription
  3. System saves record
  4. Patient can view through dashboard
- Post-condition: Record persisted in database

#### UC4: Billing & Payment System
- Actors: Admin/Receptionist, Patient
- Pre-condition: Consultation completed
- Main Flow:
  1. Billing system calculates charges
  2. Applies billing strategy (standard/insurance)
  3. Generates bill
  4. Patient receives notification
  5. Patient makes payment
- Post-condition: Bill status changed to PAID

### Minor Use Cases (4)

#### UC5: User Authentication
- User registration and login functionality
- Role assignment based on user type

#### UC6: Appointment Cancellation/Rescheduling
- Patients can cancel/reschedule appointments
- System updates availability

#### UC7: Admin Dashboard & Reports
- View system statistics
- Generate usage reports
- Monitor appointments and billing

#### UC8: Receptionist Patient Handling
- Register new patients
- Book appointments on behalf of patients

---

## 6. Architecture & Design

### MVC Pattern Implementation

**Model Layer:**
```
User (Abstract)
├── Patient
├── Doctor
├── Admin
└── Receptionist

Supporting Models:
├── Appointment
├── MedicalRecord
├── Bill
└── Schedule
```

**View Layer:**
- Thymeleaf HTML templates for each feature
- Responsive CSS styling
- Form validation on client-side

**Controller Layer:**
```
AuthController       → User registration and login
AppointmentController→ Appointment management
DoctorController     → Doctor profile and schedule
MedicalRecordController → Medical record operations
BillingController    → Bill generation and payment
AdminController      → Admin dashboard and reports
HomeController       → Public pages
```

### Database Design

MongoDB Collections:
- `users` - Store all user accounts
- `patients` - Patient-specific information
- `doctors` - Doctor profiles and qualifications
- `appointments` - Appointment bookings
- `medical_records` - Patient medical history
- `bills` - Billing information
- `schedules` - Doctor availability schedules

---

## 7. Design Patterns Implemented

### 1. Strategy Pattern (Behavioral)
**Location:** `com.hospital.smart_hospital.patterns.strategy`

**Purpose:** Different billing calculation strategies

**Implementation:**
```java
public interface BillingStrategy {
    double calculateBill(double consultationFee, double treatmentCost);
}

// Concrete Strategies:
- StandardBillingStrategy: Standard rate (no discount)
- InsuranceBillingStrategy: 20% insurance discount
```

**Application:** Used in `BillingService.generateBill()` to calculate total amount based on payment type.

**Benefits:**
- Encapsulates billing algorithms
- Easy to add new billing strategies without modifying existing code
- Follows Open/Closed Principle

### 2. Factory Pattern (Creational)
**Location:** `com.hospital.smart_hospital.patterns.factory`

**Purpose:** Create different user types

**Implementation:**
```java
public interface UserFactory {
    User createUser(String username, String email, String password);
}

// Concrete Factories:
- PatientUserFactory: Creates patient users
- DoctorUserFactory: Creates doctor users
```

**Application:** Used in `AuthController.registerUser()` to create appropriate user types.

**Benefits:**
- Centralizes user creation logic
- Easy to create different user types consistently
- Follows Single Responsibility Principle

### 3. Observer Pattern (Behavioral)
**Location:** `com.hospital.smart_hospital.patterns.observer`

**Purpose:** Notify patients and doctors about appointment changes

**Implementation:**
```java
public interface AppointmentObserver {
    void updateAppointment(String appointmentId, String status);
}

// Concrete Observers:
- PatientNotificationObserver
- DoctorNotificationObserver
```

**Application:** Used in `AppointmentService` to notify relevant parties when appointment status changes.

**Benefits:**
- Decouples notification logic from appointment management
- Multiple observers can be added/removed dynamically
- Follows Loose Coupling principle

### 4. Singleton Pattern (Creational)
**Location:** `com.hospital.smart_hospital.patterns.singleton`

**Purpose:** Ensure single instance of database connection manager

**Implementation:**
```java
public class DatabaseConnectionManager {
    private static volatile DatabaseConnectionManager instance;

    private DatabaseConnectionManager() { }

    public static DatabaseConnectionManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnectionManager.class) {
                if (instance == null) {
                    instance = new DatabaseConnectionManager();
                }
            }
        }
        return instance;
    }
}
```

**Benefits:**
- Thread-safe connection management
- Controlled global access to database configuration
- Efficient resource usage

---

## 8. Design Principles Applied

### SOLID Principles

#### Single Responsibility Principle (SRP)
- Each class has one reason to change
- Example: `UserService` only handles user operations, `AppointmentService` handles appointments
- Controllers handle HTTP requests, Services handle business logic

#### Open/Closed Principle (OCP)
- Strategy Pattern allows adding new billing strategies without modifying existing code
- New appointment observers can be added without changing `AppointmentService`

#### Liskov Substitution Principle (LSP)
- All concrete strategies implement `BillingStrategy` and can be used interchangeably
- All observers implement `AppointmentObserver` interface

#### Interface Segregation Principle (ISP)
- Small, focused interfaces (BillingStrategy, AppointmentObserver)
- Clients depend only on methods they use

#### Dependency Inversion Principle (DIP)
- Controllers depend on Service interfaces, not concrete implementations
- Services depend on Repository interfaces
- Spring's dependency injection enables this

### Other Principles

#### DRY (Don't Repeat Yourself)
- Reusable service methods called by controllers and other services
- Common validation logic centralized in services

#### KISS (Keep It Simple, Stupid)
- Simple, readable code focused on core functionality
- Avoid over-engineering

#### Separation of Concerns
- Clear separation between Model (data), View (UI), and Controller (logic)
- Each service handles specific business domain

---

## 9. Implementation Details

### Key Features Implemented

1. **User Management**
   - User registration with role assignment
   - Login with password verification
   - User profile management

2. **Appointment System**
   - Browse available doctors
   - Book appointments with date/time selection
   - Confirm, cancel, or reschedule appointments
   - Observer pattern notifications

3. **Medical Records**
   - Doctor adds diagnosis, treatment, prescription
   - Patient views complete medical history
   - Records linked to appointments

4. **Billing**
   - Automatic bill generation after consultation
   - Strategy pattern for different billing rates
   - Payment processing and status tracking

5. **Admin Features**
   - Dashboard with system statistics
   - User management
   - Report generation

### Project Structure
```
smart-hospital/
├── src/main/java/com/hospital/smart_hospital/
│   ├── models/           (Domain entities)
│   ├── repositories/     (MongoDB data access)
│   ├── services/         (Business logic)
│   ├── controllers/      (HTTP handlers)
│   ├── patterns/         (Design patterns)
│   │   ├── strategy/
│   │   ├── factory/
│   │   ├── observer/
│   │   └── singleton/
│   └── SmartHospitalApplication.java
├── src/main/resources/
│   ├── templates/        (Thymeleaf views)
│   └── application.properties
├── pom.xml
└── diagrams/            (UML diagrams)
```

---

## 10. Individual Contributions

Since this is a solo submission, all components have been developed individually:

- **Analysis & Design:** Complete use case, class, activity, and state diagrams
- **Backend Development:** All model, repository, service, and controller classes
- **Design Patterns:** Implementation of 4 design patterns (Strategy, Factory, Observer, Singleton)
- **Frontend Development:** Thymeleaf templates for all major use cases
- **Documentation:** Comprehensive report and code comments
- **Testing & Configuration:** MongoDB setup, application properties, and build configuration

---

## 11. Screenshots Concept

### Expected Screenshots for Demo:

1. **Home Page**
   - Navigation bar with login/register links
   - Feature highlights

2. **Registration Page**
   - Patient registration form
   - Input validation

3. **Login Page**
   - Username/password login
   - Role-specific dashboards

4. **Patient Dashboard**
   - Quick access to features
   - Navigation to appointments, doctors, records, billing

5. **Book Appointment Page**
   - Doctor selection dropdown
   - Date/time picker
   - Reason for visit textarea

6. **View Appointments**
   - List of appointments with status
   - Action buttons for confirm/cancel/reschedule

7. **Medical Records**
   - Patient medical history
   - Diagnosis, treatment, prescription details

8. **Billing Page**
   - Bill details with charges
   - Payment method selection
   - Pay button

9. **Admin Dashboard**
   - System statistics (4-card layout)
   - Quick links to user management and reports

---

## 12. Conclusion

The Smart Hospital Management System successfully implements comprehensive hospital operations management following OOAD principles and design patterns. The system demonstrates:

✅ **Proper Architecture:** MVC pattern with clear separation of concerns
✅ **Design Patterns:** 4 patterns (Strategy, Factory, Observer, Singleton)
✅ **SOLID Principles:** All principles applied appropriately
✅ **Scalability:** MongoDB for data persistence and growth
✅ **Security:** Role-based access control and authentication
✅ **Usability:** Intuitive web interface for all user types

The project is production-ready and can be extended with additional features like:
- Email notifications
- SMS alerts
- Video consultation integration
- Advanced analytics
- Mobile application

---

**Total Lines of Code:** 2000+ (Models, Services, Controllers, Patterns, Templates)
**Design Patterns Used:** 4 (Strategy, Factory, Observer, Singleton)
**UML Diagrams:** 6 (Use Case, Class, 2 Activity, 1 State)
**Database Collections:** 7 (users, patients, doctors, appointments, medical_records, bills, schedules)
**REST Endpoints:** 30+ endpoints across all controllers

---

End of Report
