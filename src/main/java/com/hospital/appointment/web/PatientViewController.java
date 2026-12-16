package com.hospital.appointment.web;

import com.hospital.appointment.dto.BookingRequest;
import com.hospital.appointment.exception.InvalidStatusTransitionException;
import com.hospital.appointment.exception.ResourceNotFoundException;
import com.hospital.appointment.exception.SlotAlreadyBookedException;
import com.hospital.appointment.service.AppointmentService;
import com.hospital.appointment.service.DoctorService;
import com.hospital.appointment.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientViewController {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("booking", new BookingRequest());
        fillDashboard(authentication, model);
        return "patient/dashboard";
    }

    @PostMapping("/book")
    public String book(Authentication authentication,
                       @Valid @ModelAttribute("booking") BookingRequest booking,
                       BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            fillDashboard(authentication, model);
            return "patient/dashboard";
        }
        try {
            appointmentService.book(authentication.getName(), booking);
            redirect.addFlashAttribute("success", "Appointment booked. It is now pending confirmation.");
        } catch (SlotAlreadyBookedException | ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/patient/dashboard";
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancel(Authentication authentication, @PathVariable Long id,
                         RedirectAttributes redirect) {
        try {
            appointmentService.cancelByPatient(authentication.getName(), id);
            redirect.addFlashAttribute("success", "Appointment cancelled.");
        } catch (AccessDeniedException | InvalidStatusTransitionException | ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/patient/dashboard";
    }

    private void fillDashboard(Authentication authentication, Model model) {
        model.addAttribute("patientName", patientService.getProfile(authentication.getName()).getName());
        model.addAttribute("appointments", appointmentService.getForPatient(authentication.getName()));
        model.addAttribute("doctors", doctorService.getAll());
    }
}