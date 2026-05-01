package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Autowired
    private AppointmentRepository appointmentRepository;

    /**
     * Book a new appointment with full validation.
     */
    public Appointment bookAppointment(String patientName, String doctorName,
                                       String appointmentDate, String department) {
        // Validate date format
        LocalDateTime dateTime;
        try {
            dateTime = LocalDateTime.parse(appointmentDate, FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Use: yyyy-MM-dd HH:mm");
        }

        // Validate date is not in the past
        if (dateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment date cannot be in the past.");
        }

        // Check for doctor+date slot conflict
        Optional<Appointment> conflict = appointmentRepository
                .findByDoctorNameAndAppointmentDate(doctorName, appointmentDate);
        if (conflict.isPresent() && !conflict.get().getStatus().equals("cancelled")) {
            throw new IllegalStateException("Doctor " + doctorName +
                    " already has an appointment at " + appointmentDate);
        }

        Appointment appointment = new Appointment(patientName, doctorName,
                appointmentDate, department, "scheduled");
        return appointmentRepository.save(appointment);
    }

    /**
     * Get all appointments.
     */
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    /**
     * Get appointment by ID.
     */
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + id));
    }

    /**
     * Update appointment status.
     */
    public Appointment updateStatus(Long id, String newStatus) {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(newStatus);
        return appointmentRepository.save(appointment);
    }

    /**
     * Cancel an appointment (soft delete — sets status to cancelled).
     */
    public Appointment cancelAppointment(Long id) {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus("cancelled");
        return appointmentRepository.save(appointment);
    }
}
