package com.project.back_end.services;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Admin;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Shared service: token validation, admin and patient authentication,
 * doctor filtering and appointment validation used by every controller.
 */
@org.springframework.stereotype.Service
public class Service {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private final TokenService tokenService;
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public Service(TokenService tokenService, AdminRepository adminRepository, DoctorRepository doctorRepository,
                   PatientRepository patientRepository, DoctorService doctorService, PatientService patientService) {
        this.tokenService = tokenService;
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    /**
     * Validates a token for a user type. The body is empty when the token is valid;
     * otherwise it carries an error message with HTTP 401.
     */
    public ResponseEntity<Map<String, String>> validateToken(String token, String user) {
        Map<String, String> response = new HashMap<>();
        if (!tokenService.validateToken(token, user)) {
            response.put("message", "Token is invalid or expired");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        return ResponseEntity.ok(response);
    }

    /** Admin login: checks username and password, returns a token. */
    public ResponseEntity<Map<String, String>> validateAdmin(Admin receivedAdmin) {
        Map<String, String> response = new HashMap<>();
        try {
            Admin admin = receivedAdmin.getUsername() == null ? null
                    : adminRepository.findByUsername(receivedAdmin.getUsername());
            if (admin == null || receivedAdmin.getPassword() == null
                    || !receivedAdmin.getPassword().equals(admin.getPassword())) {
                response.put("message", "Invalid username or password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            response.put("token", tokenService.generateToken(admin.getUsername()));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Some internal error occurred");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Filters doctors by any combination of name, specialty and time
     * ("AM"/"PM" or an explicit slot). Path variables arrive as the string "null" when unset.
     */
    public Map<String, Object> filterDoctor(String name, String specialty, String time) {
        name = clean(name);
        specialty = clean(specialty);
        time = clean(time);

        if (name != null && specialty != null && time != null) {
            return doctorService.filterDoctorsByNameSpecilityandTime(name, specialty, time);
        }
        if (name != null && specialty != null) {
            return doctorService.filterDoctorByNameAndSpecility(name, specialty);
        }
        if (name != null && time != null) {
            return doctorService.filterDoctorByNameAndTime(name, time);
        }
        if (specialty != null && time != null) {
            return doctorService.filterDoctorByTimeAndSpecility(specialty, time);
        }
        if (name != null) {
            return doctorService.findDoctorByName(name);
        }
        if (specialty != null) {
            return doctorService.filterDoctorBySpecility(specialty);
        }
        if (time != null) {
            return doctorService.filterDoctorsByTime(time);
        }
        Map<String, Object> all = new HashMap<>();
        all.put("doctors", doctorService.getDoctors());
        return all;
    }

    /**
     * 1 = the requested time is one of the doctor's free slots that day,
     * 0 = the slot is unavailable, -1 = the doctor does not exist.
     */
    public int validateAppointment(Appointment appointment) {
        if (appointment.getDoctor() == null || appointment.getDoctor().getId() == null) {
            return -1;
        }
        Optional<Doctor> doctor = doctorRepository.findById(appointment.getDoctor().getId());
        if (doctor.isEmpty()) {
            return -1;
        }
        LocalDateTime time = appointment.getAppointmentTime();
        if (time == null) {
            return 0;
        }
        List<String> available = doctorService.getDoctorAvailability(doctor.get().getId(), time.toLocalDate());
        String requestedStart = time.toLocalTime().format(HH_MM);
        boolean free = available.stream().anyMatch(slot -> slot.split("-")[0].trim().equals(requestedStart));
        return free ? 1 : 0;
    }

    /** True when no patient with the same email or phone exists yet. */
    public boolean validatePatient(Patient patient) {
        try {
            return patientRepository.findByEmailOrPhone(patient.getEmail(), patient.getPhone()) == null;
        } catch (Exception e) {
            // More than one existing record matched: the patient certainly exists.
            return false;
        }
    }

    /** Patient login: checks email and password, returns a token. */
    public ResponseEntity<Map<String, String>> validatePatientLogin(Login login) {
        Map<String, String> response = new HashMap<>();
        try {
            Patient patient = login.getEmail() == null ? null : patientRepository.findByEmail(login.getEmail());
            if (patient == null || login.getPassword() == null || !login.getPassword().equals(patient.getPassword())) {
                response.put("message", "Invalid email or password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            response.put("token", tokenService.generateToken(patient.getEmail()));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Some internal error occurred");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Filters the appointments of the patient identified by the token by
     * condition ("past"/"future") and/or doctor name; both optional.
     */
    public ResponseEntity<Map<String, Object>> filterPatient(String condition, String name, String token) {
        condition = clean(condition);
        name = clean(name);
        Map<String, Object> response = new HashMap<>();
        Patient patient;
        try {
            patient = patientRepository.findByEmail(tokenService.extractEmail(token));
        } catch (Exception e) {
            patient = null;
        }
        if (patient == null) {
            response.put("message", "Patient not found for this token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        if (condition != null && name != null) {
            return patientService.filterByDoctorAndCondition(condition, name, patient.getId());
        }
        if (condition != null) {
            return patientService.filterByCondition(condition, patient.getId());
        }
        if (name != null) {
            return patientService.filterByDoctor(name, patient.getId());
        }
        return patientService.getPatientAppointment(patient.getId(), token);
    }

    private static String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() || trimmed.equalsIgnoreCase("null") ? null : trimmed;
    }
}
