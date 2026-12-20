import { createDoctorCard } from "./components/doctorCard.js";
import { filterDoctors, getDoctors, saveDoctor } from "./services/doctorServices.js";

const content = document.getElementById("content");
const search = document.getElementById("searchBar");
const time = document.getElementById("timeFilter");
const specialty = document.getElementById("specialtyFilter");

function render(doctors) {
  content.replaceChildren(...doctors.map(createDoctorCard));
  if (doctors.length === 0) content.textContent = "No doctors found.";
}

let latestRequest = 0;
async function refresh() {
  const request = ++latestRequest;
  const name = search.value.trim();
  const doctors = name || time.value || specialty.value
    ? await filterDoctors(name || null, time.value || null, specialty.value || null)
    : await getDoctors();
  if (request === latestRequest) render(doctors);
}

search.addEventListener("input", refresh);
time.addEventListener("change", refresh);
specialty.addEventListener("change", refresh);
refresh();

window.adminAddDoctor = async function () {
  const field = id => document.getElementById(id).value;
  const specialtySelect = document.getElementById("specialization");
  const doctor = {
    name: field("doctorName").trim(),
    specialty: specialtySelect.value ? specialtySelect.selectedOptions[0].textContent : "",
    email: field("doctorEmail").trim(),
    password: field("doctorPassword"),
    phone: field("doctorPhone").trim(),
    availableTimes: Array.from(document.querySelectorAll("[name=availability]:checked"), input => input.value)
  };
  const result = await saveDoctor(doctor, localStorage.getItem("token"));
  const status = document.getElementById("doctorSaveStatus");
  status.textContent = result.message;
  if (result.success) {
    document.getElementById("modal").style.display = "none";
    search.value = "";
    time.value = "";
    specialty.value = "";
    document.getElementById("directoryStatus").textContent = result.message + " — " + doctor.name;
    await refresh();
  }
};
