package com.project.back_end.services;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Business logic for appointments: booking, updating, cancelling and the
 * daily list a doctor sees on their dashboard.
 */
@org.springframework.stereotype.Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final Service service;
    private final TokenService tokenService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, Service service, TokenService tokenService,
                              PatientRepository patientRepository, DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.service = service;
        this.tokenService = tokenService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    /** Saves a new appointment. Returns 1 on success, 0 on failure. */
    @Transactional
    public int bookAppointment(Appointment appointment) {
        try {
            Doctor doctor = doctorRepository.findById(appointment.getDoctor().getId()).orElse(null);
            Patient patient = patientRepository.findById(appointment.getPatient().getId()).orElse(null);
            if (doctor == null || patient == null) {
                return 0;
            }
            appointment.setDoctor(doctor);
            appointment.setPatient(patient);
            appointmentRepository.save(appointment);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Moves an existing appointment to a new doctor/time after checking that it
     * exists, belongs to the same patient and that the new slot is free.
     */
    @Transactional
    public ResponseEntity<Map<String, String>> updateAppointment(Appointment appointment) {
        Map<String, String> response = new HashMap<>();
        if (appointment.getId() == null) {
            response.put("message", "Appointment id is required");
            return ResponseEntity.badRequest().body(response);
        }
        Optional<Appointment> existingOpt = appointmentRepository.findById(appointment.getId());
        if (existingOpt.isEmpty()) {
            response.put("message", "Appointment not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        Appointment existing = existingOpt.get();
        if (appointment.getPatient() == null || appointment.getPatient().getId() == null
                || !existing.getPatient().getId().equals(appointment.getPatient().getId())) {
            response.put("message", "Patient id does not match the appointment");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        boolean sameSlot = appointment.getDoctor() != null
                && existing.getDoctor().getId().equals(appointment.getDoctor().getId())
                && existing.getAppointmentTime().equals(appointment.getAppointmentTime());
        if (!sameSlot) {
            int validation = service.validateAppointment(appointment);
            if (validation == -1) {
                response.put("message", "Invalid doctor id");
                return ResponseEntity.badRequest().body(response);
            }
            if (validation == 0) {
                response.put("message", "Appointment slot is not available for the selected doctor");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
        }
        try {
            existing.setDoctor(doctorRepository.findById(appointment.getDoctor().getId()).orElseThrow());
            existing.setAppointmentTime(appointment.getAppointmentTime());
            existing.setStatus(appointment.getStatus());
            appointmentRepository.save(existing);
            response.put("message", "Appointment updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Some internal error occurred");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /** Deletes an appointment if it belongs to the patient identified by the token. */
    @Transactional
    public ResponseEntity<Map<String, String>> cancelAppointment(long id, String token) {
        Map<String, String> response = new HashMap<>();
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (appointmentOpt.isEmpty()) {
            response.put("message", "Appointment not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        Appointment appointment = appointmentOpt.get();
        try {
            Patient patient = patientRepository.findByEmail(tokenService.extractEmail(token));
            if (patient == null || !patient.getId().equals(appointment.getPatient().getId())) {
                response.put("message", "You can only cancel your own appointments");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }
            appointmentRepository.delete(appointment);
            response.put("message", "Appointment cancelled successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Some internal error occurred");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Appointments of the doctor identified by the token on a given date,
     * optionally filtered by (partial) patient name.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAppointment(String pname, LocalDate date, String token) {
        Map<String, Object> response = new HashMap<>();
        Doctor doctor;
        try {
            doctor = doctorRepository.findByEmail(tokenService.extractEmail(token));
        } catch (Exception e) {
            doctor = null;
        }
        if (doctor == null) {
            response.put("appointments", List.of());
            response.put("message", "Doctor not found for this token");
            return response;
        }
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay().minusSeconds(1);
        List<Appointment> appointments;
        if (pname == null || pname.isBlank() || pname.equalsIgnoreCase("null")) {
            appointments = appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctor.getId(), start, end);
        } else {
            appointments = appointmentRepository
                    .findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
                            doctor.getId(), pname, start, end);
        }
        List<AppointmentDTO> dtos = appointments.stream()
                .sorted((a, b) -> a.getAppointmentTime().compareTo(b.getAppointmentTime()))
                .map(AppointmentDTO::fromEntity)
                .collect(Collectors.toList());
        response.put("appointments", dtos);
        return response;
    }

    /** Sets the status of an appointment (0 = scheduled, 1 = completed). */
    @Transactional
    public void changeStatus(int status, long appointmentId) {
        appointmentRepository.updateStatus(status, appointmentId);
    }
}
