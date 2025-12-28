package com.ashwin.healthcare.appointment.dto;

import lombok.Builder;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Builder
public class AppointmentResponse {
    private Long id;
    private Long patientId;
    private Long doctorId;
    private LocalDateTime appointmentDateTime;
    private String status;
    private String type;
    private String symptoms;
    private String notes;
    @CreationTimestamp
    private LocalDateTime createdAt;
}
