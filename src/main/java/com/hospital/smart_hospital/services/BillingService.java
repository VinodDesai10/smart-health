package com.hospital.smart_hospital.services;

import com.hospital.smart_hospital.models.Appointment;
import com.hospital.smart_hospital.models.Bill;
import com.hospital.smart_hospital.models.Doctor;
import com.hospital.smart_hospital.repositories.BillRepository;
import com.hospital.smart_hospital.patterns.strategy.BillingStrategy;
import com.hospital.smart_hospital.patterns.strategy.StandardBillingStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class BillingService {
    @Autowired
    private BillRepository billRepository;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private DoctorService doctorService;

    private BillingStrategy billingStrategy = new StandardBillingStrategy();

    public void setBillingStrategy(BillingStrategy strategy) {
        this.billingStrategy = strategy;
        log.info("Billing strategy changed to: {}", strategy.getClass().getSimpleName());
    }

    public Bill generateBill(String patientId, String appointmentId,
                           double consultationCharge, double treatmentCharge) {
        if (consultationCharge < 0 || treatmentCharge < 0) {
            throw new IllegalStateException("Charges cannot be negative");
        }

        double totalAmount = billingStrategy.calculateBill(consultationCharge, treatmentCharge);

        Bill bill = new Bill();
        bill.setPatientId(patientId);
        bill.setAppointmentId(appointmentId);
        bill.setConsultationCharge(consultationCharge);
        bill.setTreatmentCharge(treatmentCharge);
        bill.setTotalAmount(totalAmount);
        bill.setPaymentStatus("PENDING");
        bill.setDueDate(LocalDateTime.now().plusDays(30));

        log.info("Generating bill for patient {} - Amount: {}", patientId, totalAmount);
        return billRepository.save(bill);
    }

    public Bill generateBillForCompletedAppointment(String appointmentId, double treatmentCharge) {
        Appointment appointment = appointmentService.getAppointmentById(appointmentId)
                .orElseThrow(() -> new IllegalStateException("Appointment not found"));

        if (!"COMPLETED".equalsIgnoreCase(appointment.getStatus())) {
            throw new IllegalStateException("Bill can only be generated for completed appointments");
        }

        if (billRepository.existsByAppointmentId(appointmentId)) {
            throw new IllegalStateException("Bill is already generated for this appointment");
        }

        Doctor doctor = doctorService.getDoctorById(appointment.getDoctorId())
                .orElseThrow(() -> new IllegalStateException("Doctor not found for appointment"));

        double consultationCharge = doctor.getConsultationFee() == null ? 0 : doctor.getConsultationFee();
        return generateBill(appointment.getPatientId(), appointmentId, consultationCharge, treatmentCharge);
    }

    public Optional<Bill> getBillById(String id) {
        return billRepository.findById(id);
    }

    public List<Bill> getPatientBills(String patientId) {
        return billRepository.findByPatientId(patientId);
    }

    public Optional<Bill> getBillByAppointmentId(String appointmentId) {
        return billRepository.findByAppointmentId(appointmentId);
    }

    public boolean hasBillForAppointment(String appointmentId) {
        return billRepository.existsByAppointmentId(appointmentId);
    }

    public Bill processPayment(String billId, String paymentMethod) {
        Optional<Bill> billOptional = billRepository.findById(billId);
        if (billOptional.isPresent()) {
            Bill bill = billOptional.get();
            bill.setPaymentStatus("PAID");
            bill.setPaymentMethod(paymentMethod);
            log.info("Payment processed for bill {} - Method: {}", billId, paymentMethod);
            return billRepository.save(bill);
        }
        throw new RuntimeException("Bill not found");
    }

    public List<Bill> getPendingBills() {
        return billRepository.findByPaymentStatus("PENDING");
    }

    public List<Bill> getAllBills() {
        return billRepository.findAll();
    }
}
