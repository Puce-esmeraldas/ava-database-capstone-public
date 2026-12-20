import { getAllAppointments } from "./services/appointmentRecordService.js";
import { createPatientRow } from "./components/patientRows.js";

const date = document.getElementById("datePicker");
const search = document.getElementById("searchBar");
const body = document.getElementById("patientTableBody");
let latestRequest = 0;

function today() {
  const now = new Date();
  return new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
}

function showMessage(message) {
  body.replaceChildren();
  const cell = body.insertRow().insertCell();
  cell.colSpan = 5;
  cell.textContent = message;
}

async function refresh() {
  const request = ++latestRequest;
  if (!date.value) {
    showMessage("Select a date.");
    return;
  }
  try {
    const { appointments } = await getAllAppointments(date.value, search.value.trim() || "null",
      localStorage.getItem("token"));
    if (request !== latestRequest) return;
    if (!appointments.length) {
      showMessage("No appointments for this date.");
      return;
    }
    body.replaceChildren(...appointments.map(appointment => createPatientRow({
      id: appointment.patientId, name: appointment.patientName,
      phone: appointment.patientPhone, email: appointment.patientEmail
    }, appointment.id, appointment.doctorId)));
  } catch {
    if (request === latestRequest) showMessage("Unable to load appointments. Sign in again if your session expired.");
  }
}

date.value = today();
date.addEventListener("change", refresh);
search.addEventListener("input", refresh);
document.getElementById("todayButton").addEventListener("click", () => {
  date.value = today();
  refresh();
});
refresh();
