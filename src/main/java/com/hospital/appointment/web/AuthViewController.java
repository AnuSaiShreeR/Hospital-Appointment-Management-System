package com.hospital.appointment.web;

import com.hospital.appointment.dto.PatientRegisterRequest;
import com.hospital.appointment.exception.DuplicateResourceException;
import com.hospital.appointment.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthViewController {

    private final PatientService patientService;

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("patient", new PatientRegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("patient") PatientRegisterRequest patient,
                           BindingResult result) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            patientService.register(patient);
        } catch (DuplicateResourceException e) {
            result.rejectValue("username", "duplicate", e.getMessage());
            return "register";
        }
        return "redirect:/login?registered";
    }
}