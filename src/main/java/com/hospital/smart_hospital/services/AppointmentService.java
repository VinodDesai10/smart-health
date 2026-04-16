package com.hospital.smart_hospital.services;

import com.hospital.smart_hospital.models.Appointment;
import com.hospital.smart_hospital.models.Schedule;
import com.hospital.smart_hospital.repositories.AppointmentRepository;
import com.hospital.smart_hospital.services.ScheduleService;
import com.hospital.smart_hospital.patterns.observer.AppointmentObserver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class AppointmentService {
    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private ScheduleService scheduleService;

    private List<AppointmentObserver> observers = new ArrayList<>();

    public void addObserver(AppointmentObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(AppointmentObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(String appointmentId, String status) {
        for (AppointmentObserver observer : observers) {
            observer.updateAppointment(appointmentId, status);
        }
    }

    public Appointment bookAppointment(Appointment appointment) {
        log.info("Booking appointment for patient {} with doctor {}",
                 appointment.getPatientId(), appointment.getDoctorId());

        int durationMinutes = getValidatedDuration(appointment);
        validateDoctorAvailability(appointment);

        ensureNoTimeWindowOverlap(appointment, durationMinutes);

        appointment.setStatus("PENDING");
        Appointment savedAppointment = appointmentRepository.save(appointment);
        notifyObservers(savedAppointment.getId(), "PENDING");
        return savedAppointment;
    }

    private int getValidatedDuration(Appointment appointment) {
        int duration = appointment.getDurationMinutes() == null ? 30 : appointment.getDurationMinutes();
        if (duration <= 0) {
            throw new IllegalStateException("Appointment duration must be greater than 0 minutes");
        }
        appointment.setDurationMinutes(duration);
        return duration;
    }

    private void ensureNoTimeWindowOverlap(Appointment appointment, int durationMinutes) {
        LocalTime newStart;
        try {
            newStart = LocalTime.parse(appointment.getAppointmentTime());
        } catch (DateTimeParseException ex) {
            throw new IllegalStateException("Invalid appointment time format");
        }
        LocalTime newEnd = newStart.plusMinutes(durationMinutes);

        List<Appointment> sameDayAppointments = appointmentRepository.findByDoctorIdAndAppointmentDate(
                appointment.getDoctorId(),
                appointment.getAppointmentDate());

        boolean overlapExists = sameDayAppointments.stream()
                .filter(existing -> existing.getStatus() == null
                        || (!"CANCELLED".equalsIgnoreCase(existing.getStatus())
                        && !"REJECTED".equalsIgnoreCase(existing.getStatus())))
                .anyMatch(existing -> {
                    try {
                        LocalTime existingStart = LocalTime.parse(existing.getAppointmentTime());
                        int existingDuration = existing.getDurationMinutes() == null ? 30 : existing.getDurationMinutes();
                        LocalTime existingEnd = existingStart.plusMinutes(existingDuration);
                        return newStart.isBefore(existingEnd) && existingStart.isBefore(newEnd);
                    } catch (DateTimeParseException ex) {
                        return false;
                    }
                });

        if (overlapExists) {
            throw new IllegalStateException("Doctor already has an appointment in the selected time window");
        }
    }

    private void validateDoctorAvailability(Appointment appointment) {
        if (appointment.getDoctorId() == null || appointment.getDoctorId().isBlank()) {
            throw new IllegalStateException("Doctor is required");
        }
        if (appointment.getAppointmentDate() == null || appointment.getAppointmentDate().isBlank()) {
            throw new IllegalStateException("Appointment date is required");
        }
        if (appointment.getAppointmentTime() == null || appointment.getAppointmentTime().isBlank()) {
            throw new IllegalStateException("Appointment time is required");
        }

        LocalDate appointmentDate;
        LocalTime appointmentTime;
        try {
            appointmentDate = LocalDate.parse(appointment.getAppointmentDate());
            appointmentTime = LocalTime.parse(appointment.getAppointmentTime());
        } catch (DateTimeParseException ex) {
            throw new IllegalStateException("Invalid appointment date or time format");
        }

        List<Schedule> schedules = scheduleService.getDoctorSchedule(appointment.getDoctorId());

        boolean matchesSchedule = schedules.stream().anyMatch(schedule -> {
            if (!schedule.isAvailable()) {
                return false;
            }

            if (schedule.getScheduleDate() == null || !schedule.getScheduleDate().trim().equals(appointment.getAppointmentDate())) {
                return false;
            }

            try {
                LocalTime startTime = LocalTime.parse(schedule.getStartTime());
                LocalTime endTime = LocalTime.parse(schedule.getEndTime());
                int duration = appointment.getDurationMinutes() == null ? 30 : appointment.getDurationMinutes();
                LocalTime appointmentEnd = appointmentTime.plusMinutes(duration);
                return !appointmentTime.isBefore(startTime) && !appointmentEnd.isAfter(endTime);
            } catch (DateTimeParseException ex) {
                return false;
            }
        });

        if (!matchesSchedule) {
            throw new IllegalStateException("Doctor is not available at the selected date and time");
        }
    }

    public Optional<Appointment> getAppointmentById(String id) {
        return appointmentRepository.findById(id);
    }

    public List<Appointment> getAppointmentsByPatientId(String patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    public List<Appointment> getAppointmentsByDoctorId(String doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    public Appointment confirmAppointment(String appointmentId) {
        Optional<Appointment> appointment = appointmentRepository.findById(appointmentId);
        if (appointment.isPresent()) {
            Appointment apt = appointment.get();
            apt.setStatus("CONFIRMED");
            log.info("Appointment {} confirmed", appointmentId);
            Appointment updated = appointmentRepository.save(apt);
            notifyObservers(appointmentId, "CONFIRMED");
            return updated;
        }
        throw new RuntimeException("Appointment not found");
    }

    public Appointment cancelAppointment(String appointmentId) {
        Optional<Appointment> appointment = appointmentRepository.findById(appointmentId);
        if (appointment.isPresent()) {
            Appointment apt = appointment.get();
            apt.setStatus("CANCELLED");
            log.info("Appointment {} cancelled", appointmentId);
            Appointment updated = appointmentRepository.save(apt);
            notifyObservers(appointmentId, "CANCELLED");
            return updated;
        }
        throw new RuntimeException("Appointment not found");
    }

    public Appointment rejectAppointment(String appointmentId) {
        Optional<Appointment> appointment = appointmentRepository.findById(appointmentId);
        if (appointment.isPresent()) {
            Appointment apt = appointment.get();
            apt.setStatus("REJECTED");
            log.info("Appointment {} rejected", appointmentId);
            Appointment updated = appointmentRepository.save(apt);
            notifyObservers(appointmentId, "REJECTED");
            return updated;
        }
        throw new RuntimeException("Appointment not found");
    }

    public Appointment completeAppointment(String appointmentId) {
        Optional<Appointment> appointment = appointmentRepository.findById(appointmentId);
        if (appointment.isPresent()) {
            Appointment apt = appointment.get();
            if (!"CONFIRMED".equalsIgnoreCase(apt.getStatus())) {
                throw new IllegalStateException("Only confirmed appointments can be marked as completed");
            }
            apt.setStatus("COMPLETED");
            log.info("Appointment {} completed", appointmentId);
            Appointment updated = appointmentRepository.save(apt);
            notifyObservers(appointmentId, "COMPLETED");
            return updated;
        }
        throw new RuntimeException("Appointment not found");
    }

    public Appointment rescheduleAppointment(String appointmentId,
                                            String newDate, String newTime) {
        Optional<Appointment> appointment = appointmentRepository.findById(appointmentId);
        if (appointment.isPresent()) {
            Appointment apt = appointment.get();
            apt.setAppointmentDate(newDate);
            apt.setAppointmentTime(newTime);
            apt.setStatus("RESCHEDULED");
            log.info("Appointment {} rescheduled to {} {}", appointmentId, newDate, newTime);
            Appointment updated = appointmentRepository.save(apt);
            notifyObservers(appointmentId, "RESCHEDULED");
            return updated;
        }
        throw new RuntimeException("Appointment not found");
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public List<Appointment> getPendingAppointments() {
        return appointmentRepository.findByStatus("PENDING");
    }
}
