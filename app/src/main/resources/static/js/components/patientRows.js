export function createPatientRow(patient, appointmentId, doctorId) {
  const row = document.createElement("tr");
  const record = document.createElement("a");
  record.textContent = patient.id;
  record.href = "/pages/patientRecord.html?" + new URLSearchParams({ id: patient.id, doctorId });
  row.insertCell().append(record);
  for (const value of [patient.name, patient.phone, patient.email]) {
    row.insertCell().textContent = value;
  }
  const prescription = document.createElement("a");
  prescription.href = "/pages/addPrescription.html?" + new URLSearchParams({
    appointmentId, patientName: patient.name
  });
  prescription.textContent = "Add prescription";
  row.insertCell().append(prescription);
  return row;
}
