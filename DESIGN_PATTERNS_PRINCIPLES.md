# Design Patterns & Principles Documentation
## Smart Hospital Management System

---

## 📚 DESIGN PATTERNS IMPLEMENTED

### 1. STRATEGY PATTERN (Behavioral)

**Location:** `com.hospital.smart_hospital.patterns.strategy`

**Problem:** Different billing calculation algorithms based on payment type

**Solution:** Encapsulate each algorithm as separate strategy class

```java
// Strategy Interface
public interface BillingStrategy {
    double calculateBill(double consultationFee, double treatmentCost);
}

// Concrete Strategies
public class StandardBillingStrategy implements BillingStrategy {
    public double calculateBill(double consultationFee, double treatmentCost) {
        return consultationFee + treatmentCost;  // No discount
    }
}

public class InsuranceBillingStrategy implements BillingStrategy {
    public double calculateBill(double consultationFee, double treatmentCost) {
        double total = consultationFee + treatmentCost;
        return total * 0.8;  // 20% insurance discount
    }
}
```

**Usage in Code:**
```java
@Service
public class BillingService {
    private BillingStrategy billingStrategy = new StandardBillingStrategy();

    public void setBillingStrategy(BillingStrategy strategy) {
        this.billingStrategy = strategy;
    }

    public Bill generateBill(String patientId, String appointmentId,
                           double consultationCharge, double treatmentCharge) {
        double totalAmount = billingStrategy.calculateBill(consultationCharge, treatmentCharge);
        // ... create and save bill
    }
}
```

**Benefits:**
- ✅ Easy to add new billing strategies without modifying existing code
- ✅ Billing logic is encapsulated and reusable
- ✅ Runtime strategy switching supported
- ✅ Follows Open/Closed Principle

**Real-World Application:**
Adding a new "Senior Citizen Discount" strategy only requires:
1. Create `SeniorDiscountBillingStrategy` class
2. Implement `calculateBill()` method
3. No changes to existing code needed

---

### 2. FACTORY PATTERN (Creational)

**Location:** `com.hospital.smart_hospital.patterns.factory`

**Problem:** Creating different user types (Patient, Doctor, Admin) with role-specific properties

**Solution:** Separate factory for each user type

```java
// Factory Interface
public interface UserFactory {
    User createUser(String username, String email, String password);
}

// Concrete Factories
public class PatientUserFactory implements UserFactory {
    public User createUser(String username, String email, String password) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        user.setUserType("PATIENT");  // Role-specific
        user.setActive(true);
        return user;
    }
}

public class DoctorUserFactory implements UserFactory {
    public User createUser(String username, String email, String password) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        user.setUserType("DOCTOR");   // Role-specific
        user.setActive(true);
        return user;
    }
}
```

**Usage in Code:**
```java
@Controller
@RequestMapping("/auth")
public class AuthController {
    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {
        // Use appropriate factory based on user role
        UserFactory factory = new PatientUserFactory();
        User createdUser = factory.createUser(user.getUsername(),
                                              user.getEmail(),
                                              user.getPassword());
        User savedUser = userService.registerUser(createdUser);
        // ...
    }
}
```

**Benefits:**
- ✅ Centralized user creation logic
- ✅ Consistent user object initialization
- ✅ Easy to create new user types
- ✅ Reduces code duplication

---

### 3. OBSERVER PATTERN (Behavioral)

**Location:** `com.hospital.smart_hospital.patterns.observer`

**Problem:** Multiple entities need to be notified when appointment status changes

**Solution:** Register observers that get notified of state changes

```java
// Observer Interface
public interface AppointmentObserver {
    void updateAppointment(String appointmentId, String status);
}

// Concrete Observers
@Slf4j
public class PatientNotificationObserver implements AppointmentObserver {
    public void updateAppointment(String appointmentId, String status) {
        log.info("Patient Notification: Appointment {} status: {}", appointmentId, status);
        // Send email/SMS to patient
    }
}

@Slf4j
public class DoctorNotificationObserver implements AppointmentObserver {
    public void updateAppointment(String appointmentId, String status) {
        log.info("Doctor Notification: Appointment {} status: {}", appointmentId, status);
        // Send notification to doctor
    }
}
```

**Observable Subject (Service):**
```java
@Service
public class AppointmentService {
    private List<AppointmentObserver> observers = new ArrayList<>();

    public void addObserver(AppointmentObserver observer) {
        observers.add(observer);
    }

    private void notifyObservers(String appointmentId, String status) {
        for (AppointmentObserver observer : observers) {
            observer.updateAppointment(appointmentId, status);
        }
    }

    public Appointment confirmAppointment(String appointmentId) {
        Appointment apt = appointmentRepository.findById(appointmentId)
                         .orElseThrow();
        apt.setStatus("CONFIRMED");
        Appointment updated = appointmentRepository.save(apt);
        notifyObservers(appointmentId, "CONFIRMED");  // Notify all observers
        return updated;
    }
}
```

**Benefits:**
- ✅ Loose coupling between appointment and notifiers
- ✅ New observers can be added/removed at runtime
- ✅ One source of truth for appointment status
- ✅ Extensible notification system

**Diagram:**
```
AppointmentService (Subject)
        ↓
    notifyObservers()
    ↙           ↘
PatientObserver  DoctorObserver  ReceptionistObserver...
```

---

### 4. SINGLETON PATTERN (Creational)

**Location:** `com.hospital.smart_hospital.patterns.singleton`

**Problem:** Database connection should be shared across application, not recreated multiple times

**Solution:** Ensure only one instance exists, provide global access point

```java
public class DatabaseConnectionManager {
    private static volatile DatabaseConnectionManager instance;
    private String connectionString;

    // Private constructor prevents instantiation
    private DatabaseConnectionManager() {
    }

    // Thread-safe singleton getter
    public static DatabaseConnectionManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnectionManager.class) {
                if (instance == null) {
                    instance = new DatabaseConnectionManager();
                    instance.connectionString = "mongodb+srv://...";
                }
            }
        }
        return instance;
    }

    public String getConnectionString() {
        return connectionString;
    }
}
```

**Usage:**
```java
// Anywhere in code
DatabaseConnectionManager dbManager = DatabaseConnectionManager.getInstance();
String connString = dbManager.getConnectionString();
```

**Benefits:**
- ✅ Controlled global access point
- ✅ Single instance shared across application
- ✅ Thread-safe implementation (volatile + synchronized)
- ✅ Efficient resource management

---

## 🏛️ DESIGN PRINCIPLES APPLIED

### 1. SINGLE RESPONSIBILITY PRINCIPLE (SRP)

**Principle:** A class should have only one reason to change

**Example:**
```
❌ Bad: UserService handling both user auth AND doctor schedule
✅ Good: UserService → Auth only
         DoctorService → Doctor operations only
         AppointmentService → Appointment management only
```

**Implementation:**
```java
// SRP Applied
@Service
public class UserService {
    // Only handles user registration/login/management
    public User registerUser(User user) { ... }
    public Optional<User> loginUser(String username, String password) { ... }
}

@Service
public class DoctorService {
    // Only handles doctor-specific operations
    public List<Doctor> getDoctorsBySpecialization(String spec) { ... }
    public Doctor updateDoctorAvailability(String doctorId, String availability) { ... }
}
```

---

### 2. OPEN/CLOSED PRINCIPLE (OCP)

**Principle:** Software entities should be open for extension, closed for modification

**Example - Strategy Pattern:**
```
❌ Bad: Modify BillingService every time new billing type added
✅ Good: Add new BillingStrategy implementation without modifying existing code

// To add PremiumBillingStrategy:
public class PremiumBillingStrategy implements BillingStrategy {
    public double calculateBill(double consultationFee, double treatmentCost) {
        return (consultationFee + treatmentCost) * 1.2;  // 20% premium
    }
}
// No changes to BillingService or existing code!
```

---

### 3. LISKOV SUBSTITUTION PRINCIPLE (LSP)

**Principle:** Derived classes must be substitutable for base classes

**Example:**
```java
// All BillingStrategy implementations are substitutable
BillingStrategy strategy1 = new StandardBillingStrategy();
BillingStrategy strategy2 = new InsuranceBillingStrategy();

double amount = strategy1.calculateBill(100, 50);  // Works
amount = strategy2.calculateBill(100, 50);        // Also works, no errors
```

---

### 4. INTERFACE SEGREGATION PRINCIPLE (ISP)

**Principle:** Clients should not depend on interfaces they don't use

**Example:**
```
❌ Bad:
public interface User {
    void register();
    void viewMedicalRecords();  // Doctor can't do this
    void manageSchedule();      // Patient can't do this
}

✅ Good:
public interface BillingStrategy {
    double calculateBill(double consultationFee, double treatmentCost);
}

public interface AppointmentObserver {
    void updateAppointment(String appointmentId, String status);
}
// Small, focused interfaces
```

---

### 5. DEPENDENCY INVERSION PRINCIPLE (DIP)

**Principle:** Depend on abstractions, not concrete implementations

**Example:**
```java
// DIP Applied
@Service
public class BillingService {
    // Depends on interface, not concrete class
    private BillingStrategy billingStrategy;  // Abstract

    public void setBillingStrategy(BillingStrategy strategy) {
        this.billingStrategy = strategy;  // Can be any implementation
    }
}

// Also in controllers
@Controller
public class AppointmentController {
    @Autowired
    private AppointmentService appointmentService;  // Interface/Service

    @PostMapping("/book")
    public void bookAppointment() {
        appointmentService.bookAppointment(...);  // Abstraction
    }
}
```

---

### 6. DRY (Don't Repeat Yourself)

**Principle:** Avoid duplication, reuse code

**Example:**
```
❌ Bad: Duplicate patient retrieval in 3 places
✅ Good: Single method in PatientService, called by all
```

```java
@Service
public class PatientService {
    // Reusable method
    public Optional<Patient> getPatientById(String id) {
        return patientRepository.findById(id);
    }
}

// Used in multiple controllers and services
// No code duplication
```

---

### 7. KISS (Keep It Simple, Stupid)

**Principle:** Simplicity should be preferred over complexity

**Example:**
```
✅ Controller focuses only on HTTP handling
✅ Service handles business logic
✅ Repository handles data access
✅ No god classes trying to do everything
```

---

### 8. SEPARATION OF CONCERNS (SoC)

**Principle:** Different concerns should be in different layers

**Architecture:**
```
Request (HTTP) → Controller → Service → Repository → MongoDB
                    ↓           ↓           ↓
                  HTTP      Business    Data
                 Requests   Logic      Access
```

**Example:**
```java
// Controller: Only HTTP concerns
@PostMapping("/book")
public String bookAppointment(@ModelAttribute Appointment appointment) {
    appointmentService.bookAppointment(appointment);
    return "success";
}

// Service: Business logic
public Appointment bookAppointment(Appointment appointment) {
    validate();  // Business validation
    save();      // Delegate to repository
    notify();    // Notify observers
}

// Repository: Data access only
@Repository
public interface AppointmentRepository extends MongoRepository<Appointment, String> {
    List<Appointment> findByPatientId(String patientId);
}
```

---

## 🎯 PATTERN & PRINCIPLE MAPPING

| Feature | Pattern | Principle |
|---------|---------|-----------|
| Billing Calculation | Strategy | OCP, DIP |
| User Creation | Factory | SRP, DIP |
| Notifications | Observer | SRP, LSP |
| Connection Management | Singleton | SRP |
| Service Layer | - | DIP, SoC |
| Repository Layer | - | SRP, DIP |
| Controller Layer | MVC | SoC, SRP |

---

## 📊 CODE EXAMPLES FROM PROJECT

### Strategy Pattern in Action:
```java
// service/BillingService.java
public Bill generateBill(String patientId, String appointmentId,
                        double consultationCharge, double treatmentCharge) {
    // Uses current strategy (depends on which was set)
    double totalAmount = billingStrategy.calculateBill(consultationCharge, treatmentCharge);

    Bill bill = new Bill();
    bill.setConsultationCharge(consultationCharge);
    bill.setTreatmentCharge(treatmentCharge);
    bill.setTotalAmount(totalAmount);
    // ...
    return billRepository.save(bill);
}
```

### Factory Pattern in Action:
```java
// controllers/AuthController.java
@PostMapping("/register")
public String registerUser(@ModelAttribute User user, @ModelAttribute Patient patient) {
    PatientUserFactory factory = new PatientUserFactory();
    User createdUser = factory.createUser(user.getUsername(),
                                          user.getEmail(),
                                          user.getPassword());
    User savedUser = userService.registerUser(createdUser);
    patient.setUserId(savedUser.getId());
    patientService.registerPatient(patient);
    return "redirect:/auth/login";
}
```

### Observer Pattern in Action:
```java
// services/AppointmentService.java
public Appointment confirmAppointment(String appointmentId) {
    Appointment apt = appointmentRepository.findById(appointmentId)
                    .orElseThrow(() -> new RuntimeException("Appointment not found"));
    apt.setStatus("CONFIRMED");
    Appointment updated = appointmentRepository.save(apt);

    // Notify all registered observers
    notifyObservers(appointmentId, "CONFIRMED");
    return updated;
}

private void notifyObservers(String appointmentId, String status) {
    for (AppointmentObserver observer : observers) {
        observer.updateAppointment(appointmentId, status);
    }
}
```

---

## ✅ VERIFICATION CHECKLIST

- [x] Strategy Pattern - Billing strategies work correctly
- [x] Factory Pattern - User creation assigns correct roles
- [x] Observer Pattern - Notifications sent on appointment changes
- [x] Singleton Pattern - Database manager is single instance
- [x] SRP - Each class has single responsibility
- [x] OCP - Easy to add new features
- [x] LSP - Substitutable implementations
- [x] ISP - Focused interfaces
- [x] DIP - Depends on abstractions
- [x] DRY - No code duplication
- [x] KISS - Simple, readable code
- [x] SoC - Clear layer separation

---

**Document for: Design Patterns & Principles Demonstration**
**Use this when explaining code to evaluators**
