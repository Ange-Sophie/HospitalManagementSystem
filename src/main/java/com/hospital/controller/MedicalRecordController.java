package com.hospital.controller;

import com.hospital.model.*;
import com.hospital.repository.*;
import com.hospital.security.PatientAccess;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {
    private final MedicalRecordRepository records;
    private final PatientRepository patients;
    private final DoctorRepository doctors;
    private final PatientAccess access;
    public MedicalRecordController(MedicalRecordRepository records, PatientRepository patients,
                                   DoctorRepository doctors, PatientAccess access) {
        this.records=records; this.patients=patients; this.doctors=doctors; this.access=access;
    }
    public record RecordRequest(Long patientId, String diagnosis, String notes) {}
    @PostMapping @PreAuthorize("hasRole('DOCTOR')")
    public MedicalRecord create(@RequestBody RecordRequest b, Authentication auth) {
        Patient p=patients.findById(b.patientId()).orElseThrow();
        Doctor d=doctors.findByUserEmail(auth.getName()).orElseThrow();
        MedicalRecord r=new MedicalRecord(); r.setPatient(p); r.setDoctor(d);
        r.setDiagnosis(b.diagnosis()); r.setNotes(b.notes()); return records.save(r);
    }
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE','PATIENT') and (hasAnyRole('ADMIN','DOCTOR','NURSE') or @patientAccess.isOwner(authentication.name, #patientId))")
    public List<MedicalRecord> byPatient(@PathVariable Long patientId) {
        return records.findByPatientId(patientId);
    }
    @GetMapping("/mine") @PreAuthorize("hasRole('PATIENT')")
    public List<MedicalRecord> mine(Authentication auth) { return records.findByPatientUserEmail(auth.getName()); }
}
