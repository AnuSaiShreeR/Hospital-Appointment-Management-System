package com.hospital.appointment.web;

import com.hospital.appointment.dto.DoctorRequest;
import com.hospital.appointment.dto.SpecializationRequest;
import com.hospital.appointment.exception.DuplicateResourceException;
import com.hospital.appointment.exception.ResourceNotFoundException;
import com.hospital.appointment.service.AppointmentService;
import com.hospital.appointment.service.DoctorService;
import com.hospital.appointment.service.SpecializationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminViewController {

    private final SpecializationService specializationService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        fill(model);
        return "admin/dashboard";
    }

    @PostMapping("/specializations")
    public String addSpecialization(@Valid @ModelAttribute("specForm") SpecializationRequest form,
                                    BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            fill(model);
            return "admin/dashboard";
        }
        try {
            specializationService.create(form);
            redirect.addFlashAttribute("success", "Specialization added.");
        } catch (DuplicateResourceException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/doctors")
    public String addDoctor(@Valid @ModelAttribute("doctorForm") DoctorRequest form,
                            BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            fill(model);
            return "admin/dashboard";
        }
        try {
            doctorService.create(form);
            redirect.addFlashAttribute("success", "Doctor added.");
        } catch (DuplicateResourceException | ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    private void fill(Model model) {
        if (!model.containsAttribute("specForm")) {
            model.addAttribute("specForm", new SpecializationRequest());
        }
        if (!model.containsAttribute("doctorForm")) {
            model.addAttribute("doctorForm", new DoctorRequest());
        }
        model.addAttribute("specializations", specializationService.getAll());
        model.addAttribute("doctors", doctorService.getAll());
        model.addAttribute("appointments", appointmentService.getAll());
    }
}