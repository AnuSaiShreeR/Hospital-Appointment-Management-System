package com.hospital.appointment.service;

import com.hospital.appointment.dto.DoctorRequest;
import com.hospital.appointment.dto.DoctorResponse;
import com.hospital.appointment.dto.DoctorUpdateRequest;
import com.hospital.appointment.entity.*;
import com.hospital.appointment.exception.DuplicateResourceException;
import com.hospital.appointment.exception.ResourceNotFoundException;
import com.hospital.appointment.repository.DoctorRepository;
import com.hospital.appointment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final SpecializationService specializationService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public DoctorResponse create(DoctorRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already taken");
        }
        Specialization specialization = specializationService.getById(request.getSpecializationId());

        User user = userRepository.save(User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.DOCTOR)
                .build());

        Doctor doctor = doctorRepository.save(Doctor.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .experienceYears(request.getExperienceYears())
                .user(user)
                .specialization(specialization)
                .build());

        return toResponse(doctor);
    }

    public List<DoctorResponse> getAll() {
        return doctorRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<DoctorResponse> getBySpecialization(Long specializationId) {
        return doctorRepository.findBySpecializationId(specializationId)
                .stream().map(this::toResponse).toList();
    }

    public DoctorResponse getById(Long id) {
        return toResponse(findDoctor(id));
    }

    public DoctorResponse update(Long id, DoctorUpdateRequest request) {
        Doctor doctor = findDoctor(id);
        doctor.setName(request.getName());
        doctor.setPhone(request.getPhone());
        doctor.setExperienceYears(request.getExperienceYears());
        doctor.setSpecialization(specializationService.getById(request.getSpecializationId()));
        return toResponse(doctorRepository.save(doctor));
    }

    @Transactional
    public void delete(Long id) {
        Doctor doctor = findDoctor(id);
        User user = doctor.getUser();
        doctorRepository.delete(doctor);
        userRepository.delete(user);
    }

    public Doctor findDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + id));
    }

    private DoctorResponse toResponse(Doctor doctor) {
        return DoctorResponse.builder()
                .id(doctor.getId())
                .name(doctor.getName())
                .phone(doctor.getPhone())
                .experienceYears(doctor.getExperienceYears())
                .specialization(doctor.getSpecialization().getName())
                .build();
    }
}