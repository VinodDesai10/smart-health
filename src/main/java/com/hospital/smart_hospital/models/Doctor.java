package com.hospital.smart_hospital.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "doctors")
public class Doctor {
    @Id
    private String id;
    private String userId;
    private String firstName;
    private String lastName;
    private String specialization;
    private String licenseNumber;
    private Double consultationFee;
    private String availability;
    private String qualifications;
    private String experience;
    private LocalDateTime joinDate = LocalDateTime.now();
}
