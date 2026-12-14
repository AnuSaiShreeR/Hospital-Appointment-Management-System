package com.hospital.appointment.dto;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PatientResponse {
    private Long id;
    private String name;
    private Integer age;
    private String gender;
    private String phone;
}