package com.hospital.controller;

import com.hospital.model.*;
import com.hospital.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private final DoctorRepository doctors; private final UserRepository users;
    private final DepartmentRepository departments;
    public DoctorController(DoctorRepository doctors, UserRepository users, DepartmentRepository departments) {
        this.doctors=doctors; this.users=users; this.departments=departments;
    }
    public record DoctorRequest(Long userId, Long departmentId, String specialization, String licenseNumber) {}
    @PostMapping @PreAuthorize("hasRole('ADMIN')")
    public Doctor create(@RequestBody DoctorRequest b) {
        AppUser u=users.findById(b.userId()).orElseThrow();
        if (!u.getRoles().contains(Role.DOCTOR)) throw new IllegalArgumentException("User must have DOCTOR role");
        Doctor d=new Doctor(); d.setUser(u); d.setDepartment(departments.findById(b.departmentId()).orElseThrow());
        d.setSpecialization(b.specialization()); d.setLicenseNumber(b.licenseNumber()); return doctors.save(d);
    }
    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE','RECEPTIONIST','PATIENT')")
    public List<Doctor> all() { return doctors.findAll(); }
}
