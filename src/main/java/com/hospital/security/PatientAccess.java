package com.hospital.security;

import com.hospital.repository.PatientRepository;
import org.springframework.stereotype.Component;

@Component("patientAccess")
public class PatientAccess {
    private final PatientRepository patients;
    public PatientAccess(PatientRepository patients) { this.patients = patients; }
    public boolean isOwner(String email, Long patientId) {
        return patients.findById(patientId).map(p -> p.getUser().getEmail().equals(email)).orElse(false);
    }
}
