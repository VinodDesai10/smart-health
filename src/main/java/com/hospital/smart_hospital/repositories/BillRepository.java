package com.hospital.smart_hospital.repositories;

import com.hospital.smart_hospital.models.Bill;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillRepository extends MongoRepository<Bill, String> {
    List<Bill> findByPatientId(String patientId);
    List<Bill> findByPaymentStatus(String paymentStatus);
    Optional<Bill> findByAppointmentId(String appointmentId);
    boolean existsByAppointmentId(String appointmentId);
}
