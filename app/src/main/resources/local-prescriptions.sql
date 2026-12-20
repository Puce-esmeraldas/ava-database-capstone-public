CREATE TABLE IF NOT EXISTS local_prescription (
    appointment_id BIGINT PRIMARY KEY,
    patient_name VARCHAR(100) NOT NULL,
    medication VARCHAR(100) NOT NULL,
    dosage VARCHAR(20) NOT NULL,
    doctor_notes VARCHAR(200)
);
