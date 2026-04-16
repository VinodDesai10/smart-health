package com.hospital.smart_hospital.controllers;

import com.hospital.smart_hospital.models.Doctor;
import com.hospital.smart_hospital.models.MedicalRecord;
import com.hospital.smart_hospital.models.Patient;
import com.hospital.smart_hospital.models.User;
import com.hospital.smart_hospital.repositories.UserRepository;
import com.hospital.smart_hospital.services.DoctorService;
import com.hospital.smart_hospital.services.MedicalRecordService;
import com.hospital.smart_hospital.services.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/medical-records")
public class MedicalRecordController {
    @Autowired
    private MedicalRecordService medicalRecordService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/create")
    public String showCreateForm(Authentication authentication, Model model) {
        try {
            Doctor doctor = getLoggedInDoctor(authentication);
            populateCreateFormModel(model, doctor, new MedicalRecord());
            return "medical-records/create";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    @PostMapping("/create")
    public String createMedicalRecord(Authentication authentication,
                                     @ModelAttribute MedicalRecord record,
                                     Model model) {
        try {
            Doctor doctor = getLoggedInDoctor(authentication);
            if (record.getPatientId() == null || record.getPatientId().isBlank()) {
                throw new IllegalStateException("Please select a patient from the list");
            }

            patientService.getPatientById(record.getPatientId())
                    .orElseThrow(() -> new IllegalStateException("Selected patient was not found"));

            record.setDoctorId(doctor.getId());
            log.info("Creating medical record for patient: {}", record.getPatientId());
            MedicalRecord savedRecord = medicalRecordService.createMedicalRecord(record);
            model.addAttribute("message", "Medical record created successfully!");
            model.addAttribute("recordId", savedRecord.getId());
            return "medical-records/created";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            Doctor doctor = null;
            try {
                doctor = getLoggedInDoctor(authentication);
            } catch (Exception ignored) {
                // keep original error handling below
            }
            if (doctor != null) {
                populateCreateFormModel(model, doctor, record);
            }
            return "medical-records/create";
        }
    }

    @GetMapping("/patient/{patientId}")
    public String viewPatientHistory(@PathVariable String patientId, Model model) {
        List<MedicalRecord> records = medicalRecordService.getPatientMedicalHistory(patientId);
        Map<String, String> doctorNames = new HashMap<>();
        for (MedicalRecord record : records) {
            String doctorId = record.getDoctorId();
            if (doctorId != null && !doctorId.isBlank() && !doctorNames.containsKey(doctorId)) {
                doctorNames.put(doctorId, getDoctorName(doctorId));
            }
        }
        model.addAttribute("records", records);
        model.addAttribute("doctorNames", doctorNames);
        model.addAttribute("patientId", patientId);
        model.addAttribute("patientName", getPatientName(patientId));
        return "medical-records/patient-history";
    }

    @GetMapping("/patient/my")
    public String viewMyMedicalHistory(Authentication authentication, Model model) {
        try {
            Patient patient = getLoggedInPatient(authentication);
            return viewPatientHistory(patient.getId(), model);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    @GetMapping("/doctor/{doctorId}")
    public String viewDoctorRecords(@PathVariable String doctorId, Model model) {
        List<MedicalRecord> records = medicalRecordService.getDoctorRecords(doctorId);
        model.addAttribute("records", records);
        model.addAttribute("doctorId", doctorId);
        model.addAttribute("doctorName", getDoctorName(doctorId));
        return "medical-records/doctor-records";
    }

    @GetMapping("/doctor/my")
    public String viewMyDoctorRecords(Authentication authentication, Model model) {
        try {
            Doctor doctor = getLoggedInDoctor(authentication);
            return viewDoctorRecords(doctor.getId(), model);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    @GetMapping("/{id}")
    public String viewRecord(Authentication authentication, @PathVariable String id, Model model) {
        MedicalRecord record = medicalRecordService.getMedicalRecordById(id).orElse(null);
        if (record == null) {
            model.addAttribute("error", "Medical record not found");
            return "error";
        }

        boolean isPatientViewer = hasRole(authentication, "ROLE_PATIENT");
        boolean isDoctorViewer = hasRole(authentication, "ROLE_DOCTOR");

        if (isPatientViewer) {
            Patient patient = getLoggedInPatient(authentication);
            if (!patient.getId().equals(record.getPatientId())) {
                model.addAttribute("error", "You can only view your own medical records");
                return "error";
            }
        }

        model.addAttribute("patientName", getPatientName(record.getPatientId()));
        model.addAttribute("doctorName", getDoctorName(record.getDoctorId()));
        model.addAttribute("canEdit", isDoctorViewer);
        model.addAttribute("isPatientViewer", isPatientViewer);
        model.addAttribute("isDoctorViewer", isDoctorViewer);
        model.addAttribute("record", record);
        return "medical-records/view";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(Authentication authentication, @PathVariable String id, Model model) {
        try {
            getLoggedInDoctor(authentication);
            MedicalRecord record = medicalRecordService.getMedicalRecordById(id).orElse(null);
            model.addAttribute("medicalRecord", record);
            return "medical-records/edit";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateMedicalRecord(Authentication authentication,
                                     @PathVariable String id,
                                     @ModelAttribute MedicalRecord record,
                                     Model model) {
        try {
            Doctor doctor = getLoggedInDoctor(authentication);
            MedicalRecord existingRecord = medicalRecordService.getMedicalRecordById(id)
                    .orElseThrow(() -> new IllegalStateException("Medical record not found"));
            record.setId(id);
            record.setDoctorId(doctor.getId());
            record.setRecordDate(existingRecord.getRecordDate());
            medicalRecordService.updateMedicalRecord(record);
            model.addAttribute("message", "Medical record updated successfully!");
            return "redirect:/medical-records/" + id;
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "medical-records/edit";
        }
    }

    private Doctor getLoggedInDoctor(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("You must be logged in as a doctor");
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        return doctorService.getDoctorByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException("Doctor profile not found"));
    }

    private Patient getLoggedInPatient(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("You must be logged in as a patient");
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        return patientService.getPatientByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException("Patient profile not found"));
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

    private String getDoctorName(String doctorId) {
        return doctorService.getDoctorById(doctorId)
                .map(doctor -> doctor.getFirstName() + " " + doctor.getLastName())
                .orElse(doctorId);
    }

    private String getPatientName(String patientId) {
        return patientService.getPatientById(patientId)
                .map(patient -> patient.getFirstName() + " " + patient.getLastName())
                .orElse(patientId);
    }

    private void populateCreateFormModel(Model model, Doctor doctor, MedicalRecord medicalRecord) {
        model.addAttribute("medicalRecord", medicalRecord);
        model.addAttribute("doctor", doctor);
        model.addAttribute("patients", patientService.getAllPatients());
        if (medicalRecord != null && medicalRecord.getPatientId() != null && !medicalRecord.getPatientId().isBlank()) {
            model.addAttribute("selectedPatientDisplay", getPatientName(medicalRecord.getPatientId()));
        }
    }
}
