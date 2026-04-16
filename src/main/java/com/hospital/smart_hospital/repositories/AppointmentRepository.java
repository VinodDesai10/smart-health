package com.hospital.smart_hospital.repositories;

import com.hospital.smart_hospital.models.Appointment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AppointmentRepository extends MongoRepository<Appointment, String> {
    List<Appointment> findByPatientId(String patientId);
    List<Appointment> findByDoctorId(String doctorId);
    List<Appointment> findByDoctorIdAndAppointmentDate(String doctorId, String appointmentDate);
    List<Appointment> findByStatus(String status);
    List<Appointment> findByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatus(String doctorId,
                                                                                String appointmentDate,
                                                                                String appointmentTime,
                                                                                String status);
}
