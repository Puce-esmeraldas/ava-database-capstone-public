package com.project.back_end.config;

import com.project.back_end.models.*;
import com.project.back_end.repo.*;
import com.project.back_end.services.AuthService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("local")
public class LocalData {
    @Bean
    ApplicationRunner seedClinic(AdminRepository admins, DoctorRepository doctors,
            PatientRepository patients, AppointmentRepository appointments, AuthService auth) {
        return args -> {
            String password = auth.encode("ClinicDemo2026!");
            if (admins.findByUsername("admin.demo") == null) {
                Admin admin = new Admin();
                admin.setUsername("admin.demo");
                admin.setPassword(password);
                admins.save(admin);
            }
            Doctor doctor = doctors.findByEmail("doctor@example.test");
            if (doctor == null) {
                doctor = new Doctor();
                doctor.setName("Dra. Elena Vega");
                doctor.setEmail("doctor@example.test");
                doctor.setSpecialty("Cardiologist");
                doctor.setPhone("2025550101");
                doctor.setPassword(password);
                doctor.setAvailableTimes(List.of("09:00-10:00", "11:00-12:00", "15:00-16:00"));
                doctor = doctors.save(doctor);
            }
            Patient patient = patients.findByEmail("patient@example.test");
            if (patient == null) {
                patient = new Patient();
                patient.setName("Mateo Luna");
                patient.setEmail("patient@example.test");
                patient.setPhone("2025550102");
                patient.setAddress("100 Demo Avenue");
                patient.setPassword(password);
                patient = patients.save(patient);
            }
            LocalDateTime today = LocalDate.now().atTime(15, 0);
            if (!appointments.existsByDoctorIdAndPatientIdAndAppointmentTime(doctor.getId(), patient.getId(), today)) {
                Appointment visit = new Appointment();
                visit.setDoctor(doctor);
                visit.setPatient(patient);
                visit.setAppointmentTime(today);
                appointments.save(visit);
            }
        };
    }
}
