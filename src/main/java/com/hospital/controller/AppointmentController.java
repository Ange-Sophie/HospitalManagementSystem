package com.hospital.controller;

import com.hospital.model.*;
import com.hospital.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentRepository appointments;
    private final PatientRepository patients;
    private final DoctorRepository doctors;
    public AppointmentController(AppointmentRepository appointments, PatientRepository patients, DoctorRepository doctors) {
        this.appointments=appointments; this.patients=patients; this.doctors=doctors;
    }
    public record AppointmentRequest(Long patientId, Long doctorId, LocalDateTime appointmentTime, String reason) {}
    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PATIENT')")
    public Appointment create(@RequestBody AppointmentRequest b, Authentication auth) {
        Patient p=patients.findById(b.patientId()).orElseThrow();
        boolean own=p.getUser().getEmail().equals(auth.getName());
        if (!own && !auth.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_RECEPTIONIST")))
            throw new org.springframework.security.access.AccessDeniedException("Cannot book for another patient");
        Doctor d=doctors.findById(b.doctorId()).orElseThrow();
        if (b.appointmentTime() == null || b.appointmentTime().isBefore(LocalDateTime.now()))
            throw new IllegalArgumentException("Appointment must be in the future");
        if (appointments.existsByDoctorIdAndAppointmentTimeAndStatusNot(d.getId(), b.appointmentTime(), AppointmentStatus.CANCELLED))
            throw new IllegalArgumentException("Doctor already has an appointment at this time");
        Appointment a=new Appointment(); a.setPatient(p); a.setDoctor(d);
        a.setAppointmentTime(b.appointmentTime()); a.setReason(b.reason());
        return appointments.save(a);
    }
    @GetMapping("/mine") @PreAuthorize("hasAnyRole('PATIENT','DOCTOR')")
    public List<Appointment> mine(Authentication auth) {
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR")))
            return appointments.findByDoctorUserEmail(auth.getName());
        return appointments.findByPatientUserEmail(auth.getName());
    }
    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public List<Appointment> all() { return appointments.findAll(); }
    @PatchMapping("/{id}/status") @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPTIONIST')")
    public Appointment status(@PathVariable Long id, @RequestParam AppointmentStatus status) {
        Appointment a=appointments.findById(id).orElseThrow(); a.setStatus(status); return appointments.save(a);
    }
}
