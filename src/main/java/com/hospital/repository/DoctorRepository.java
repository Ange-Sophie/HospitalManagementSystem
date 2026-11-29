package com.hospital.repository;
import com.hospital.model.Doctor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
 Optional<Doctor> findByUserEmail(String email);
}