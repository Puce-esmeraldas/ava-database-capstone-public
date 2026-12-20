package com.project.back_end.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
  public class Appointment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @NotNull
    private Doctor doctor;
    @ManyToOne @NotNull
    private Patient patient;
    @NotNull
    private LocalDateTime appointmentTime;
    private int status;
    public Appointment() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public LocalDateTime getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(LocalDateTime appointmentTime) { this.appointmentTime = appointmentTime; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    @Transient
    public LocalDateTime getEndTime() { return appointmentTime == null ? null : appointmentTime.plusHours(1); }
    @Transient
    public LocalDate getAppointmentDate() { return appointmentTime == null ? null : appointmentTime.toLocalDate(); }
    @Transient
    public LocalTime getAppointmentTimeOnly() { return appointmentTime == null ? null : appointmentTime.toLocalTime(); }
  }
