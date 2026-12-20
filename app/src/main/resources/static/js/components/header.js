function openHeaderModal(type) { import('/js/components/modals.js').then(({ openModal }) => openModal(type)).catch(console.error); }
function logout() { localStorage.removeItem('token'); localStorage.removeItem('userRole'); localStorage.removeItem('patientId'); window.location.href = '/'; }
function logoutPatient() { localStorage.removeItem('token'); localStorage.removeItem('patientId'); localStorage.setItem('userRole', 'patient'); window.location.href = '/pages/patientDashboard.html'; }
function renderHeader() {
const target = document.getElementById('header'); if (!target) return;
const home = location.pathname === '/' || location.pathname === '/index.html';
if (home) { localStorage.removeItem('userRole'); localStorage.removeItem('token'); }
const role = localStorage.getItem('userRole'); const token = localStorage.getItem('token');
if (!home && ['loggedPatient', 'admin', 'doctor'].includes(role) && !token) { localStorage.removeItem('userRole'); alert('Session expired or invalid login. Please log in again.'); location.href = '/'; return; }
let actions = '';
if (!home && role === 'admin') actions = '<button id="addDoctor" class="adminBtn">Add Doctor</button><button id="logout" class="adminBtn">Logout</button>';
else if (!home && role === 'doctor') actions = '<button id="doctorHome" class="adminBtn">Home</button><button id="logout" class="adminBtn">Logout</button>';
else if (!home && role === 'patient') actions = '<button id="patientLogin" class="adminBtn">Login</button><button id="patientSignup" class="adminBtn">Sign Up</button>';
else if (!home && role === 'loggedPatient') actions = '<button id="patientHome" class="adminBtn">Home</button><button id="patientAppointments" class="adminBtn">Appointments</button><button id="logoutPatient" class="adminBtn">Logout</button>';
target.innerHTML = '<header class="header"><a class="logo-link" href="/"><img class="logo-img" src="/assets/images/logo/logo.png" alt="Hospital CMS"><span class="logo-title">Hospital CMS</span></a><nav>' + actions + '</nav></header>';
const bind = (id, fn) => { const el = document.getElementById(id); if (el) el.addEventListener('click', fn); };
bind('addDoctor', () => openHeaderModal('addDoctor')); bind('patientLogin', () => openHeaderModal('patientLogin')); bind('patientSignup', () => openHeaderModal('patientSignup'));
bind('logout', logout); bind('logoutPatient', logoutPatient); bind('doctorHome', () => { if (typeof selectRole === 'function') selectRole('doctor'); else location.href = '/'; });
bind('patientHome', () => { location.href = '/pages/loggedPatientDashboard.html'; }); bind('patientAppointments', () => { location.href = '/pages/patientAppointments.html'; });
}
renderHeader();
