package com.hospital.smart_hospital.patterns.observer;

/**
 * Observer Pattern - Used for appointment notifications
 */
public interface AppointmentObserver {
    void updateAppointment(String appointmentId, String status);
}
