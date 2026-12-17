package com.hospital.appointment.web;

import com.hospital.appointment.entity.AppointmentStatus;
import com.hospital.appointment.exception.InvalidStatusTransitionException;
import com.hospital.appointment.exception.ResourceNotFoundException;
import com.hospital.appointment.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorViewController {

    private final AppointmentService appointmentService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("appointments", appointmentService.getForDoctor(authentication.getName()));
        return "doctor/dashboard";
    }

    @PostMapping("/appointments/{id}/status")
    public String updateStatus(Authentication authentication, @PathVariable Long id,
                               @RequestParam AppointmentStatus status,
                               RedirectAttributes redirect) {
        try {
            appointmentService.updateStatusByDoctor(authentication.getName(), id, status);
            redirect.addFlashAttribute("success", "Appointment marked as " + status + ".");
        } catch (AccessDeniedException | InvalidStatusTransitionException | ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/doctor/dashboard";
    }
}