package com.project.back_end.controllers;

import com.project.back_end.models.Appointment;
import com.project.back_end.models.Prescription;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.services.AuthService;
import com.project.back_end.services.PrescriptionService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/prescription")
public class PrescriptionController {
    private final PrescriptionService prescriptions;
    private final AppointmentRepository appointments;
    private final AuthService auth;

    public PrescriptionController(PrescriptionService prescriptions, AppointmentRepository appointments,
            AuthService auth) {
        this.prescriptions = prescriptions;
        this.appointments = appointments;
        this.auth = auth;
    }

    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> save(@PathVariable String token,
            @Valid @RequestBody Prescription prescription) {
        String doctor = auth.require(token, "doctor");
        Appointment visit = appointment(prescription.getAppointmentId());
        if (!visit.getDoctor().getEmail().equals(doctor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        prescription.setPatientName(visit.getPatient().getName());
        prescription.setId(null);
        return prescriptions.savePrescription(prescription);
    }

    @GetMapping("/{id}/{token}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable Long id, @PathVariable String token) {
        String patient = auth.require(token, "patient");
        if (!appointment(id).getPatient().getEmail().equals(patient)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return prescriptions.getPrescription(id);
    }

    private Appointment appointment(Long id) {
        return appointments.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
