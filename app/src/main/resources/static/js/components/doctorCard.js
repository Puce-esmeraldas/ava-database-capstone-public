import { getPatientData } from "../services/patientServices.js";

export function createDoctorCard(doctor) {
  const card = document.createElement("div");
  card.classList.add("doctor-card");
  const info = document.createElement("div");
  info.classList.add("doctor-info");
  const name = document.createElement("h3");
  name.textContent = doctor.name || "";
  info.appendChild(name);
  const specialty = document.createElement("p");
  specialty.textContent = doctor.specialty || doctor.specialization || "";
  info.appendChild(specialty);
  const email = document.createElement("p");
  email.textContent = doctor.email || "";
  info.appendChild(email);
  const availability = document.createElement("p");
  availability.textContent = (doctor.availableTimes || []).join(", ");
  info.appendChild(availability);
  const actions = document.createElement("div");
  actions.classList.add("card-actions");
  const role = localStorage.getItem("userRole");
  if (role === "admin") {
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = "Delete";
    button.addEventListener("click", async () => {
      if (!window.confirm("Delete this doctor?")) return;
      try {
        const { deleteDoctor } = await import("../services/doctorServices.js");
        const result = await deleteDoctor(doctor.id, localStorage.getItem("token"));
        if (result.success) card.remove();
        else alert(result.message || "Unable to delete doctor.");
      } catch (error) {
        console.error(error);
        alert("Unable to delete doctor.");
      }
    });
    actions.appendChild(button);
  } else if (role === "patient" || role === "loggedPatient") {
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = "Book Now";
    button.addEventListener("click", async (event) => {
      if (role === "patient") {
        alert("Patient needs to login first.");
        return;
      }
      const patient = await getPatientData(localStorage.getItem("token"));
      if (!patient) {
        alert("Please log in before booking.");
        return;
      }
      const { showBookingOverlay } = await import("../loggedPatient.js");
      showBookingOverlay(event, doctor, patient);
    });
    actions.appendChild(button);
  }
  card.append(info, actions);
  return card;
}
