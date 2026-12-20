package com.project.back_end.services;

import com.project.back_end.models.Prescription;
import com.project.back_end.repo.PrescriptionRepository;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;

@org.springframework.stereotype.Service
public class PrescriptionService {
    private final PrescriptionRepository mongo;
    private final JdbcClient jdbc;

    public PrescriptionService(ObjectProvider<PrescriptionRepository> mongo, JdbcClient jdbc) {
        this.mongo = mongo.getIfAvailable();
        this.jdbc = jdbc;
    }

    public ResponseEntity<Map<String, String>> savePrescription(Prescription prescription) {
        try {
            if (mongo == null) {
                jdbc.sql("""
                        INSERT INTO local_prescription
                            (appointment_id, patient_name, medication, dosage, doctor_notes)
                        VALUES (?, ?, ?, ?, ?)
                        """).params(prescription.getAppointmentId(), prescription.getPatientName(),
                                prescription.getMedication(), prescription.getDosage(),
                                prescription.getDoctorNotes()).update();
            } else {
                if (!mongo.findByAppointmentId(prescription.getAppointmentId()).isEmpty()) {
                    return duplicate();
                }
                mongo.save(prescription);
            }
        } catch (DuplicateKeyException ex) {
            return duplicate();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Prescription saved"));
    }

    public ResponseEntity<Map<String, Object>> getPrescription(Long id) {
        List<Prescription> items = mongo == null
                ? jdbc.sql("SELECT * FROM local_prescription WHERE appointment_id = ?")
                        .param(id).query(Prescription.class).list()
                : mongo.findByAppointmentId(id);
        if (items.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Prescription not found"));
        }
        return ResponseEntity.ok(Map.of("prescription", items.get(0)));
    }

    private ResponseEntity<Map<String, String>> duplicate() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Prescription already exists"));
    }
}
