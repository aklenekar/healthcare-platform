package com.ashwin.healthcare.appointment.service;

import com.ashwin.healthcare.appointment.dto.AppointmentRequest;
import com.ashwin.healthcare.appointment.dto.AppointmentResponse;
import com.ashwin.healthcare.appointment.entity.Appointment;
import com.ashwin.healthcare.appointment.enums.AppointmentStatus;
import com.ashwin.healthcare.appointment.enums.AppointmentType;
import com.ashwin.healthcare.appointment.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest request) {
        // Check if slot is available
        boolean slotAvailable = appointmentRepository
                .findByDoctorIdAndAppointmentDateTime(
                        request.getDoctorId(),
                        request.getAppointmentDateTime()
                ).isEmpty();

        if (!slotAvailable) {
            throw new RuntimeException("Time slot not available");
        }

        Appointment appointment = Appointment.builder()
                .patientId(request.getPatientId())
                .doctorId(request.getDoctorId())
                .appointmentDateTime(request.getAppointmentDateTime())
                .type(AppointmentType.valueOf(request.getType()))
                .symptoms(request.getSymptoms())
                .notes(request.getNotes())
                .status(AppointmentStatus.SCHEDULED)
                .build();

        appointment = appointmentRepository.save(appointment);

        // Publish appointment created event
        kafkaTemplate.send("appointment-created", buildAppointmentEvent(appointment));

        log.info("Appointment created: {}", appointment.getId());

        return mapToResponse(appointment);
    }

    public List<AppointmentResponse> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByAppointmentDateTimeDesc(patientId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getDoctorAppointments(Long doctorId) {
        return appointmentRepository.findByDoctorIdOrderByAppointmentDateTimeAsc(doctorId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AppointmentResponse updateAppointmentStatus(Long id, String status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setStatus(AppointmentStatus.valueOf(status));
        appointment = appointmentRepository.save(appointment);

        // Publish status update event
        kafkaTemplate.send("appointment-status-updated", buildAppointmentEvent(appointment));

        return mapToResponse(appointment);
    }

    private AppointmentResponse mapToResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatientId())
                .doctorId(appointment.getDoctorId())
                .appointmentDateTime(appointment.getAppointmentDateTime())
                .status(appointment.getStatus().name())
                .type(appointment.getType().name())
                .symptoms(appointment.getSymptoms())
                .notes(appointment.getNotes())
                .createdAt(appointment.getCreatedAt())
                .build();
    }

    private Map<String, Object> buildAppointmentEvent(Appointment appointment) {
        return Map.of(
                "appointmentId", appointment.getId(),
                "patientId", appointment.getPatientId(),
                "doctorId", appointment.getDoctorId(),
                "appointmentDateTime", appointment.getAppointmentDateTime().toString(),
                "status", appointment.getStatus().name(),
                "timestamp", LocalDateTime.now().toString()
        );
    }
}
