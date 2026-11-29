package com.hospital.repository;
import com.hospital.model.Patient;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PatientRepository extends JpaRepository<Patient, Long> {
 Optional<Patient> findByPatientNumber(String patientNumber);
 Optional<Patient> findByUserEmail(String email);
}