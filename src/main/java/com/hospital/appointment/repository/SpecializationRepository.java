package com.hospital.appointment.repository;

import com.hospital.appointment.entity.Specialization;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpecializationRepository extends JpaRepository<Specialization, Long> {
    boolean existsByName(String name);
}