package com.project.back_end.services;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Business logic for patients: registration, profile lookup and the
 * appointment lists shown on the patient and doctor dashboards.
 */
@org.springframework.stereotype.Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public PatientService(PatientRepository patientRepository, AppointmentRepository appointmentRepository,
                          TokenService tokenService) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    /** 1 = saved, 0 = error. */
    public int createPatient(Patient patient) {
        try {
            patientRepository.save(patient);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    /** Appointments of a patient, for the patient themself (ownership is checked against the token). */
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getPatientAppointment(Long id, String token) {
        return getPatientAppointment(id, token, "patient");
    }

    /**
     * Appointments of a patient. When the caller is the patient, the id must match
     * the patient identified by the token; a doctor may look up any patient's record.
     */
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getPatientAppointment(Long id, String token, String user) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!"doctor".equalsIgnoreCase(user)) {
                Patient patient = patientRepository.findByEmail(tokenService.extractEmail(token));
                if (patient == null || !patient.getId().equals(id)) {
                    response.put("message", "Unauthorized: token does not belong to this patient");
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
                }
            }
            response.put("appointments", toDTOs(appointmentRepository.findByPatientId(id)));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Error fetching appointments");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /** "past" (status 1) or "future" (status 0) appointments of a patient. */
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByCondition(String condition, Long id) {
        Map<String, Object> response = new HashMap<>();
        Integer status = statusFor(condition);
        if (status == null) {
            response.put("message", "Invalid condition: use 'past' or 'future'");
            return ResponseEntity.badRequest().body(response);
        }
        try {
            response.put("appointments",
                    toDTOs(appointmentRepository.findByPatient_IdAndStatusOrderByAppointmentTimeAsc(id, status)));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Error fetching appointments");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /** Appointments of a patient with a doctor whose name contains the given text. */
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByDoctor(String name, Long patientId) {
        Map<String, Object> response = new HashMap<>();
        try {
            response.put("appointments", toDTOs(appointmentRepository.filterByDoctorNameAndPatientId(name, patientId)));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Error fetching appointments");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /** Appointments of a patient filtered by doctor name and by past/future. */
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByDoctorAndCondition(String condition, String name, long patientId) {
        Map<String, Object> response = new HashMap<>();
        Integer status = statusFor(condition);
        if (status == null) {
            response.put("message", "Invalid condition: use 'past' or 'future'");
            return ResponseEntity.badRequest().body(response);
        }
        try {
            response.put("appointments",
                    toDTOs(appointmentRepository.filterByDoctorNameAndPatientIdAndStatus(name, patientId, status)));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Error fetching appointments");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /** The patient identified by the token's email. */
    public ResponseEntity<Map<String, Object>> getPatientDetails(String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            Patient patient = patientRepository.findByEmail(tokenService.extractEmail(token));
            if (patient == null) {
                response.put("message", "Patient not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            response.put("patient", patient);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Error fetching patient details");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private static Integer statusFor(String condition) {
        if (condition == null) {
            return null;
        }
        switch (condition.toLowerCase()) {
            case "past":
                return 1;
            case "future":
                return 0;
            default:
                return null;
        }
    }

    private static List<AppointmentDTO> toDTOs(List<Appointment> appointments) {
        return appointments.stream().map(AppointmentDTO::fromEntity).collect(Collectors.toList());
    }
}
