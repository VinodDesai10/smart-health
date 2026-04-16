package com.hospital.smart_hospital.controllers;

import com.hospital.smart_hospital.models.Doctor;
import com.hospital.smart_hospital.models.Schedule;
import com.hospital.smart_hospital.models.User;
import com.hospital.smart_hospital.repositories.UserRepository;
import com.hospital.smart_hospital.services.DoctorService;
import com.hospital.smart_hospital.services.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/doctor")
public class DoctorScheduleController {

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private UserRepository userRepository;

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

            // Normalize blank IDs so MongoDB generates a proper ID.
            if (schedule.getId() != null && schedule.getId().isBlank()) {
                schedule.setId(null);
            }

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

    @PostMapping("/schedule/delete")
    public String deleteOwnScheduleSafe(Authentication authentication,
                                        @RequestParam(required = false) String scheduleId,
                                        @RequestParam(required = false) String scheduleDate,
                                        @RequestParam(required = false) String startTime,
                                        @RequestParam(required = false) String endTime,
                                        Model model) {
        try {
            Doctor doctor = getLoggedInDoctor(authentication);

            String resolvedId = scheduleId;
            if (resolvedId == null || resolvedId.isBlank()) {
                List<Schedule> schedules = scheduleService.getDoctorSchedule(doctor.getId());
                Schedule match = schedules.stream()
                        .filter(s -> safeEquals(s.getScheduleDate(), scheduleDate)
                                && safeEquals(s.getStartTime(), startTime)
                                && safeEquals(s.getEndTime(), endTime))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("Schedule not found"));
                resolvedId = match.getId();
            }

            if (resolvedId == null || resolvedId.isBlank()) {
                throw new IllegalStateException("Unable to resolve schedule id for deletion");
            }

            Schedule schedule = scheduleService.getScheduleById(resolvedId)
                    .orElseThrow(() -> new IllegalStateException("Schedule not found"));

            if (!doctor.getId().equals(schedule.getDoctorId())) {
                throw new IllegalStateException("You can only delete your own schedule");
            }

            scheduleService.deleteSchedule(resolvedId);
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

    private boolean safeEquals(String left, String right) {
        return left == null ? right == null : left.equals(right);
    }
}
