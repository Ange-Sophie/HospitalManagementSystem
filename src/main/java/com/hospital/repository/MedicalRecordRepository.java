package com.hospital.repository;
import com.hospital.model.MedicalRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
 List<MedicalRecord> findByPatientId(Long patientId);
 List<MedicalRecord> findByPatientUserEmail(String email);
}