package com.hospital.smart_hospital.controllers;

import com.hospital.smart_hospital.models.Doctor;
import com.hospital.smart_hospital.models.Schedule;
import com.hospital.smart_hospital.models.User;
import com.hospital.smart_hospital.services.DoctorService;
import com.hospital.smart_hospital.services.ScheduleService;
import com.hospital.smart_hospital.services.AppointmentService;
import com.hospital.smart_hospital.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequestMapping("/doctors")
public class DoctorController {
    @Autowired
    private DoctorService doctorService;

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/all")
    public String listAllDoctors(Model model) {
        List<Doctor> doctors = doctorService.getAllDoctors();

        Map<String, List<Schedule>> availableSchedulesByDoctor = new LinkedHashMap<>();
        for (Doctor doctor : doctors) {
            List<Schedule> availableSlots = scheduleService.getDoctorSchedule(doctor.getId()).stream()
                    .filter(Schedule::isAvailable)
                    .sorted(Comparator
                            .comparing(Schedule::getScheduleDate, Comparator.nullsLast(String::compareTo))
                            .thenComparing(Schedule::getStartTime, Comparator.nullsLast(String::compareTo)))
                    .limit(5)
                    .collect(Collectors.toList());
            availableSchedulesByDoctor.put(doctor.getId(), availableSlots);
        }

        model.addAttribute("doctors", doctors);
        model.addAttribute("availableSchedulesByDoctor", availableSchedulesByDoctor);
        return "doctors/list";
    }

    @GetMapping("/{id}")
    public String viewDoctor(@PathVariable String id, Model model) {
        Doctor doctor = doctorService.getDoctorById(id).orElse(null);
        List<Schedule> schedules = scheduleService.getDoctorSchedule(id);
        model.addAttribute("doctor", doctor);
        model.addAttribute("schedules", schedules);
        return "doctors/view";
    }

    @GetMapping("/schedule/{doctorId}")
    public String viewDoctorSchedule(@PathVariable String doctorId, Model model) {
        List<Schedule> schedules = scheduleService.getDoctorSchedule(doctorId);
        model.addAttribute("schedules", schedules);
        model.addAttribute("doctorId", doctorId);
        return "doctors/schedule";
    }

    @PostMapping("/schedule/create")
    public String createSchedule(@ModelAttribute Schedule schedule, Model model) {
        try {
            scheduleService.createSchedule(schedule);
            model.addAttribute("message", "Schedule created successfully!");
            return "redirect:/doctors/schedule/" + schedule.getDoctorId();
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    @GetMapping("/specialty/{specialty}")
    public String listDoctorsBySpecialty(@PathVariable String specialty, Model model) {
        List<Doctor> doctors = doctorService.getDoctorsBySpecialization(specialty);
        model.addAttribute("doctors", doctors);
        model.addAttribute("specialty", specialty);
        return "doctors/by-specialty";
    }

    @GetMapping("/appointments/{doctorId}")
    public String viewDoctorAppointments(@PathVariable String doctorId, Model model) {
        List<com.hospital.smart_hospital.models.Appointment> appointments =
                appointmentService.getAppointmentsByDoctorId(doctorId);
        model.addAttribute("appointments", appointments);
        model.addAttribute("doctorId", doctorId);
        return "doctors/appointments";
    }

    @GetMapping("/schedule")
    public String manageOwnSchedule(Authentication authentication,
                                    @RequestParam(required = false) String editId,
                                    Model model) {
        Doctor doctor = getLoggedInDoctor(authentication);
        List<Schedule> schedules = scheduleService.getDoctorSchedule(doctor.getId());

        Schedule scheduleForm = new Schedule();
        scheduleForm.setDoctorId(doctor.getId());
        scheduleForm.setAvailable(true);

        if (editId != null && !editId.isBlank()) {
            Schedule editSchedule = scheduleService.getScheduleById(editId).orElse(null);
            if (editSchedule != null && doctor.getId().equals(editSchedule.getDoctorId())) {
                scheduleForm = editSchedule;
            }
        }

        model.addAttribute("doctor", doctor);
        model.addAttribute("schedules", schedules);
        model.addAttribute("scheduleForm", scheduleForm);
        return "doctor/schedule";
    }

    @PostMapping("/schedule")
    public String saveOwnSchedule(Authentication authentication,
                                  @ModelAttribute Schedule schedule,
                                  Model model) {
        try {
            Doctor doctor = getLoggedInDoctor(authentication);
            schedule.setDoctorId(doctor.getId());

            if (schedule.getId() == null || schedule.getId().isBlank()) {
                scheduleService.createSchedule(schedule);
            } else {
                Schedule existingSchedule = scheduleService.getScheduleById(schedule.getId())
                        .orElseThrow(() -> new IllegalStateException("Schedule not found"));
                if (!doctor.getId().equals(existingSchedule.getDoctorId())) {
                    throw new IllegalStateException("You can only edit your own schedule");
                }
                scheduleService.updateSchedule(schedule);
            }

            return "redirect:/doctor/schedule";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return manageOwnSchedule(authentication, null, model);
        }
    }

    @PostMapping("/schedule/{scheduleId}/delete")
    public String deleteOwnSchedule(Authentication authentication,
                                    @PathVariable String scheduleId,
                                    Model model) {
        try {
            Doctor doctor = getLoggedInDoctor(authentication);
            Schedule schedule = scheduleService.getScheduleById(scheduleId)
                    .orElseThrow(() -> new IllegalStateException("Schedule not found"));

            if (!doctor.getId().equals(schedule.getDoctorId())) {
                throw new IllegalStateException("You can only delete your own schedule");
            }

            scheduleService.deleteSchedule(scheduleId);
            return "redirect:/doctor/schedule";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return manageOwnSchedule(authentication, null, model);
        }
    }

    @PostMapping("/schedule/{scheduleId}/toggle")
    public String toggleOwnScheduleAvailability(Authentication authentication,
                                               @PathVariable String scheduleId,
                                               Model model) {
        try {
            Doctor doctor = getLoggedInDoctor(authentication);
            Schedule schedule = scheduleService.getScheduleById(scheduleId)
                    .orElseThrow(() -> new IllegalStateException("Schedule not found"));

            if (!doctor.getId().equals(schedule.getDoctorId())) {
                throw new IllegalStateException("You can only update your own schedule");
            }

            schedule.setAvailable(!schedule.isAvailable());
            scheduleService.updateSchedule(schedule);
            return "redirect:/doctor/schedule";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return manageOwnSchedule(authentication, null, model);
        }
    }

    private Doctor getLoggedInDoctor(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("You must be logged in as a doctor");
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        return doctorService.getDoctorByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException("Doctor profile not found for logged-in user"));
    }
}
