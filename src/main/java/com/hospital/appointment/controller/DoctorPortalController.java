package com.hospital.appointment.controller;

import com.hospital.appointment.dto.AppointmentResponse;
import com.hospital.appointment.dto.StatusUpdateRequest;
import com.hospital.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctor")
@RequiredArgsConstructor
public class DoctorPortalController {

    private final AppointmentService appointmentService;

    @GetMapping("/appointments")
    public List<AppointmentResponse> myAppointments(Authentication authentication) {
        return appointmentService.getForDoctor(authentication.getName());
    }

    @PatchMapping("/appointments/{id}/status")
    public AppointmentResponse updateStatus(Authentication authentication, @PathVariable Long id,
                                            @Valid @RequestBody StatusUpdateRequest request) {
        return appointmentService.updateStatusByDoctor(authentication.getName(), id, request.getStatus());
    }
}