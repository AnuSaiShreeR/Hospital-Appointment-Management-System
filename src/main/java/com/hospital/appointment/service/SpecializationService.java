package com.hospital.appointment.service;

import com.hospital.appointment.dto.SpecializationRequest;
import com.hospital.appointment.entity.Specialization;
import com.hospital.appointment.exception.DuplicateResourceException;
import com.hospital.appointment.exception.ResourceNotFoundException;
import com.hospital.appointment.repository.DoctorRepository;
import com.hospital.appointment.repository.SpecializationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SpecializationService {

    private final SpecializationRepository specializationRepository;
    private final DoctorRepository doctorRepository;

    public Specialization create(SpecializationRequest request) {
        if (specializationRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Specialization already exists");
        }
        return specializationRepository.save(
                Specialization.builder().name(request.getName()).build());
    }

    public List<Specialization> getAll() {
        return specializationRepository.findAll();
    }

    public Specialization getById(Long id) {
        return specializationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialization not found with id " + id));
    }

    public Specialization update(Long id, SpecializationRequest request) {
        Specialization specialization = getById(id);
        specialization.setName(request.getName());
        return specializationRepository.save(specialization);
    }

    public void delete(Long id) {
        Specialization specialization = getById(id);
        if (doctorRepository.existsBySpecializationId(id)) {
            throw new DuplicateResourceException("Cannot delete a specialization that still has doctors");
        }
        specializationRepository.delete(specialization);
    }
}