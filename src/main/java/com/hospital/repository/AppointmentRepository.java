package com.hospital.repository;

import com.hospital.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Find by doctor and date to check for conflicts
    Optional<Appointment> findByDoctorNameAndAppointmentDate(String doctorName, String appointmentDate);

    // Find all active (non-cancelled) appointments
    List<Appointment> findByStatus(String status);
}
