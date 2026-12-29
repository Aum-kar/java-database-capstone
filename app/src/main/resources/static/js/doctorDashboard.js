// doctorDashboard.js
// Doctor dashboard: the day's appointments, searchable by patient name and by date.
import { getAllAppointments } from "./services/appointmentRecordService.js";
import { createPatientRow } from "./components/patientRows.js";

const tableBody = document.getElementById("patientTableBody");
const token = localStorage.getItem("token");
let selectedDate = todayAsString();
let patientName = null;

const datePicker = document.getElementById("datePicker");
if (datePicker) datePicker.value = selectedDate;

// Search by patient name
document.getElementById("searchBar").addEventListener("input", (e) => {
  const value = e.target.value.trim();
  patientName = value.length > 0 ? value : null;
  loadAppointments();
});

// Back to today's appointments
document.getElementById("todayButton").addEventListener("click", () => {
  selectedDate = todayAsString();
  if (datePicker) datePicker.value = selectedDate;
  loadAppointments();
});

// Any other date
if (datePicker) {
  datePicker.addEventListener("change", (e) => {
    if (e.target.value) {
      selectedDate = e.target.value;
      loadAppointments();
    }
  });
}

// Fetch the appointments for the selected date (and optional patient name) and render the table
async function loadAppointments() {
  try {
    const response = await getAllAppointments(selectedDate, patientName || "null", token);
    const appointments = response.appointments || [];
    tableBody.innerHTML = "";

    if (appointments.length === 0) {
      tableBody.innerHTML = `<tr><td colspan="5" class="noPatientRecord">No Appointments found for ${selectedDate}.</td></tr>`;
      return;
    }

    appointments.forEach((appointment) => {
      const patient = {
        id: appointment.patientId,
        name: appointment.patientName,
        phone: appointment.patientPhone,
        email: appointment.patientEmail
      };
      tableBody.appendChild(createPatientRow(patient, appointment.id, appointment.doctorId));
    });
  } catch (error) {
    console.error("Error loading appointments:", error);
    tableBody.innerHTML = `<tr><td colspan="5" class="noPatientRecord">Error loading appointments. Try again later.</td></tr>`;
  }
}

function todayAsString() {
  const d = new Date();
  const month = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${d.getFullYear()}-${month}-${day}`;
}

if (document.readyState === "loading") {
  document.addEventListener("DOMContentLoaded", () => {
    if (typeof renderContent === "function") renderContent();
    loadAppointments();
  });
} else {
  loadAppointments();
}
