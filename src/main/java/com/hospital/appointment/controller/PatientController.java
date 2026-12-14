package com.hospital.appointment.controller;

import com.hospital.appointment.dto.*;
import com.hospital.appointment.entity.Specialization;
import com.hospital.appointment.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final SpecializationService specializationService;
    private final AppointmentService appointmentService;

    @GetMapping("/profile")
    public PatientResponse getProfile(Authentication authentication) {
        return patientService.getProfile(authentication.getName());
    }

    @PutMapping("/profile")
    public PatientResponse updateProfile(Authentication authentication,
                                         @Valid @RequestBody PatientUpdateRequest request) {
        return patientService.updateProfile(authentication.getName(), request);
    }

    @GetMapping("/specializations")
    public List<Specialization> specializations() {
        return specializationService.getAll();
    }

    @GetMapping("/doctors")
    public List<DoctorResponse> doctors(@RequestParam(required = false) Long specializationId) {
        return specializationId == null
                ? doctorService.getAll()
                : doctorService.getBySpecialization(specializationId);
    }

    @PostMapping("/appointments")
    public ResponseEntity<AppointmentResponse> book(Authentication authentication,
                                                    @Valid @RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.book(authentication.getName(), request));
    }

    @GetMapping("/appointments")
    public List<AppointmentResponse> myAppointments(Authentication authentication) {
        return appointmentService.getForPatient(authentication.getName());
    }

    @PatchMapping("/appointments/{id}/cancel")
    public AppointmentResponse cancel(Authentication authentication, @PathVariable Long id) {
        return appointmentService.cancelByPatient(authentication.getName(), id);
    }
}