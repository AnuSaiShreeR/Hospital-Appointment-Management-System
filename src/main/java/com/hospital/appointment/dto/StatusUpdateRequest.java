package com.hospital.appointment.dto;

import com.hospital.appointment.entity.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateRequest {
    @NotNull(message = "Status is required")
    private AppointmentStatus status;
}