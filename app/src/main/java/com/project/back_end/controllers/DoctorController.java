package com.project.back_end.controllers;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Doctor;
import com.project.back_end.services.DoctorService;
import com.project.back_end.services.Service;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Doctor endpoints: list, availability, filtering, login and the admin-only
 * add / update / delete operations.
 */
@RestController
@RequestMapping("${api.path}doctor")
public class DoctorController {

    private final DoctorService doctorService;
    private final Service service;

    public DoctorController(DoctorService doctorService, Service service) {
        this.doctorService = doctorService;
        this.service = service;
    }

    /** Free slots of a doctor on a date, for any authenticated user type. */
    @GetMapping("/availability/{user}/{doctorId}/{date}/{token}")
    public ResponseEntity<Map<String, Object>> getDoctorAvailability(@PathVariable String user,
                                                                     @PathVariable Long doctorId,
                                                                     @PathVariable String date,
                                                                     @PathVariable String token) {
        ResponseEntity<Map<String, String>> validation = service.validateToken(token, user);
        Map<String, Object> response = new HashMap<>();
        if (!isValid(validation)) {
            response.putAll(validation.getBody());
            return ResponseEntity.status(validation.getStatusCode()).body(response);
        }
        try {
            response.put("availableTimes", doctorService.getDoctorAvailability(doctorId, LocalDate.parse(date)));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Invalid date, expected yyyy-MM-dd");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /** All doctors. */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getDoctor() {
        Map<String, Object> response = new HashMap<>();
        response.put("doctors", doctorService.getDoctors());
        return ResponseEntity.ok(response);
    }

    /** Admin adds a doctor. */
    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> saveDoctor(@RequestBody @Valid Doctor doctor, @PathVariable String token) {
        ResponseEntity<Map<String, String>> validation = service.validateToken(token, "admin");
        if (!isValid(validation)) {
            return validation;
        }
        Map<String, String> response = new HashMap<>();
        switch (doctorService.saveDoctor(doctor)) {
            case 1:
                response.put("message", "Doctor added to db");
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            case -1:
                response.put("message", "Doctor already exists");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            default:
                response.put("message", "Some internal error occurred");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /** Doctor login with email and password. */
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> doctorLogin(@RequestBody Login login) {
        return doctorService.validateDoctor(login);
    }

    /** Admin updates a doctor. */
    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateDoctor(@RequestBody @Valid Doctor doctor, @PathVariable String token) {
        ResponseEntity<Map<String, String>> validation = service.validateToken(token, "admin");
        if (!isValid(validation)) {
            return validation;
        }
        Map<String, String> response = new HashMap<>();
        switch (doctorService.updateDoctor(doctor)) {
            case 1:
                response.put("message", "Doctor updated");
                return ResponseEntity.ok(response);
            case -1:
                response.put("message", "Doctor not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            default:
                response.put("message", "Some internal error occurred");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /** Admin deletes a doctor and all of their appointments. */
    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> deleteDoctor(@PathVariable long id, @PathVariable String token) {
        ResponseEntity<Map<String, String>> validation = service.validateToken(token, "admin");
        if (!isValid(validation)) {
            return validation;
        }
        Map<String, String> response = new HashMap<>();
        switch (doctorService.deleteDoctor(id)) {
            case 1:
                response.put("message", "Doctor deleted successfully");
                return ResponseEntity.ok(response);
            case -1:
                response.put("message", "Doctor not found with id " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            default:
                response.put("message", "Some internal error occurred");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /** Filter by name, time (AM/PM or a slot) and specialty; "null" means "any". */
    @GetMapping("/filter/{name}/{time}/{speciality}")
    public ResponseEntity<Map<String, Object>> filter(@PathVariable String name, @PathVariable String time,
                                                      @PathVariable String speciality) {
        return ResponseEntity.ok(service.filterDoctor(name, speciality, time));
    }

    private static boolean isValid(ResponseEntity<Map<String, String>> validation) {
        return validation.getBody() != null && validation.getBody().isEmpty();
    }
}
