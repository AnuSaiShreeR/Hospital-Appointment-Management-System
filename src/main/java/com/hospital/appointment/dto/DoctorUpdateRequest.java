package com.hospital.appointment.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class DoctorUpdateRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    private String phone;

    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experienceYears;

    @NotNull(message = "Specialization is required")
    private Long specializationId;
}