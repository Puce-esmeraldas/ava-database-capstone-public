package com.project.back_end.services;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.PatientRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.stereotype.Service
public class PatientService {
    private static final Logger LOG = LoggerFactory.getLogger(PatientService.class);

    private final PatientRepository patients;
    private final AppointmentRepository appointments;
    private final TokenService tokens;

    public PatientService(PatientRepository patients, AppointmentRepository appointments, TokenService tokens) {
        this.patients = patients;
        this.appointments = appointments;
        this.tokens = tokens;
    }

    public int createPatient(Patient patient) {
        try {
            patients.save(patient);
            return 1;
        } catch (DataAccessException ex) {
            LOG.error("Could not save patient", ex);
            return 0;
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getPatientAppointment(Long patientId) {
        return appointmentResponse(() -> appointments.findByPatientId(patientId));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByCondition(String condition, Long patientId) {
        Integer status = appointmentStatus(condition);
        if (status == null) {
            return error(HttpStatus.BAD_REQUEST, "Condition must be past or future");
        }
        return appointmentResponse(() ->
                appointments.findByPatient_IdAndStatusOrderByAppointmentTimeAsc(patientId, status));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByDoctor(String doctorName, Long patientId) {
        return appointmentResponse(() -> appointments.filterByDoctorNameAndPatientId(doctorName, patientId));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByDoctorAndCondition(
            String doctorName, String condition, Long patientId) {
        Integer status = appointmentStatus(condition);
        if (status == null) {
            return error(HttpStatus.BAD_REQUEST, "Condition must be past or future");
        }
        return appointmentResponse(() ->
                appointments.filterByDoctorNameAndPatientIdAndStatus(doctorName, patientId, status));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getPatientDetails(String token) {
        try {
            if (!tokens.validateToken(token, "patient")) {
                return error(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
            }
            Patient patient = patients.findByEmail(tokens.extractIdentifier(token));
            if (patient == null) {
                return error(HttpStatus.NOT_FOUND, "Patient not found");
            }
            return ResponseEntity.ok(Map.of("patient", patient));
        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException ex) {
            return error(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        } catch (DataAccessException ex) {
            LOG.error("Could not retrieve patient details", ex);
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Could not retrieve patient details");
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getDoctorPatientAppointments(Long patientId, Long doctorId) {
        return appointmentResponse(() -> appointments.findByPatientIdAndDoctorId(patientId, doctorId));
    }

    private ResponseEntity<Map<String, Object>> appointmentResponse(Supplier<List<Appointment>> query) {
        try {
            List<AppointmentDTO> result = query.get().stream().map(PatientService::toDto).toList();
            return ResponseEntity.ok(Map.of("appointments", result));
        } catch (DataAccessException ex) {
            LOG.error("Could not retrieve patient appointments", ex);
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Could not retrieve appointments");
        }
    }

    private static Integer appointmentStatus(String condition) {
        if ("past".equalsIgnoreCase(condition)) {
            return 1;
        }
        if ("future".equalsIgnoreCase(condition)) {
            return 0;
        }
        return null;
    }

    public static AppointmentDTO toDto(Appointment appointment) {
        Patient patient = appointment.getPatient();
        return new AppointmentDTO(appointment.getId(), appointment.getDoctor().getId(),
                appointment.getDoctor().getName(), patient.getId(), patient.getName(),
                patient.getEmail(), patient.getPhone(), patient.getAddress(),
                appointment.getAppointmentTime(), appointment.getStatus());
    }

    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}
