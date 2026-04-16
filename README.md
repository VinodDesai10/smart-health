# Smart Hospital Management System

A comprehensive OOAD Java project implementing a hospital management system using Spring Boot, MongoDB, and Thymeleaf.

## Overview

The Smart Hospital Management System streamlines healthcare operations including:
- 📅 **Appointment Management** - Book, reschedule, and cancel appointments
- 👨‍⚕️ **Doctor Management** - View doctors, specializations, and schedules
- 📋 **Medical Records** - Maintain and access patient medical history
- 💰 **Billing System** - Generate bills and process payments with multiple strategies
- 🔐 **User Management** - Role-based access control for Patients, Doctors, Admins, Receptionists

## Architecture

### MVC Pattern
- **Model:** MongoDB collections for persistent data
- **View:** Thymeleaf HTML templates
- **Controller:** Spring controllers handling business logic

### Design Patterns
1. **Strategy Pattern** - Multiple billing calculation strategies
2. **Factory Pattern** - User creation for different roles
3. **Observer Pattern** - Appointment notifications
4. **Singleton Pattern** - Database connection management

## Features

### Patient
- Register and login
- Book appointments with doctors
- View medical records and prescription history
- Cancel/reschedule appointments
- View bills and pay online

### Doctor
- Register and manage availability schedule
- View assigned appointments
- Add medical records and prescriptions
- Update patient diagnosis and treatment

### Admin
- Manage user accounts
- View system statistics
- Generate reports
- Monitor appointments and revenue

### Receptionist
- Register new patients
- Book appointments on behalf of patients
- Generate bills
- Manage patient information

## Tech Stack

- **Backend:** Spring Boot 4.0.5
- **Language:** Java 17
- **Database:** MongoDB Atlas
- **Frontend:** Thymeleaf, HTML, CSS
- **Build:** Maven

## Project Structure

```
smart-hospital/
├── src/main/java/com/hospital/smart_hospital/
│   ├── models/              # Domain entities
│   ├── repositories/        # MongoDB access layer
│   ├── services/            # Business logic
│   ├── controllers/         # HTTP request handlers
│   ├── patterns/            # Design pattern implementations
│   │   ├── strategy/        # Billing strategies
│   │   ├── factory/         # User creation
│   │   ├── observer/        # Notifications
│   │   └── singleton/       # Database manager
│   └── SmartHospitalApplication.java
├── src/main/resources/
│   ├── templates/           # Thymeleaf HTML views
│   │   ├── auth/
│   │   ├── appointments/
│   │   ├── doctors/
│   │   ├── medical-records/
│   │   ├── billing/
│   │   └── admin/
│   └── application.properties
├── diagrams/                # UML diagrams (PlantUML)
│   ├── UseCase.puml
│   ├── ClassDiagram.puml
│   ├── ActivityDiagram_*.puml
│   └── StateDiagram_*.puml
└── pom.xml
```

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- MongoDB Atlas account

### Installation

1. **Clone the repository:**
   ```bash
   git clone <repository-url>
   cd smart-hospital
   ```

2. **Configure MongoDB:**
   - Edit `src/main/resources/application.properties`
   - Replace `mongodb+srv://username:password@cluster.mongodb.net` with your MongoDB Atlas URI

3. **Build the project:**
   ```bash
   mvn clean install
   ```

4. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

5. **Access the application:**
   - Home: `http://localhost:8080/`
   - Login: `http://localhost:8080/auth/login`
   - Register: `http://localhost:8080/auth/register`

## Key Use Cases

### UC1: Patient Appointment Booking
1. Patient logs in
2. Searches for doctors by specialization
3. Selects available time slot
4. Confirms appointment
5. System sends notifications to patient and doctor

### UC2: Doctor Schedule Management
1. Doctor logs in
2. Sets weekly availability
3. Defines working hours and max appointments/day
4. System makes availability queryable for booking

### UC3: Medical Record Management
1. After consultation, doctor adds diagnosis and treatment
2. Doctor uploads prescription and reports
3. System stores record linked to appointment
4. Patient can view complete medical history

### UC4: Billing & Payment
1. After consultation, system generates bill
2. Applies selected billing strategy (standard/insurance)
3. Patient receives bill notification
4. Patient pays online
5. System updates bill status to PAID

## Design Principles Applied

- **SOLID Principles:** Single Responsibility, Open/Closed, Liskov Substitution, Interface Segregation, Dependency Inversion
- **DRY:** Don't Repeat Yourself - Reusable service methods
- **KISS:** Keep It Simple, Stupid - Focused functionality
- **Separation of Concerns:** Clear Model-View-Controller separation

## API Endpoints

### Authentication
- `GET /auth/register` - Show registration form
- `POST /auth/register` - Register new user
- `GET /auth/login` - Show login form
- `POST /auth/login` - Authenticate user
- `GET /auth/logout` - Logout user

### Appointments
- `GET /appointments/book` - Show booking form
- `POST /appointments/book` - Book appointment
- `GET /appointments/list` - List user appointments
- `GET /appointments/confirm/{id}` - Confirm appointment
- `GET /appointments/cancel/{id}` - Cancel appointment
- `GET /appointments/reschedule/{id}` - Reschedule form
- `POST /appointments/reschedule/{id}` - Update reschedule

### Medical Records
- `GET /medical-records/create` - Show create form
- `POST /medical-records/create` - Add medical record
- `GET /medical-records/patient/{patientId}` - View patient history
- `GET /medical-records/{id}` - View record details

### Billing
- `POST /billing/generate` - Generate bill
- `GET /billing/patient/{patientId}` - View patient bills
- `POST /billing/pay/{billId}` - Process payment

### Admin
- `GET /admin/dashboard` - Admin dashboard
- `GET /admin/users` - Manage users
- `GET /admin/reports` - View reports

## Database Schema

### Users Collection
```json
{
  "_id": ObjectId,
  "username": "string",
  "password": "string",
  "email": "string",
  "userType": "PATIENT|DOCTOR|ADMIN|RECEPTIONIST",
  "active": boolean,
  "createdAt": ISODate
}
```

### Appointments Collection
```json
{
  "_id": ObjectId,
  "patientId": "string",
  "doctorId": "string",
  "appointmentDate": "string",
  "appointmentTime": "string",
  "status": "PENDING|CONFIRMED|CANCELLED|RESCHEDULED",
  "reason": "string",
  "createdAt": ISODate
}
```

## Testing Notes

### Sample Test Flow:
1. Register as a patient
2. View available doctors
3. Book an appointment
4. Doctor logs in and views appointments
5. Doctor adds medical record
6. System generates bill
7. Patient pays bill
8. Admin views dashboard with updated statistics

## Contributing

This is a solo OOAD miniproject. For improvements:
1. Follow SOLID principles
2. Add design patterns where applicable
3. Maintain separation of concerns
4. Write meaningful commit messages

## License

Educational Use - PESU Mini Project

## Contact

For questions or issues, refer to the project report: `PROJECT_REPORT.md`

---

**Project Status:** ✅ Complete
**Last Updated:** April 2026
