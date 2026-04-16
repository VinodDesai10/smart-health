package com.hospital.smart_hospital.services;

import com.hospital.smart_hospital.models.Schedule;
import com.hospital.smart_hospital.repositories.ScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ScheduleService {
    @Autowired
    private ScheduleRepository scheduleRepository;

    public Schedule createSchedule(Schedule schedule) {
        log.info("Creating schedule for doctor {}", schedule.getDoctorId());
        return scheduleRepository.save(schedule);
    }

    public Optional<Schedule> getScheduleById(String id) {
        return scheduleRepository.findById(id);
    }

    public List<Schedule> getDoctorSchedule(String doctorId) {
        return scheduleRepository.findByDoctorId(doctorId);
    }

    public Schedule updateSchedule(Schedule schedule) {
        return scheduleRepository.save(schedule);
    }

    public void deleteSchedule(String id) {
        scheduleRepository.deleteById(id);
    }

    public boolean isDoctorAvailable(String doctorId, String scheduleDate) {
        List<Schedule> schedules = scheduleRepository.findByDoctorId(doctorId);
        return schedules.stream()
                .anyMatch(s -> s.getScheduleDate().equals(scheduleDate) && s.isAvailable());
    }
}
