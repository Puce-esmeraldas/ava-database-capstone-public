# Smart Clinic Schema Design

## MySQL Database Design
The relational schema stores users and appointments. IDs are referenced by MongoDB documents; credentials are not stored in plain text.

### Table: patients
`id BIGINT` PRIMARY KEY AUTO_INCREMENT; `first_name VARCHAR(100)` and `last_name VARCHAR(100)` NOT NULL.
`email VARCHAR(255)` NOT NULL UNIQUE; `password_hash VARCHAR(255)` NOT NULL; `phone VARCHAR(30)` and `date_of_birth DATE` NULL; `active BOOLEAN` NOT NULL DEFAULT TRUE.

### Table: doctors
`id BIGINT` PRIMARY KEY AUTO_INCREMENT; `first_name VARCHAR(100)` and `last_name VARCHAR(100)` NOT NULL.
`email VARCHAR(255)` NOT NULL UNIQUE; `password_hash VARCHAR(255)` and `specialization VARCHAR(120)` NOT NULL; `phone VARCHAR(30)` NULL; `active BOOLEAN` NOT NULL DEFAULT TRUE.

### Table: administrators
`id BIGINT` PRIMARY KEY AUTO_INCREMENT; `name VARCHAR(200)` NOT NULL; `email VARCHAR(255)` NOT NULL UNIQUE; `password_hash VARCHAR(255)` NOT NULL.

### Table: appointments
`id BIGINT` PRIMARY KEY AUTO_INCREMENT; `patient_id BIGINT` NOT NULL REFERENCES patients(id); `doctor_id BIGINT` NOT NULL REFERENCES doctors(id).
`start_time DATETIME` NOT NULL (UTC); `end_time DATETIME` NOT NULL; `status ENUM('scheduled','completed','cancelled')` NOT NULL DEFAULT 'scheduled'.
FOREIGN KEYs restrict deletion of referenced patients and doctors. Index `(doctor_id, start_time)` and `(patient_id, start_time)`. Enforce one-hour slots and prevent overlapping bookings for a doctor transactionally.

### Table: doctor_unavailability
`id BIGINT` PRIMARY KEY AUTO_INCREMENT; `doctor_id BIGINT` NOT NULL REFERENCES doctors(id); `start_time DATETIME` and `end_time DATETIME` NOT NULL (UTC).
Check `end_time > start_time`; index `(doctor_id, start_time)`. Booking validation rejects overlaps with unavailable intervals.

## MongoDB Collection Design
Flexible documents store visit notes, prescription metadata, feedback and attachment references. MySQL remains the source of truth for identities and bookings.

### Collection: medical_records
`_id` ObjectId; `patientId`, `doctorId`, `appointmentId` integers referencing MySQL IDs; `visitDate` date; `notes` and `diagnosis` strings; `prescriptions` and `attachments` arrays of objects.

Example (synthetic):
```json
{"_id":{"$oid":"64a000000000000000000001"},"patientId":1,"doctorId":2,"appointmentId":10,"visitDate":{"$date":"2026-01-15T10:00:00Z"},
"notes":"Routine visit","diagnosis":"Example","prescriptions":[{"medication":"Example","instructions":"As directed"}],"attachments":[{"name":"report.pdf","storageKey":"example/report.pdf"}]}
```

### Collection: patient_feedback
`_id` ObjectId; `patientId`, `doctorId` and `appointmentId` integer references; `rating` integer from 1 to 5; `comment` string; `createdAt` date.
Validate referenced IDs in the service. Index medical records by `(patientId, visitDate)` and feedback by `doctorId`. Restrict clinical data to authorized roles and protect attachment storage.

Example feedback (synthetic):
```json
{"_id":{"$oid":"64a000000000000000000002"},"patientId":1,"doctorId":2,"appointmentId":10,"rating":5,"comment":"Thank you","createdAt":{"$date":"2026-01-15T12:00:00Z"},"tags":["communication"],"metadata":{"source":"portal"}}
```

### Design rationale
MySQL constraints preserve relationships and appointment history; deactivation avoids deleting referenced users. Validate email and phone formats in the service and reject scheduling conflicts.
MongoDB stores IDs rather than full patient objects to reduce duplication. Optional tags and metadata can evolve; prescriptions in medical records are linked to an appointment.
