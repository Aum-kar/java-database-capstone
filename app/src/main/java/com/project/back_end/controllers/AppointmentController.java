package com.project.back_end.controllers;

import com.project.back_end.models.Appointment;
import com.project.back_end.services.AppointmentService;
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
 * CRUD endpoints for appointments. Doctors read their daily list;
 * patients book, update and cancel their own appointments.
 */
@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final Service service;

    public AppointmentController(AppointmentService appointmentService, Service service) {
        this.appointmentService = appointmentService;
        this.service = service;
    }

    /** Doctor view: appointments on a date, optionally filtered by patient name ("null" = all). */
    @GetMapping("/{date}/{patientName}/{token}")
    public ResponseEntity<Map<String, Object>> getAppointments(@PathVariable String date,
                                                               @PathVariable String patientName,
                                                               @PathVariable String token) {
        ResponseEntity<Map<String, String>> validation = service.validateToken(token, "doctor");
        if (!isValid(validation)) {
            return ResponseEntity.status(validation.getStatusCode()).body(new HashMap<>(validation.getBody()));
        }
        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(date);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Invalid date, expected yyyy-MM-dd");
            return ResponseEntity.badRequest().body(error);
        }
        return ResponseEntity.ok(appointmentService.getAppointment(patientName, parsedDate, token));
    }

    /** Patient books an appointment in one of the doctor's free slots. */
    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> bookAppointment(@RequestBody @Valid Appointment appointment,
                                                               @PathVariable String token) {
        ResponseEntity<Map<String, String>> validation = service.validateToken(token, "patient");
        if (!isValid(validation)) {
            return validation;
        }
        Map<String, String> response = new HashMap<>();
        int check = service.validateAppointment(appointment);
        if (check == -1) {
            response.put("message", "Invalid doctor id");
            return ResponseEntity.badRequest().body(response);
        }
        if (check == 0) {
            response.put("message", "Appointment already booked for the given time or time unavailable");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }
        if (appointmentService.bookAppointment(appointment) == 1) {
            response.put("message", "Appointment booked successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
        response.put("message", "Some internal error occurred");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /** Patient moves an appointment to another slot. */
    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateAppointment(@RequestBody @Valid Appointment appointment,
                                                                 @PathVariable String token) {
        ResponseEntity<Map<String, String>> validation = service.validateToken(token, "patient");
        if (!isValid(validation)) {
            return validation;
        }
        return appointmentService.updateAppointment(appointment);
    }

    /** Patient cancels one of their appointments. */
    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> cancelAppointment(@PathVariable long id, @PathVariable String token) {
        ResponseEntity<Map<String, String>> validation = service.validateToken(token, "patient");
        if (!isValid(validation)) {
            return validation;
        }
        return appointmentService.cancelAppointment(id, token);
    }

    private static boolean isValid(ResponseEntity<Map<String, String>> validation) {
        return validation.getBody() != null && validation.getBody().isEmpty();
    }
}
