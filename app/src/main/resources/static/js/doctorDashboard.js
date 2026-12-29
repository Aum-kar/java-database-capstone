
import { getAllAppointments } from "./services/appointmentRecordService.js";
import { createPatientRow } from "./components/patientRows.js";

// Get the table body
const patientTableBody = document.getElementById("patientTableBody");

// Initialize selected date
let selectedDate = new Date().toLocaleDateString("en-CA");

// Get authentication token
const token = localStorage.getItem("token");

// Initialize patient name filter
let patientName = null;

// Search bar event listener
const searchBar = document.getElementById("searchBar");

if (searchBar) {
  searchBar.addEventListener("input", () => {
    const searchValue = searchBar.value.trim();

    if (searchValue) {
      patientName = searchValue;
    } else {
      patientName = "null";
    }

    loadAppointments();
  });
}

// Today's appointments button
const todayButton = document.getElementById("todayButton");

if (todayButton) {
  todayButton.addEventListener("click", () => {
    selectedDate = new Date().toLocaleDateString("en-CA");

    const datePicker = document.getElementById("datePicker");

    if (datePicker) {
      datePicker.value = selectedDate;
    }

    loadAppointments();
  });
}

// Date picker event listener
const datePicker = document.getElementById("datePicker");

if (datePicker) {
  datePicker.addEventListener("change", () => {
    selectedDate = datePicker.value;
    loadAppointments();
  });
}

// Load and display appointments
async function loadAppointments() {
  try {
    // Fetch appointments from the backend
    const appointments = await getAllAppointments(
      selectedDate,
      patientName,
      token
    );

    // Clear existing table rows
    patientTableBody.innerHTML = "";

    // Display message if no appointments are found
    if (!appointments || appointments.length === 0) {
      patientTableBody.innerHTML = `
        <tr>
          <td colspan="5">No Appointments found for today.</td>
        </tr>
      `;
      return;
    }

    // Render appointment rows
    appointments.forEach(appointment => {
      // Construct patient object
      const patient = {
        id: appointment.patientId,
        name: appointment.patientName,
        phone: appointment.patientPhone,
        email: appointment.patientEmail
      };

      // Create patient row
      const row = createPatientRow(
        patient,
        appointment.id,
        appointment.doctorId
      );

      // Append row to table
      patientTableBody.appendChild(row);
    });

  } catch (error) {
    console.error("Error loading appointments:", error);

    patientTableBody.innerHTML = `
      <tr>
        <td colspan="5">Error loading appointments. Try again later.</td>
      </tr>
    `;
  }
}

// Initialize dashboard when DOM is fully loaded
document.addEventListener("DOMContentLoaded", () => {
  if (typeof renderContent === "function") {
    renderContent();
  }

  // Set today's date in the date picker
  const datePicker = document.getElementById("datePicker");

  if (datePicker) {
    datePicker.value = selectedDate;
  }

  // Load today's appointments
  loadAppointments();
});
