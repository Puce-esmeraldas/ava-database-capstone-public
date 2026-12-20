import { openModal } from "../components/modals.js";
import { API_BASE_URL } from "../config/config.js";

document.getElementById("admin").addEventListener("click", () => openModal("adminLogin"));
document.getElementById("doctor").addEventListener("click", () => openModal("doctorLogin"));
document.getElementById("patient").addEventListener("click", () => selectRole("patient"));

async function login(role, field) {
  const identifier = document.getElementById(field).value.trim();
  const password = document.getElementById("password").value;
  try {
    const response = await fetch(API_BASE_URL + "/" + role + "/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ identifier, password })
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.message || "Login failed");
    localStorage.setItem("token", data.token);
    selectRole(role);
  } catch (error) {
    alert(error.message || "Unable to reach the clinic");
  }
}

window.adminLoginHandler = () => login("admin", "username");
window.doctorLoginHandler = () => login("doctor", "email");
