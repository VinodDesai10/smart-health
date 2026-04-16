package com.hospital.smart_hospital.patterns.observer;

import lombok.extern.slf4j.Slf4j;

/**
 * Concrete Observer: Notifies Doctor about appointment updates
 */
@Slf4j
public class DoctorNotificationObserver implements AppointmentObserver {
    @Override
    public void updateAppointment(String appointmentId, String status) {
        log.info("Doctor Notification: Appointment {} status updated to {}", appointmentId, status);
        // In real scenario, send email/SMS to doctor
    }
}
