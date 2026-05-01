package com.hospital.controller;

import com.hospital.model.Appointment;
import com.hospital.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    /**
     * POST /api/appointments — Book a new appointment
     */
    @PostMapping
    public ResponseEntity<?> bookAppointment(@RequestBody Map<String, String> body) {
        try {
            String patientName   = body.get("patientName");
            String doctorName    = body.get("doctorName");
            String appointmentDate = body.get("appointmentDate");
            String department    = body.get("department");

            if (patientName == null || doctorName == null ||
                appointmentDate == null || department == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "All fields are required: patientName, doctorName, appointmentDate, department"));
            }

            Appointment appointment = appointmentService.bookAppointment(
                    patientName, doctorName, appointmentDate, department);
            return ResponseEntity.status(HttpStatus.CREATED).body(appointment);

        } catch (IllegalArgumentException e) {
            // 400 - Bad Request (invalid date, past date)
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            // 409 - Conflict (slot already taken)
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/appointments — Get all appointments
     */
    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    /**
     * GET /api/appointments/{id} — Get appointment by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getAppointmentById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(appointmentService.getAppointmentById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * PUT /api/appointments/{id}/status — Update appointment status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                          @RequestBody Map<String, String> body) {
        try {
            String newStatus = body.get("status");
            if (newStatus == null || newStatus.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Status field is required"));
            }
            Appointment updated = appointmentService.updateStatus(id, newStatus);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * DELETE /api/appointments/{id} — Cancel an appointment
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long id) {
        try {
            Appointment cancelled = appointmentService.cancelAppointment(id);
            return ResponseEntity.ok(cancelled);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}
