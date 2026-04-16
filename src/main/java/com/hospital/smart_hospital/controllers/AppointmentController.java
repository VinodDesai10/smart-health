package com.hospital.smart_hospital.controllers;

import com.hospital.smart_hospital.models.Appointment;
import com.hospital.smart_hospital.models.Bill;
import com.hospital.smart_hospital.models.Doctor;
import com.hospital.smart_hospital.models.Patient;
import com.hospital.smart_hospital.models.User;
import com.hospital.smart_hospital.services.AppointmentService;
import com.hospital.smart_hospital.services.BillingService;
import com.hospital.smart_hospital.services.DoctorService;
import com.hospital.smart_hospital.services.ScheduleService;
import com.hospital.smart_hospital.services.PatientService;
import com.hospital.smart_hospital.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/appointments")
public class AppointmentController {
    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BillingService billingService;

    @GetMapping("/book")
    public String showBookingPage(Authentication authentication, Model model) {
        model.addAttribute("appointment", new Appointment());
        populateBookingModel(authentication, model, null);

        return "appointments/book";
    }

    @PostMapping("/book")
    public String bookAppointment(Authentication authentication,
                                  @ModelAttribute Appointment appointment,
                                  Model model) {
        try {
            if (hasRole(authentication, "ROLE_PATIENT") && authentication != null && authentication.getName() != null) {
                User user = userRepository.findByUsername(authentication.getName()).orElse(null);
                if (user != null) {
                    Patient patient = patientService.getPatientByUserId(user.getId())
                            .orElseThrow(() -> new IllegalStateException("Patient profile not found for logged-in user"));
                    appointment.setPatientId(patient.getId());
                    model.addAttribute("currentUsername", user.getUsername());
                }
            }

            if (hasRole(authentication, "ROLE_RECEPTIONIST")) {
                if (appointment.getPatientId() == null || appointment.getPatientId().isBlank()) {
                    throw new IllegalStateException("Please select a patient from the list");
                }
                patientService.getPatientById(appointment.getPatientId())
                        .orElseThrow(() -> new IllegalStateException("Selected patient was not found"));
            }

            log.info("Booking appointment for patient: {}", appointment.getPatientId());
            Appointment savedAppointment = appointmentService.bookAppointment(appointment);
            model.addAttribute("message", "Appointment booked successfully!");
            model.addAttribute("appointmentId", savedAppointment.getId());
            return "appointments/booked";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            populateBookingModel(authentication, model, appointment);
            return "appointments/book";
        }
    }

    @GetMapping("/list")
    public String listAppointments(Authentication authentication,
                                  @RequestParam(required = false) String patientId,
                                  Model model) {
        List<Appointment> appointments;
        boolean isDoctor = hasRole(authentication, "ROLE_DOCTOR");
        boolean isReceptionist = hasRole(authentication, "ROLE_RECEPTIONIST");

        if (isDoctor) {
            Doctor doctor = getLoggedInDoctor(authentication);
            appointments = appointmentService.getAppointmentsByDoctorId(doctor.getId());
        } else if (hasRole(authentication, "ROLE_PATIENT")) {
            Patient patient = getLoggedInPatient(authentication);
            appointments = appointmentService.getAppointmentsByPatientId(patient.getId());
        } else if (patientId != null) {
            appointments = appointmentService.getAppointmentsByPatientId(patientId);
        } else {
            appointments = appointmentService.getAllAppointments();
        }

        Map<String, String> doctorNames = new HashMap<>();
        Map<String, String> patientNames = new HashMap<>();
        Map<String, Boolean> billsByAppointment = new HashMap<>();
        for (Appointment appointment : appointments) {
            String doctorId = appointment.getDoctorId();
            if (doctorId != null && !doctorId.isBlank() && !doctorNames.containsKey(doctorId)) {
                doctorNames.put(doctorId, formatDoctorName(doctorId));
            }

            String appointmentPatientId = appointment.getPatientId();
            if (appointmentPatientId != null && !appointmentPatientId.isBlank() && !patientNames.containsKey(appointmentPatientId)) {
                patientNames.put(appointmentPatientId, formatPatientName(appointmentPatientId));
            }

            Bill bill = billingService.getBillByAppointmentId(appointment.getId()).orElse(null);
            billsByAppointment.put(appointment.getId(), bill != null);
        }

        model.addAttribute("isDoctor", isDoctor);
        model.addAttribute("isReceptionist", isReceptionist);
        model.addAttribute("appointments", appointments);
        model.addAttribute("doctorNames", doctorNames);
        model.addAttribute("patientNames", patientNames);
        model.addAttribute("billsByAppointment", billsByAppointment);
        return "appointments/list";
    }

    @PostMapping("/doctor/confirm/{id}")
    public String confirmAppointment(Authentication authentication,
                                     @PathVariable String id,
                                     Model model) {
        try {
            Doctor doctor = getLoggedInDoctor(authentication);
            Appointment appointment = appointmentService.getAppointmentById(id)
                    .orElseThrow(() -> new IllegalStateException("Appointment not found"));
            if (!doctor.getId().equals(appointment.getDoctorId())) {
                throw new IllegalStateException("You can only confirm your own appointments");
            }

            appointmentService.confirmAppointment(id);
            return "redirect:/appointments/list";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    @PostMapping("/doctor/reject/{id}")
    public String rejectAppointment(Authentication authentication,
                                    @PathVariable String id,
                                    Model model) {
        try {
            Doctor doctor = getLoggedInDoctor(authentication);
            Appointment appointment = appointmentService.getAppointmentById(id)
                    .orElseThrow(() -> new IllegalStateException("Appointment not found"));
            if (!doctor.getId().equals(appointment.getDoctorId())) {
                throw new IllegalStateException("You can only reject your own appointments");
            }

            appointmentService.rejectAppointment(id);
            return "redirect:/appointments/list";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    @PostMapping("/receptionist/complete/{id}")
    public String completeAppointmentForBilling(Authentication authentication,
                                                @PathVariable String id,
                                                RedirectAttributes redirectAttributes) {
        if (!hasRole(authentication, "ROLE_RECEPTIONIST")) {
            redirectAttributes.addFlashAttribute("error", "Only receptionist can complete appointments");
            return "redirect:/appointments/list";
        }

        try {
            appointmentService.completeAppointment(id);
            redirectAttributes.addFlashAttribute("message", "Appointment marked as completed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/appointments/list";
    }

    @GetMapping("/cancel/{id}")
    public String cancelAppointment(@PathVariable String id, Model model) {
        try {
            appointmentService.cancelAppointment(id);
            model.addAttribute("message", "Appointment cancelled!");
            return "redirect:/appointments/list";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    @GetMapping("/reschedule/{id}")
    public String showRescheduleForm(@PathVariable String id, Model model) {
        Appointment appointment = appointmentService.getAppointmentById(id).orElse(null);
        model.addAttribute("appointment", appointment);
        return "appointments/reschedule";
    }

    @PostMapping("/reschedule/{id}")
    public String rescheduleAppointment(@PathVariable String id,
                                       @RequestParam String newDate,
                                       @RequestParam String newTime,
                                       Model model) {
        try {
            appointmentService.rescheduleAppointment(id, newDate, newTime);
            model.addAttribute("message", "Appointment rescheduled successfully!");
            return "redirect:/appointments/list";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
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

    private Doctor getLoggedInDoctor(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("You must be logged in as doctor");
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        return doctorService.getDoctorByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException("Doctor profile not found"));
    }

    private Patient getLoggedInPatient(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("You must be logged in as patient");
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        return patientService.getPatientByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException("Patient profile not found"));
    }

    private void populateBookingModel(Authentication authentication, Model model, Appointment appointment) {
        model.addAttribute("doctors", doctorService.getAllDoctors());
        boolean isReceptionist = hasRole(authentication, "ROLE_RECEPTIONIST");
        model.addAttribute("isReceptionist", isReceptionist);

        if (isReceptionist) {
            model.addAttribute("patients", patientService.getAllPatients());
            if (appointment != null && appointment.getPatientId() != null && !appointment.getPatientId().isBlank()) {
                patientService.getPatientById(appointment.getPatientId()).ifPresent(patient ->
                        model.addAttribute("selectedPatientDisplay",
                                patient.getFirstName() + " " + patient.getLastName()));
            }
            return;
        }

        if (authentication != null && authentication.getName() != null) {
            User user = userRepository.findByUsername(authentication.getName()).orElse(null);
            if (user != null) {
                Patient patient = patientService.getPatientByUserId(user.getId()).orElse(null);
                model.addAttribute("currentUsername", user.getUsername());
                model.addAttribute("patientId", patient != null ? patient.getId() : "");
            }
        }
    }

    private String formatDoctorName(String doctorId) {
        return doctorService.getDoctorById(doctorId)
                .map(doctor -> doctor.getFirstName() + " " + doctor.getLastName())
                .orElse(doctorId);
    }

    private String formatPatientName(String patientId) {
        return patientService.getPatientById(patientId)
                .map(patient -> patient.getFirstName() + " " + patient.getLastName())
                .orElse(patientId);
    }
}
