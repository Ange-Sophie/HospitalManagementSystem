package com.hospital.repository;
import com.hospital.model.Appointment;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
 List<Appointment> findByPatientUserEmail(String email);
 List<Appointment> findByDoctorUserEmail(String email);
 boolean existsByDoctorIdAndAppointmentTimeAndStatusNot(Long doctorId, LocalDateTime time, com.hospital.model.AppointmentStatus status);
}