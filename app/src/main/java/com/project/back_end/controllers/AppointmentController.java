package com.project.back_end.controllers;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import com.project.back_end.services.AuthService;
import com.project.back_end.services.PatientService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {
    private final AppointmentRepository appointments;
    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final AuthService auth;

    public AppointmentController(AppointmentRepository appointments, DoctorRepository doctors,
            PatientRepository patients, AuthService auth) {
        this.appointments = appointments;
        this.doctors = doctors;
        this.patients = patients;
        this.auth = auth;
    }

    @GetMapping("/{date}/{name}/{token}")
    @Transactional(readOnly = true)
    public Map<String, List<AppointmentDTO>> daily(@PathVariable LocalDate date,
            @PathVariable String name, @PathVariable String token) {
        Long doctorId = doctors.findByEmail(auth.require(token, "doctor")).getId();
        List<Appointment> result = appointments
                .findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
                        doctorId, "null".equals(name) ? "" : name, date.atStartOfDay(), date.atTime(java.time.LocalTime.MAX));
        return Map.of("appointments", result.stream().map(PatientService::toDto).toList());
    }

    @PostMapping("/{token}")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Map<String, String> book(@PathVariable String token, @RequestBody Appointment request) {
        return save(token, request, new Appointment());
    }

    @PutMapping("/{token}")
    @Transactional
    public Map<String, String> reschedule(@PathVariable String token, @RequestBody Appointment request) {
        Patient patient = patients.findByEmail(auth.require(token, "patient"));
        if (request.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointment ID required");
        }
        Appointment visit = appointments.findById(request.getId())
                .filter(a -> a.getPatient().getId().equals(patient.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (visit.getStatus() != 0 || !visit.getAppointmentTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Appointment cannot be rescheduled");
        }
        return save(token, request, visit);
    }

    private Map<String, String> save(String token, Appointment request, Appointment visit) {
        Patient patient = patients.findByEmail(auth.require(token, "patient"));
        LocalDateTime time = request.getAppointmentTime();
        if (time == null || !time.isAfter(LocalDateTime.now()) || time.getSecond() != 0 || time.getNano() != 0
                || request.getDoctor() == null || request.getDoctor().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A doctor and a future time are required");
        }
        Doctor doctor = doctors.lockById(request.getDoctor().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
        String start = time.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        if (doctor.getAvailableTimes().stream().noneMatch(slot -> slot.startsWith(start + "-"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Time is outside the doctor's schedule");
        }
        if (appointments.findByDoctorIdAndAppointmentTime(doctor.getId(), time).stream()
                .anyMatch(a -> !a.getId().equals(visit.getId()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Time is already booked");
        }
        visit.setDoctor(doctor);
        visit.setPatient(patient);
        visit.setAppointmentTime(time);
        appointments.save(visit);
        return Map.of("message", "Appointment saved");
    }
}
