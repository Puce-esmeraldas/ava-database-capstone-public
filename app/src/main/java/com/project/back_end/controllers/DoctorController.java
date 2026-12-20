package com.project.back_end.controllers;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Doctor;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.services.AuthService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/doctor")
public class DoctorController {
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final AuthService auth;

    public DoctorController(DoctorRepository doctors, AppointmentRepository appointments, AuthService auth) {
        this.doctors = doctors;
        this.appointments = appointments;
        this.auth = auth;
    }

    @PostMapping({"/login", "/login/"})
    public Map<String, String> login(@RequestBody Login login) {
        Doctor doctor = doctors.findByEmail(login.getIdentifier());
        return auth.login(login, "doctor", doctor == null ? null : doctor.getPassword());
    }

    @GetMapping
    public Map<String, List<Doctor>> list() {
        return Map.of("doctors", doctors.findAll());
    }

    @GetMapping("/filter/{name}/{time}/{specialty}")
    public Map<String, List<Doctor>> filter(@PathVariable String name, @PathVariable String time,
            @PathVariable String specialty) {
        return Map.of("doctors", doctors.findAll().stream()
                .filter(d -> "null".equals(name) || d.getName().toLowerCase(Locale.ROOT)
                        .contains(name.toLowerCase(Locale.ROOT)))
                .filter(d -> "null".equals(specialty) || d.getSpecialty().equalsIgnoreCase(specialty))
                .filter(d -> "null".equals(time) || d.getAvailableTimes().stream().anyMatch(slot -> matchesTime(slot, time)))
                .toList());
    }

    private boolean matchesTime(String slot, String filter) {
        if (slot == null || !slot.matches("\\d{2}:\\d{2}-\\d{2}:\\d{2}")) {
            return false;
        }
        return switch (filter.toUpperCase(Locale.ROOT)) {
            case "AM" -> slot.compareTo("12:00") < 0;
            case "PM" -> slot.compareTo("12:00") >= 0;
            default -> slot.startsWith(filter + "-");
        };
    }

    @PostMapping("/{token}")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> create(@PathVariable String token, @Valid @RequestBody Doctor doctor) {
        auth.require(token, "admin");
        if (doctors.findByEmail(doctor.getEmail()) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        doctor.setId(null);
        doctor.setPassword(auth.encode(doctor.getPassword()));
        doctors.save(doctor);
        return Map.of("message", "Doctor added");
    }

    @DeleteMapping("/{id}/{token}")
    @Transactional
    public Map<String, String> delete(@PathVariable Long id, @PathVariable String token) {
        auth.require(token, "admin");
        if (appointments.existsByDoctorId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Doctor has appointments");
        }
        doctors.deleteById(id);
        return Map.of("message", "Doctor removed");
    }
}
