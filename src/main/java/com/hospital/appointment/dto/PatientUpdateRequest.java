package com.hospital.appointment.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PatientUpdateRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @Min(value = 0, message = "Age cannot be negative")
    @Max(value = 120, message = "Age is not valid")
    private Integer age;

    private String gender;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    private String phone;
}