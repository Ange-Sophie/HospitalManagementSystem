package com.hospital.controller;

import com.hospital.model.*;
import com.hospital.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {
    private final PrescriptionRepository prescriptions;
    private final MedicalRecordRepository records;
    public PrescriptionController(PrescriptionRepository prescriptions, MedicalRecordRepository records) {
        this.prescriptions=prescriptions; this.records=records;
    }
    public record PrescriptionRequest(Long medicalRecordId, String medication, String dosage, String instructions) {}
    @PostMapping @PreAuthorize("hasRole('DOCTOR')")
    public Prescription create(@RequestBody PrescriptionRequest b) {
        MedicalRecord r=records.findById(b.medicalRecordId()).orElseThrow();
        Prescription p=new Prescription(); p.setMedicalRecord(r); p.setMedication(b.medication());
        p.setDosage(b.dosage()); p.setInstructions(b.instructions()); return prescriptions.save(p);
    }
}
