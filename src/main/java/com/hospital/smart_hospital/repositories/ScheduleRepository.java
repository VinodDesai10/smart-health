package com.hospital.smart_hospital.repositories;

import com.hospital.smart_hospital.models.Schedule;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ScheduleRepository extends MongoRepository<Schedule, String> {
    List<Schedule> findByDoctorId(String doctorId);
}
