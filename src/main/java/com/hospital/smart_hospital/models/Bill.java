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
@Document(collection = "bills")
public class Bill {
    @Id
    private String id;
    private String patientId;
    private String appointmentId;
    private double consultationCharge;
    private double treatmentCharge;
    private double totalAmount;
    private String paymentStatus;
    private String paymentMethod;
    private LocalDateTime billDate = LocalDateTime.now();
    private LocalDateTime dueDate;
}
