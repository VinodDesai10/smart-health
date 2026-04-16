package com.hospital.smart_hospital.controllers;

import com.hospital.smart_hospital.models.Appointment;
import com.hospital.smart_hospital.models.Bill;
import com.hospital.smart_hospital.models.Doctor;
import com.hospital.smart_hospital.models.Patient;
import com.hospital.smart_hospital.models.User;
import com.hospital.smart_hospital.repositories.UserRepository;
import com.hospital.smart_hospital.services.BillingService;
import com.hospital.smart_hospital.services.AppointmentService;
import com.hospital.smart_hospital.services.DoctorService;
import com.hospital.smart_hospital.services.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import lombok.extern.slf4j.Slf4j;
import java.util.List;

@Slf4j
@Controller
@RequestMapping("/billing")
public class BillingController {
    @Autowired
    private BillingService billingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientService patientService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private DoctorService doctorService;

    @PostMapping("/generate")
    public String generateBill(@RequestParam String patientId,
                              @RequestParam String appointmentId,
                              @RequestParam double consultationCharge,
                              @RequestParam double treatmentCharge,
                              Model model) {
        try {
            Bill bill = billingService.generateBill(patientId, appointmentId,
                                                    consultationCharge, treatmentCharge);
            model.addAttribute("message", "Bill generated successfully!");
            model.addAttribute("bill", bill);
            model.addAttribute("doctorName", getDoctorNameForBill(bill));
            return "billing/bill-generated";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    @PostMapping("/receptionist/generate/{appointmentId}")
    public String generateBillForCompletedAppointment(Authentication authentication,
                                                      @PathVariable String appointmentId,
                                                      @RequestParam(defaultValue = "0") double treatmentCharge,
                                                      RedirectAttributes redirectAttributes) {
        if (!hasRole(authentication, "ROLE_RECEPTIONIST")) {
            redirectAttributes.addFlashAttribute("error", "Only receptionist can generate bills from appointments");
            return "redirect:/appointments/list";
        }

        try {
            billingService.generateBillForCompletedAppointment(appointmentId, treatmentCharge);
            redirectAttributes.addFlashAttribute("message", "Bill generated using doctor's consultation fee");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/appointments/list";
    }

    @GetMapping("/patient/{patientId}")
    public String viewPatientBills(@PathVariable String patientId, Model model) {
        List<Bill> bills = billingService.getPatientBills(patientId);
        model.addAttribute("billDoctorNames", getBillDoctorNames(bills));
        model.addAttribute("bills", bills);
        model.addAttribute("patientId", patientId);
        return "billing/patient-bills";
    }

    @GetMapping("/patient/my")
    public String viewMyBills(Authentication authentication, Model model) {
        if (authentication == null || authentication.getName() == null) {
            model.addAttribute("bills", List.of());
            model.addAttribute("error", "Please login to view your bills");
            return "billing/patient-bills";
        }

        User user = userRepository.findByUsername(authentication.getName()).orElse(null);
        if (user == null) {
            model.addAttribute("bills", List.of());
            model.addAttribute("error", "Unable to find logged in user");
            return "billing/patient-bills";
        }

        Patient patient = patientService.getPatientByUserId(user.getId()).orElse(null);
        if (patient == null) {
            model.addAttribute("bills", List.of());
            model.addAttribute("error", "Patient profile not found for this account");
            return "billing/patient-bills";
        }

        List<Bill> bills = billingService.getPatientBills(patient.getId());
        model.addAttribute("billDoctorNames", getBillDoctorNames(bills));
        model.addAttribute("bills", bills);
        model.addAttribute("patientId", patient.getId());
        return "billing/patient-bills";
    }

    @GetMapping("/{billId}")
    public String viewBill(@PathVariable String billId, Model model) {
        Bill bill = billingService.getBillById(billId).orElse(null);
        model.addAttribute("doctorName", getDoctorNameForBill(bill));
        model.addAttribute("bill", bill);
        return "billing/view-bill";
    }

    @PostMapping("/pay/{billId}")
    public String processPayment(@PathVariable String billId,
                                @RequestParam String paymentMethod,
                                Model model) {
        try {
            Bill bill = billingService.processPayment(billId, paymentMethod);
            model.addAttribute("message", "Payment processed successfully!");
            model.addAttribute("bill", bill);
            return "billing/payment-success";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    @GetMapping("/pending")
    public String viewPendingBills(Model model) {
        List<Bill> bills = billingService.getPendingBills();
        model.addAttribute("bills", bills);
        return "billing/pending-bills";
    }

    @GetMapping("/all")
    public String viewAllBills(Model model) {
        List<Bill> bills = billingService.getAllBills();
        model.addAttribute("billDoctorNames", getBillDoctorNames(bills));
        model.addAttribute("bills", bills);
        return "billing/all-bills";
    }

    private java.util.Map<String, String> getBillDoctorNames(List<Bill> bills) {
        java.util.Map<String, String> billDoctorNames = new java.util.HashMap<>();
        for (Bill bill : bills) {
            billDoctorNames.put(bill.getId(), getDoctorNameForBill(bill));
        }
        return billDoctorNames;
    }

    private String getDoctorNameForBill(Bill bill) {
        if (bill == null || bill.getAppointmentId() == null || bill.getAppointmentId().isBlank()) {
            return "Unknown Doctor";
        }

        Appointment appointment = appointmentService.getAppointmentById(bill.getAppointmentId()).orElse(null);
        if (appointment == null || appointment.getDoctorId() == null || appointment.getDoctorId().isBlank()) {
            return "Unknown Doctor";
        }

        Doctor doctor = doctorService.getDoctorById(appointment.getDoctorId()).orElse(null);
        if (doctor == null) {
            return "Unknown Doctor";
        }

        return doctor.getFirstName() + " " + doctor.getLastName();
    }

    private boolean hasRole(Authentication authentication, String role) {
        if (authentication == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (role.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
