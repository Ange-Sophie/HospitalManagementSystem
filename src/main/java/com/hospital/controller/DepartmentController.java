package com.hospital.controller;

import com.hospital.model.Department;
import com.hospital.repository.DepartmentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentRepository departments;
    public DepartmentController(DepartmentRepository departments) { this.departments = departments; }
    public record DepartmentRequest(@NotBlank String name, String description) {}
    @GetMapping public List<Department> all() { return departments.findAll(); }
    @PostMapping @PreAuthorize("hasRole('ADMIN')")
    public Department create(@Valid @RequestBody DepartmentRequest body) {
        Department d = new Department(); d.setName(body.name()); d.setDescription(body.description());
        return departments.save(d);
    }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public Department update(@PathVariable Long id, @Valid @RequestBody DepartmentRequest body) {
        Department d = departments.findById(id).orElseThrow();
        d.setName(body.name()); d.setDescription(body.description()); return departments.save(d);
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) { departments.deleteById(id); }
}
