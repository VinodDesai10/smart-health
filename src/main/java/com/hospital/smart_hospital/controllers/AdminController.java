package com.hospital.smart_hospital.controllers;

import com.hospital.smart_hospital.services.UserService;
import com.hospital.smart_hospital.services.PatientService;
import com.hospital.smart_hospital.services.DoctorService;
import com.hospital.smart_hospital.services.AppointmentService;
import com.hospital.smart_hospital.services.BillingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private UserService userService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private BillingService billingService;

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        model.addAttribute("totalPatients", patientService.getAllPatients().size());
        model.addAttribute("totalDoctors", doctorService.getAllDoctors().size());
        model.addAttribute("totalAppointments", appointmentService.getAllAppointments().size());
        model.addAttribute("totalBills", billingService.getAllBills().size());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    @GetMapping("/reports")
    public String generateReports(Model model) {
        model.addAttribute("patientCount", patientService.getAllPatients().size());
        model.addAttribute("doctorCount", doctorService.getAllDoctors().size());
        model.addAttribute("appointmentCount", appointmentService.getAllAppointments().size());
        model.addAttribute("totalBillAmount",
                billingService.getAllBills().stream()
                        .mapToDouble(b -> b.getTotalAmount())
                        .sum());
        return "admin/reports";
    }

    @GetMapping("/appointments")
    public String viewAllAppointments(Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        return "admin/appointments";
    }

    @DeleteMapping("/user/{userId}")
    public String deleteUser(@PathVariable String userId) {
        userService.deleteUser(userId);
        return "redirect:/admin/users";
    }
}
