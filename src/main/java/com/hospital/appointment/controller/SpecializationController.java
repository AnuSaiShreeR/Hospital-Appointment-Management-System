package com.hospital.appointment.controller;

import com.hospital.appointment.dto.SpecializationRequest;
import com.hospital.appointment.entity.Specialization;
import com.hospital.appointment.service.SpecializationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/specializations")
@RequiredArgsConstructor
public class SpecializationController {

    private final SpecializationService specializationService;

    @PostMapping
    public ResponseEntity<Specialization> create(@Valid @RequestBody SpecializationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(specializationService.create(request));
    }

    @GetMapping
    public List<Specialization> getAll() {
        return specializationService.getAll();
    }

    @GetMapping("/{id}")
    public Specialization getById(@PathVariable Long id) {
        return specializationService.getById(id);
    }

    @PutMapping("/{id}")
    public Specialization update(@PathVariable Long id, @Valid @RequestBody SpecializationRequest request) {
        return specializationService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        specializationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}