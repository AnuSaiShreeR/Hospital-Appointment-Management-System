package com.hospital.appointment.service;

import com.hospital.appointment.dto.PatientRegisterRequest;
import com.hospital.appointment.dto.PatientResponse;
import com.hospital.appointment.dto.PatientUpdateRequest;
import com.hospital.appointment.entity.*;
import com.hospital.appointment.exception.DuplicateResourceException;
import com.hospital.appointment.exception.ResourceNotFoundException;
import com.hospital.appointment.repository.PatientRepository;
import com.hospital.appointment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public PatientResponse register(PatientRegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already taken");
        }
        User user = userRepository.save(User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.PATIENT)
                .build());

        Patient patient = patientRepository.save(Patient.builder()
                .name(request.getName())
                .age(request.getAge())
                .gender(request.getGender())
                .phone(request.getPhone())
                .user(user)
                .build());
        return toResponse(patient);
    }

    public PatientResponse getById(Long id) {
        return toResponse(findPatient(id));
    }

    public Patient findPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + id));
    }

    private PatientResponse toResponse(Patient p) {
        return PatientResponse.builder()
                .id(p.getId()).name(p.getName()).age(p.getAge())
                .gender(p.getGender()).phone(p.getPhone()).build();
    }

    public Patient findByUsername(String username) {
        return patientRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
    }

    public PatientResponse getProfile(String username) {
        return toResponse(findByUsername(username));
    }

    public PatientResponse updateProfile(String username, PatientUpdateRequest request) {
        Patient patient = findByUsername(username);
        patient.setName(request.getName());
        patient.setAge(request.getAge());
        patient.setGender(request.getGender());
        patient.setPhone(request.getPhone());
        return toResponse(patientRepository.save(patient));
    }
}