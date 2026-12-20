package com.project.back_end.controllers;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import com.project.back_end.services.AuthService;
import com.project.back_end.services.PatientService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/patient")
public class PatientController {
    private final PatientRepository patients;
    private final DoctorRepository doctors;
    private final PatientService service;
    private final AuthService auth;

    public PatientController(PatientRepository patients, DoctorRepository doctors,
            PatientService service, AuthService auth) {
        this.patients = patients;
        this.doctors = doctors;
        this.service = service;
        this.auth = auth;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Login login) {
        Patient patient = patients.findByEmail(login.getIdentifier());
        return auth.login(login, "patient", patient == null ? null : patient.getPassword());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody Patient patient) {
        if (patients.findByEmailOrPhone(patient.getEmail(), patient.getPhone()) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone already registered");
        }
        patient.setId(null);
        patient.setPassword(auth.encode(patient.getPassword()));
        if (service.createPatient(patient) != 1) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save patient");
        }
        return Map.of("message", "Patient registered");
    }

    @GetMapping("/{token}")
    public ResponseEntity<Map<String, Object>> details(@PathVariable String token) {
        return service.getPatientDetails(token);
    }

    @GetMapping("/{id}/{role}/{token}")
    public ResponseEntity<Map<String, Object>> appointments(@PathVariable Long id,
            @PathVariable String role, @PathVariable String token) {
        if ("doctor".equals(role)) {
            Long doctorId = doctors.findByEmail(auth.require(token, "doctor")).getId();
            return service.getDoctorPatientAppointments(id, doctorId);
        }
        if (!patient(token).getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return service.getPatientAppointment(id);
    }

    @GetMapping("/filter/{condition}/{name}/{token}")
    public ResponseEntity<Map<String, Object>> filter(@PathVariable String condition,
            @PathVariable String name, @PathVariable String token) {
        Long id = patient(token).getId();
        if ("null".equals(condition)) {
            return "null".equals(name) ? service.getPatientAppointment(id) : service.filterByDoctor(name, id);
        }
        return "null".equals(name) ? service.filterByCondition(condition, id)
                : service.filterByDoctorAndCondition(name, condition, id);
    }

    private Patient patient(String token) {
        return patients.findByEmail(auth.require(token, "patient"));
    }
}
