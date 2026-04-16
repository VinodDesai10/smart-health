# Getting Started - Quick Setup Guide
## Smart Hospital Management System

**Last Updated:** April 2026
**Status:** ✅ Ready for Deployment

---

## ⚡ 5-Minute Quick Start

### Prerequisites
- Java 17+ installed
- Maven 3.6+ installed
- MongoDB Atlas account (free tier available)

### Step 1: Clone & Build (1 minute)
```bash
cd smart-hospital
mvn clean install
```

### Step 2: Configure MongoDB (2 minutes)
1. Go to https://www.mongodb.com/cloud/atlas
2. Create cluster → Get Connection String
3. Edit `src/main/resources/application.properties`:
```properties
spring.data.mongodb.uri=mongodb+srv://YOUR_USER:YOUR_PASSWORD@YOUR_CLUSTER.mongodb.net/smart_hospital
```

### Step 3: Run Application (1 minute)
```bash
mvn spring-boot:run
```

### Step 4: Access & Test (1 minute)
- Open: http://localhost:8080
- Register as patient
- Login and explore

---

## 📖 Complete Setup

### Installation

```bash
# 1. Clone repository
git clone https://github.com/username/smart-hospital.git
cd smart-hospital

# 2. Build project
mvn clean install

# 3. Run application
mvn spring-boot:run
```

Application starts on: **http://localhost:8080**

### Configuration

**MongoDB Atlas Setup:**
1. Create free account at mongodb.com/cloud/atlas
2. Create a cluster (M0 free tier)
3. Whitelist your IP address
4. Get connection string (Driver: Java 4.3+)
5. Update `application.properties`:

```properties
spring.data.mongodb.uri=mongodb+srv://username:password@cluster-name.mongodb.net/smart_hospital?retryWrites=true&w=majority
spring.data.mongodb.database=smart_hospital
spring.data.mongodb.auto-index-creation=true
```

---

## 🧪 Test the Application

### Test Account Credentials

**Admin Account:**
```
Username: admin
Password: admin123
```

### Test Patient Registration Flow

```
1. Go to: http://localhost:8080/auth/register
2. Fill form:
   - Username: john_patient
   - Email: john@hospital.com
   - Password: password123
   - First Name: John
   - Last Name: Doe
   - Date of Birth: 1990-05-15
   - Gender: Male
   - Address: 123 Main St, City

3. Click Register
4. Login with credentials
5. Access dashboard
```

### Test Appointment Booking

```
1. Login as patient
2. Click "Book Appointment"
3. Select doctor from dropdown
4. Choose appointment date
5. Choose appointment time
6. Enter reason: "Regular checkup"
7. Submit
```

### Test Admin Dashboard

```
1. Navigate to: http://localhost:8080/admin/dashboard
2. View statistics:
   - Total Patients
   - Total Doctors
   - Total Appointments
   - Total Bills
3. Click "Manage Users" to view all registered users
```

---

## 📁 Project Structure

```
smart-hospital/
├── src/main/java/com/hospital/smart_hospital/
│   ├── models/                 # Domain entities
│   ├── repositories/           # MongoDB access
│   ├── services/              # Business logic
│   ├── controllers/           # HTTP handlers
│   ├── patterns/              # Design patterns
│   │   ├── strategy/
│   │   ├── factory/
│   │   ├── observer/
│   │   └── singleton/
│   └── SmartHospitalApplication.java
│
├── src/main/resources/
│   ├── templates/             # Thymeleaf views
│   │   ├── auth/
│   │   ├── appointments/
│   │   ├── doctors/
│   │   ├── medical-records/
│   │   ├── billing/
│   │   └── admin/
│   └── application.properties  # Configuration
│
├── diagrams/                   # UML diagrams (PlantUML)
│   ├── UseCase.puml
│   ├── ClassDiagram.puml
│   └── ActivityDiagram_*.puml
│
├── pom.xml                     # Maven dependencies
├── README.md                   # Architecture guide
├── PROJECT_REPORT.md          # Complete documentation
└── SUBMISSION_GUIDE.md        # Submission checklist
```

---

## 🌐 Application URLs

| Feature | URL | Method |
|---------|-----|--------|
| Home | http://localhost:8080/ | GET |
| Register | http://localhost:8080/auth/register | GET/POST |
| Login | http://localhost:8080/auth/login | GET/POST |
| Dashboard | http://localhost:8080/dashboard | GET |
| Book Appointment | http://localhost:8080/appointments/book | GET/POST |
| View Appointments | http://localhost:8080/appointments/list | GET |
| Doctor List | http://localhost:8080/doctors/all | GET |
| Medical Records | http://localhost:8080/medical-records/patient/{patientId} | GET |
| Billing | http://localhost:8080/billing/patient/{patientId} | GET |
| Admin Dashboard | http://localhost:8080/admin/dashboard | GET |

---

## ⚙️ Configuration Reference

### application.properties

```properties
# Server Configuration
server.port=8080
spring.application.name=smart-hospital

# MongoDB Configuration
spring.data.mongodb.uri=mongodb+srv://user:pass@cluster.mongodb.net/smart_hospital
spring.data.mongodb.auto-index-creation=true

# Thymeleaf Configuration
spring.thymeleaf.enabled=true
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html
spring.thymeleaf.mode=HTML
spring.thymeleaf.cache=false

# Security
spring.security.user.name=admin
spring.security.user.password=admin123
spring.security.user.roles=ADMIN

# Logging
logging.level.root=INFO
logging.level.com.hospital.smart_hospital=DEBUG
```

---

## 🔍 Key Files to Understand

### Entry Point
- **SmartHospitalApplication.java** - Spring Boot application starter

### Models (Database Entities)
- **User.java** - Base user class
- **Patient.java** - Patient information
- **Doctor.java** - Doctor profile
- **Appointment.java** - Appointment booking
- **MedicalRecord.java** - Medical history
- **Bill.java** - Billing data
- **Schedule.java** - Doctor scheduling

### Services (Business Logic)
- **UserService.java** - User management
- **AppointmentService.java** - Appointment operations (with Observer pattern)
- **BillingService.java** - Billing calculations (with Strategy pattern)
- **DoctorService.java** - Doctor operations
- **PatientService.java** - Patient operations
- **MedicalRecordService.java** - Medical record management
- **ScheduleService.java** - Schedule management

### Controllers (HTTP Endpoints)
- **AuthController.java** - Auth endpoints (with Factory pattern)
- **AppointmentController.java** - Appointment endpoints
- **DoctorController.java** - Doctor endpoints
- **BillingController.java** - Billing endpoints
- **AdminController.java** - Admin endpoints
- **HomeController.java** - Home pages
- **MedicalRecordController.java** - Medical record endpoints

### Design Patterns
- **Strategy Pattern** - Billing strategies
- **Factory Pattern** - User creation
- **Observer Pattern** - Notifications
- **Singleton Pattern** - Database connection

---

## 🐛 Troubleshooting

### Issue: MongoDB Connection Error
```
Error: com.mongodb.MongoSocketException
Solution:
1. Check connection string in application.properties
2. Whitelist your IP in MongoDB Atlas
3. Verify credentials are correct
```

### Issue: Port 8080 Already in Use
```
Error: Address already in use
Solution:
- Change port: server.port=8081 in application.properties
- Or kill process: lsof -ti:8080 | xargs kill -9
```

### Issue: Thymeleaf Template Not Found
```
Error: Template not found: [template-name]
Solution:
- Verify file exists in src/main/resources/templates/
- Correct template folder structure
- Check file naming convention
```

### Issue: MongoDB Collections Not Created
```
Solution:
- MongoDB Atlas auto-creates collections on first insert
- Ensure spring.data.mongodb.auto-index-creation=true
- Make test insertion through application
```

---

## 📝 Database Collections

After first run, MongoDB will create:
```
Database: smart_hospital
Collections:
  - users
  - patients
  - doctors
  - appointments
  - medical_records
  - bills
  - schedules
```

---

## 🚀 Development Workflow

### 1. Make Code Changes
Edit any Java file in `src/main/java/`

### 2. Rebuild (optional with dev tools)
mvn compile

### 3. Application Auto-Reloads
Spring DevTools auto-reloads changes

### 4. Test Changes
Refresh browser or test via endpoints

---

## 📦 Dependency Management

### Update Dependencies
```bash
mvn dependency:update-snapshots
mvn clean install
```

### View Dependency Tree
```bash
mvn dependency:tree
```

### Key Dependencies
- Spring Boot 4.0.5
- Spring Data MongoDB
- Spring Security
- Thymeleaf
- Lombok
- Maven Compiler

---

## 💾 Backup & Recovery

### Backup MongoDB Data
```bash
mongodump --uri "mongodb+srv://user:pass@cluster.mongodb.net/smart_hospital"
```

### Restore Data
```bash
mongorestore --uri "mongodb+srv://user:pass@cluster.mongodb.net" ./dump
```

---

## ✅ Verification Checklist

- [ ] Java 17+ installed
- [ ] Maven working
- [ ] MongoDB Atlas cluster created
- [ ] Connection string configured
- [ ] Application builds: `mvn clean install`
- [ ] Application runs: `mvn spring-boot:run`
- [ ] Homepage loads: localhost:8080
- [ ] Can register account
- [ ] Can login
- [ ] Dashboard displays
- [ ] Database collections created

---

## 📞 Getting Help

### Common Issues
1. **Build fails** → Run `mvn clean install -U`
2. **Port conflict** → Change `server.port` in properties
3. **MongoDB error** → Check connection string & whitelist IP
4. **Template error** → Verify template file exists

### Documentation
- README.md - Architecture overview
- PROJECT_REPORT.md - Complete documentation
- DESIGN_PATTERNS_PRINCIPLES.md - Pattern explanations

---

**Setup Complete! Happy Development! 🚀**
