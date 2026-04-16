package com.hospital.smart_hospital.services;

import com.hospital.smart_hospital.models.MedicalRecord;
import com.hospital.smart_hospital.repositories.MedicalRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class MedicalRecordService {
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    public MedicalRecord createMedicalRecord(MedicalRecord record) {
        log.info("Creating medical record for patient {}", record.getPatientId());
        return medicalRecordRepository.save(record);
    }

    public Optional<MedicalRecord> getMedicalRecordById(String id) {
        return medicalRecordRepository.findById(id);
    }

    public List<MedicalRecord> getPatientMedicalHistory(String patientId) {
        return medicalRecordRepository.findByPatientId(patientId);
    }

    public List<MedicalRecord> getDoctorRecords(String doctorId) {
        return medicalRecordRepository.findByDoctorId(doctorId);
    }

    public MedicalRecord updateMedicalRecord(MedicalRecord record) {
        log.info("Updating medical record {}", record.getId());
        return medicalRecordRepository.save(record);
    }

    public void deleteMedicalRecord(String id) {
        medicalRecordRepository.deleteById(id);
    }
}
