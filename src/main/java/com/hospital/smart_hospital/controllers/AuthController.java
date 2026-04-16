package com.hospital.smart_hospital.controllers;

import com.hospital.smart_hospital.models.User;
import com.hospital.smart_hospital.models.Patient;
import com.hospital.smart_hospital.models.Doctor;
import com.hospital.smart_hospital.repositories.UserRepository;
import com.hospital.smart_hospital.services.UserService;
import com.hospital.smart_hospital.services.PatientService;
import com.hospital.smart_hospital.services.DoctorService;
import com.hospital.smart_hospital.patterns.factory.DoctorUserFactory;
import com.hospital.smart_hospital.patterns.factory.PatientUserFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private UserService userService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user,
                               @ModelAttribute Patient patient,
                               @ModelAttribute Doctor doctor,
                               @RequestParam(defaultValue = "PATIENT") String accountType,
                               Model model) {
        try {
            // Validate input
            if (user.getUsername() == null || user.getUsername().isEmpty()) {
                model.addAttribute("error", "Username is required");
                return "auth/register";
            }
            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                model.addAttribute("error", "Password is required");
                return "auth/register";
            }

            String normalizedAccountType = accountType == null ? "PATIENT" : accountType.trim().toUpperCase();

            if (!("PATIENT".equals(normalizedAccountType)
                    || "DOCTOR".equals(normalizedAccountType)
                    || "ADMIN".equals(normalizedAccountType)
                    || "RECEPTIONIST".equals(normalizedAccountType))) {
                model.addAttribute("error", "Invalid account type");
                return "auth/register";
            }

            if ("DOCTOR".equals(normalizedAccountType)) {
                if (doctor.getSpecialization() == null || doctor.getSpecialization().isBlank()) {
                    model.addAttribute("error", "Specialization is required for doctor registration");
                    return "auth/register";
                }
                if (doctor.getLicenseNumber() == null || doctor.getLicenseNumber().isBlank()) {
                    model.addAttribute("error", "License number is required for doctor registration");
                    return "auth/register";
                }
            }

            // Use Factory Pattern to create selected user type
            User createdUser;
            if ("DOCTOR".equals(normalizedAccountType)) {
                DoctorUserFactory factory = new DoctorUserFactory();
                createdUser = factory.createUser(user.getUsername(), user.getEmail(), user.getPassword());
            } else if ("PATIENT".equals(normalizedAccountType)) {
                PatientUserFactory factory = new PatientUserFactory();
                createdUser = factory.createUser(user.getUsername(), user.getEmail(), user.getPassword());
            } else {
                createdUser = new User();
                createdUser.setUsername(user.getUsername());
                createdUser.setEmail(user.getEmail());
                createdUser.setPassword(user.getPassword());
                createdUser.setUserType(normalizedAccountType);
                createdUser.setActive(true);
            }

            createdUser.setPhoneNumber(user.getPhoneNumber());

            // Encode password before saving
            createdUser.setPassword(passwordEncoder.encode(user.getPassword()));

            User savedUser = userService.registerUser(createdUser);

            if ("DOCTOR".equals(normalizedAccountType)) {
                doctor.setUserId(savedUser.getId());
                doctorService.registerDoctor(doctor);
                log.info("Doctor registered successfully: {}", user.getUsername());
            } else if ("PATIENT".equals(normalizedAccountType)) {
                // Register patient profile
                patient.setUserId(savedUser.getId());
                patientService.registerPatient(patient);
                log.info("Patient registered successfully: {}", user.getUsername());
            } else {
                log.info("{} registered successfully: {}", normalizedAccountType, user.getUsername());
            }

            return "redirect:/auth/login?success=true";
        } catch (Exception e) {
            log.error("Registration error: {}", e.getMessage());
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            model.addAttribute("user", user);
            return "auth/register";
        }
    }

    @GetMapping("/login")
    public String showLoginPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/login";
    }

    @GetMapping("/logout")
    public String logout() {
        return "redirect:/";
    }

    @GetMapping("/post-login")
    public String postLogin(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return "redirect:/auth/login";
        }

        User user = userRepository.findByUsername(authentication.getName()).orElse(null);
        String roleFromUserType = user == null || user.getUserType() == null
                ? "PATIENT"
                : user.getUserType().trim().toUpperCase();

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_ADMIN".equals(authority.getAuthority()) || "ADMIN".equals(roleFromUserType)) {
                return "redirect:/admin/dashboard";
            }
            if ("ROLE_DOCTOR".equals(authority.getAuthority()) || "DOCTOR".equals(roleFromUserType)) {
                return "redirect:/doctor/dashboard";
            }
            if ("ROLE_RECEPTIONIST".equals(authority.getAuthority()) || "RECEPTIONIST".equals(roleFromUserType)) {
                return "redirect:/receptionist/dashboard";
            }
        }

        return "redirect:/patient/dashboard";
    }
}
