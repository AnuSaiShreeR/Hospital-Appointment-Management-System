package com.hospital.appointment.service;

import com.hospital.appointment.dto.AppointmentResponse;
import com.hospital.appointment.dto.BookingRequest;
import com.hospital.appointment.entity.*;
import com.hospital.appointment.exception.*;
import com.hospital.appointment.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private static final Map<AppointmentStatus, Set<AppointmentStatus>> ALLOWED = Map.of(
            AppointmentStatus.PENDING, Set.of(AppointmentStatus.CONFIRMED, AppointmentStatus.CANCELLED),
            AppointmentStatus.CONFIRMED, Set.of(AppointmentStatus.COMPLETED, AppointmentStatus.CANCELLED),
            AppointmentStatus.COMPLETED, Set.of(),
            AppointmentStatus.CANCELLED, Set.of()
    );

    private final AppointmentRepository appointmentRepository;
    private final PatientService patientService;
    private final DoctorService doctorService;

    @Transactional
    public AppointmentResponse book(String username, BookingRequest request) {
        Patient patient = patientService.findByUsername(username);
        Doctor doctor = doctorService.findDoctor(request.getDoctorId());

        boolean taken = appointmentRepository
                .existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                        doctor.getId(), request.getAppointmentDate(),
                        request.getAppointmentTime(), AppointmentStatus.CANCELLED);
        if (taken) {
            throw new SlotAlreadyBookedException("This doctor is already booked at that date and time");
        }

        Appointment appointment = appointmentRepository.save(Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(request.getAppointmentDate())
                .appointmentTime(request.getAppointmentTime())
                .reason(request.getReason())
                .status(AppointmentStatus.PENDING)
                .build());
        return toResponse(appointment);
    }

    public List<AppointmentResponse> getAll() {
        return appointmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<AppointmentResponse> getForPatient(String username) {
        return appointmentRepository.findByPatientUserUsername(username)
                .stream().map(this::toResponse).toList();
    }

    public List<AppointmentResponse> getForDoctor(String username) {
        return appointmentRepository.findByDoctorUserUsername(username)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public AppointmentResponse cancelByPatient(String username, Long id) {
        Appointment appointment = findAppointment(id);
        if (!appointment.getPatient().getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You can only cancel your own appointments");
        }
        return changeStatus(appointment, AppointmentStatus.CANCELLED);
    }

    @Transactional
    public AppointmentResponse updateStatusByDoctor(String username, Long id, AppointmentStatus newStatus) {
        Appointment appointment = findAppointment(id);
        if (!appointment.getDoctor().getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You can only update your own appointments");
        }
        return changeStatus(appointment, newStatus);
    }

    private AppointmentResponse changeStatus(Appointment appointment, AppointmentStatus newStatus) {
        if (!ALLOWED.get(appointment.getStatus()).contains(newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Cannot change status from " + appointment.getStatus() + " to " + newStatus);
        }
        appointment.setStatus(newStatus);
        return toResponse(appointmentRepository.save(appointment));
    }

    private Appointment findAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));
    }

    private AppointmentResponse toResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .patientName(a.getPatient().getName())
                .doctorName(a.getDoctor().getName())
                .specialization(a.getDoctor().getSpecialization().getName())
                .appointmentDate(a.getAppointmentDate())
                .appointmentTime(a.getAppointmentTime())
                .reason(a.getReason())
                .status(a.getStatus())
                .build();
    }
}