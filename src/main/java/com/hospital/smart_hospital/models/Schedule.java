package com.hospital.smart_hospital.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "schedules")
public class Schedule {
    @Id
    private String id;
    private String doctorId;
    private String scheduleDate;
    private String startTime;
    private String endTime;
    private int maxAppointmentsPerDay;
    private boolean isAvailable;
}
