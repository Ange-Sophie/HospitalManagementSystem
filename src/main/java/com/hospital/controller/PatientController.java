package com.hospital.controller;

import com.hospital.model.*;
import com.hospital.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final PatientRepository patients;
    private final UserRepository users;
    public PatientController(PatientRepository patients, UserRepository users) {
        this.patients = patients; this.users = users;
    }
    public record PatientRequest(Long userId, String phone, String address, String gender,
                                 java.time.LocalDate dateOfBirth) {}
    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public Patient create(@RequestBody PatientRequest body) {
        AppUser user = users.findById(body.userId()).orElseThrow();
        if (!user.getRoles().contains(Role.PATIENT)) throw new IllegalArgumentException("Account is not a patient");
        Patient p = new Patient(); p.setUser(user);
        p.setPatientNumber("PT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        p.setPhone(body.phone()); p.setAddress(body.address()); p.setGender(body.gender());
        p.setDateOfBirth(body.dateOfBirth()); return patients.save(p);
    }
    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE','RECEPTIONIST')")
    public List<Patient> all() { return patients.findAll(); }
    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE','RECEPTIONIST') or @patientAccess.isOwner(authentication.name, #id)")
    public Patient get(@PathVariable Long id) { return patients.findById(id).orElseThrow(); }
    @GetMapping("/number/{number}") @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE','RECEPTIONIST')")
    public Patient byNumber(@PathVariable String number) { return patients.findByPatientNumber(number).orElseThrow(); }
}
