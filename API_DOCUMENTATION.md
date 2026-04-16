# API Endpoints Documentation
## Smart Hospital Management System

**Base URL:** `http://localhost:8080`
**Content-Type:** application/x-www-form-urlencoded (Thymeleaf forms)

---

## 🔐 Authentication Endpoints

### Register New User
- **URL:** `/auth/register`
- **Method:** GET, POST
- **Description:** Patient registration
- **GET Response:** Registration form (HTML)
- **POST Parameters:**
  - username (String, required)
  - email (String, required)
  - password (String, required)
  - phoneNumber (String, optional)
  - firstName (String, required)
  - lastName (String, required)
  - dateOfBirth (Date, optional)
  - gender (String, optional)
  - address (String, optional)
- **Success Response:** Redirect to /auth/login
- **Error Response:** Registration form with error message

### User Login
- **URL:** `/auth/login`
- **Method:** GET, POST
- **Description:** User authentication
- **GET Response:** Login form (HTML)
- **POST Parameters:**
  - username (String, required)
  - password (String, required)
- **Success Response:** Redirect to /dashboard
- **Error Response:** Login form with "Invalid username or password"

### Logout
- **URL:** `/auth/logout`
- **Method:** GET
- **Description:** User logout
- **Response:** Redirect to home page

---

## 📅 Appointment Endpoints

### Show Booking Form
- **URL:** `/appointments/book`
- **Method:** GET
- **Response:** Appointment booking form with doctor list

### Book Appointment
- **URL:** `/appointments/book`
- **Method:** POST
- **Parameters:**
  - patientId (String, required)
  - doctorId (String, required)
  - appointmentDate (Date, required)
  - appointmentTime (Time, required)
  - reason (String, required)
- **Success:** Confirmation page with appointmentId
- **Error:** Booking form with error message

### List Appointments
- **URL:** `/appointments/list`
- **Method:** GET
- **Query Parameters:**
  - patientId (String, optional) - Filter by patient
- **Response:** HTML table with appointments and action buttons
- **Actions Available:**
  - Confirm appointment
  - Cancel appointment
  - Reschedule appointment

### Confirm Appointment
- **URL:** `/appointments/confirm/{id}`
- **Method:** GET
- **Path Parameter:** id (Appointment ID)
- **Status Change:** PENDING → CONFIRMED
- **Notification:** Notifies patient and doctor observers
- **Response:** Confirmation page

### Cancel Appointment
- **URL:** `/appointments/cancel/{id}`
- **Method:** GET
- **Path Parameter:** id (Appointment ID)
- **Status Change:** Any → CANCELLED
- **Notification:** Notifies observers
- **Response:** Redirect to appointment list

### Show Reschedule Form
- **URL:** `/appointments/reschedule/{id}`
- **Method:** GET
- **Path Parameter:** id (Appointment ID)
- **Response:** Reschedule form with current appointment details

### Reschedule Appointment
- **URL:** `/appointments/reschedule/{id}`
- **Method:** POST
- **Path Parameter:** id (Appointment ID)
- **Parameters:**
  - newDate (Date, required)
  - newTime (Time, required)
- **Status Change:** Any → RESCHEDULED
- **Response:** Redirect to appointment list

---

## 👨‍⚕️ Doctor Endpoints

### List All Doctors
- **URL:** `/doctors/all`
- **Method:** GET
- **Response:** Doctor grid/list view with specialization and contact info

### View Doctor Profile
- **URL:** `/doctors/{id}`
- **Method:** GET
- **Path Parameter:** id (Doctor ID)
- **Response:** Doctor details, qualifications, patient reviews

### View Doctor Schedule
- **URL:** `/doctors/schedule/{doctorId}`
- **Method:** GET
- **Path Parameter:** doctorId (Doctor ID)
- **Response:** Weekly schedule grid with availability

### Create Doctor Schedule
- **URL:** `/doctors/schedule/create`
- **Method:** POST
- **Parameters:**
  - doctorId (String, required)
  - dayOfWeek (String, required)
  - startTime (Time, required)
  - endTime (Time, required)
  - maxAppointmentsPerDay (Integer, required)
- **Response:** Redirect to schedule view

### List Doctors by Specialty
- **URL:** `/doctors/specialty/{specialty}`
- **Method:** GET
- **Path Parameter:** specialty (String)
- **Response:** Filtered doctor list

### View Doctor Appointments
- **URL:** `/doctors/appointments/{doctorId}`
- **Method:** GET
- **Path Parameter:** doctorId (Doctor ID)
- **Response:** List of appointments for specific doctor

---

## 📋 Medical Record Endpoints

### Show Create Medical Record Form
- **URL:** `/medical-records/create`
- **Method:** GET
- **Response:** Medical record form

### Create Medical Record
- **URL:** `/medical-records/create`
- **Method:** POST
- **Parameters:**
  - patientId (String, required)
  - doctorId (String, required)
  - diagnosis (String, required)
  - treatment (String, required)
  - prescription (String, optional)
  - notes (String, optional)
  - reportFile (File, optional)
- **Success:** Confirmation with recordId

### View Patient Medical History
- **URL:** `/medical-records/patient/{patientId}`
- **Method:** GET
- **Path Parameter:** patientId (Patient ID)
- **Response:** Timeline of all medical records for patient

### View Medical Record Details
- **URL:** `/medical-records/{id}`
- **Method:** GET
- **Path Parameter:** id (Record ID)
- **Response:** Complete record details with prescriptions

### Show Edit Medical Record Form
- **URL:** `/medical-records/edit/{id}`
- **Method:** GET
- **Path Parameter:** id (Record ID)
- **Response:** Edit form with current record data

### Update Medical Record
- **URL:** `/medical-records/edit/{id}`
- **Method:** POST
- **Path Parameter:** id (Record ID)
- **Parameters:** Same as create
- **Response:** Redirect to record details

---

## 💳 Billing Endpoints

### Generate Bill
- **URL:** `/billing/generate`
- **Method:** POST
- **Parameters:**
  - patientId (String, required)
  - appointmentId (String, required)
  - consultationCharge (Double, required)
  - treatmentCharge (Double, required)
- **Strategy Applied:** Standard or Insurance based on patient type
- **Total Calculation:**
  - Standard: consultationCharge + treatmentCharge
  - Insurance: (consultationCharge + treatmentCharge) * 0.8
- **Response:** Bill page with generated amount

### View Patient Bills
- **URL:** `/billing/patient/{patientId}`
- **Method:** GET
- **Path Parameter:** patientId (Patient ID)
- **Response:** Table of all bills for patient with status

### View Bill Details
- **URL:** `/billing/{billId}`
- **Method:** GET
- **Path Parameter:** billId (Bill ID)
- **Response:** Complete bill with itemized charges

### Process Payment
- **URL:** `/billing/pay/{billId}`
- **Method:** POST
- **Path Parameter:** billId (Bill ID)
- **Parameters:**
  - paymentMethod (String: CASH, CARD, INSURANCE, ONLINE)
- **Status Change:** PENDING → PAID
- **Response:** Payment confirmation page

### View Pending Bills
- **URL:** `/billing/pending`
- **Method:** GET
- **Response:** List of all unpaid bills (Admin only)

### View All Bills
- **URL:** `/billing/all`
- **Method:** GET
- **Response:** List of all bills in system (Admin only)

---

## 👤 Patient Endpoints

### View Patient Profile
- **URL:** `/patients/{patientId}`
- **Method:** GET
- **Response:** Patient information and statistics

### Update Patient Information
- **URL:** `/patients/edit/{patientId}`
- **Method:** GET, POST
- **GET:** Edit form
- **POST:** Update patient data
- **Response:** Updated profile page

---

## 🔐 Admin Endpoints

### Admin Dashboard
- **URL:** `/admin/dashboard`
- **Method:** GET
- **Required Role:** ADMIN
- **Response:** Statistics dashboard with:
  - Total Patients count
  - Total Doctors count
  - Total Appointments count
  - Total Bills count
  - Quick action buttons

### Manage Users
- **URL:** `/admin/users`
- **Method:** GET
- **Required Role:** ADMIN
- **Response:** Table of all users (PATIENT, DOCTOR, ADMIN, RECEPTIONIST)
- **Actions:** View, Edit, Disable, Delete

### Delete User
- **URL:** `/admin/user/{userId}`
- **Method:** DELETE
- **Required Role:** ADMIN
- **Path Parameter:** userId (User ID)
- **Response:** Redirect to users list

### View Reports
- **URL:** `/admin/reports`
- **Method:** GET
- **Required Role:** ADMIN
- **Response:** System analytics:
  - Patient count
  - Doctor count
  - Appointment count
  - Total revenue

### View All Appointments (Admin)
- **URL:** `/admin/appointments`
- **Method:** GET
- **Required Role:** ADMIN
- **Response:** All system appointments with filters

---

## 🏠 Home/Navigation Endpoints

### Home Page
- **URL:** `/`
- **Method:** GET
- **Response:** Landing page with features overview

### Dashboard
- **URL:** `/dashboard`
- **Method:** GET
- **Response:** Role-specific dashboard
  - Patient: Appointments, doctors, records, bills
  - Doctor: Schedule, appointments, records
  - Admin: System statistics

### About Page
- **URL:** `/about`
- **Method:** GET
- **Response:** System information page

### Contact Page
- **URL:** `/contact`
- **Method:** GET
- **Response:** Contact information

---

## ⚠️ Error Responses

### Format
All error endpoints redirect to `/error` with error message displayed

### Common Error Codes
- 400: Bad Request (Invalid parameters)
- 404: Not Found (Resource doesn't exist)
- 500: Server Error (Unexpected issue)

### Error Page
**URL:** `/error`
- **Display:** Error message from exception
- **Actions:** Go Back button, Dashboard link

---

## ✅ Success Responses

### Format
Success pages display with:
- ✅ Success icon
- Message (e.g., "Appointment booked successfully!")
- Key information (IDs, details)
- Navigation links

### Success Page
**URL:** `/success` (or specific success templates)

---

## 🔄 HTTP Status Codes

| Code | Meaning | Action |
|------|---------|--------|
| 200 | OK | Request successful |
| 302 | Found | Redirect response |
| 400 | Bad Request | Invalid parameters |
| 404 | Not Found | Resource missing |
| 500 | Server Error | Unexpected error |

---

## 🔗 API Workflows

### Workflow 1: Patient Registration & Appointment Booking
```
1. GET /auth/register → Registration form
2. POST /auth/register → Create patient
3. GET /auth/login → Login form
4. POST /auth/login → Authenticate
5. GET /appointments/book → Booking form
6. POST /appointments/book → Create appointment
```

### Workflow 2: Doctor Adding Medical Records
```
1. POST /auth/login → Authenticate as doctor
2. GET /doctors/appointments/{doctorId} → View appointments
3. GET /medical-records/create → Record form
4. POST /medical-records/create → Save record
5. GET /medical-records/patient/{patientId} → View history
```

### Workflow 3: Billing & Payment
```
1. POST /billing/generate → Create bill
2. GET /billing/{billId} → View bill details
3. POST /billing/pay/{billId} → Process payment
4. GET /billing/patient/{patientId} → View payment status
```

### Workflow 4: Admin Oversight
```
1. GET /admin/dashboard → View statistics
2. GET /admin/users → List all users
3. GET /admin/appointments → View all appointments
4. GET /admin/reports → Generate reports
```

---

## 📊 Request/Response Examples

### Example 1: Book Appointment
**Request:**
```
POST /appointments/book
patientId=pat123&doctorId=doc456&appointmentDate=2026-05-15&appointmentTime=14:30&reason=Regular+checkup
```

**Response:**
```html
<!-- Appointment booked successfully! -->
<!-- Appointment ID: apt789 -->
```

### Example 2: Generate Bill
**Request:**
```
POST /billing/generate
patientId=pat123&appointmentId=apt789&consultationCharge=100&treatmentCharge=50
```

**Response:**
```html
<!-- Bill generated successfully! -->
<!-- Total Amount: $150 (Standard Billing) or $120 (Insurance) -->
```

### Example 3: Process Payment
**Request:**
```
POST /billing/pay/bill123
paymentMethod=ONLINE
```

**Response:**
```html
<!-- Payment processed successfully! -->
<!-- Status: PAID -->
```

---

## 🔐 Authentication & Authorization

### Role-Based Access Control
```
PATIENT:
- GET /appointments/book
- POST /appointments/book
- GET /medical-records/patient/{id}
- GET /billing/patient/{id}

DOCTOR:
- GET /doctors/appointments/{id}
- POST /medical-records/create
- GET /doctors/schedule/{id}

ADMIN:
- GET /admin/* (all admin endpoints)

RECEPTIONIST:
- POST /appointments/book (for patients)
- POST /billing/generate
- Can register patients
```

### Session Management
- User session maintained via Spring Security
- Role automatically assigned on registration
- Logout clears session

---

## 🧪 Testing Endpoints with curl

### Test Registration
```bash
curl -X POST http://localhost:8080/auth/register \
  -d "username=testuser&email=test@hospital.com&password=pass123&firstName=Test&lastName=User"
```

### Test Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -d "username=testuser&password=pass123"
```

### Test Book Appointment
```bash
curl -X POST http://localhost:8080/appointments/book \
  -d "patientId=pat123&doctorId=doc456&appointmentDate=2026-05-15&appointmentTime=14:30&reason=Checkup"
```

---

**Complete API Documentation**
**For more details, see PROJECT_REPORT.md**
