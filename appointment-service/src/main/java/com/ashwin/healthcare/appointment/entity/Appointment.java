package com.ashwin.healthcare.appointment.entity;

import com.ashwin.healthcare.appointment.enums.AppointmentStatus;
import com.ashwin.healthcare.appointment.enums.AppointmentType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long patientId;
    private Long doctorId;

    private LocalDateTime appointmentDateTime;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status; // SCHEDULED, CONFIRMED, COMPLETED, CANCELLED

    @Enumerated(EnumType.STRING)
    private AppointmentType type; // IN_PERSON, TELEMEDICINE

    private String symptoms;
    private String notes;

    @CreationTimestamp
    private LocalDateTime createdAt;
}