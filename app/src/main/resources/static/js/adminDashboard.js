// adminDashboard.js
// Admin dashboard: list, filter, add and delete doctors.
import { openModal } from "./components/modals.js";
import { getDoctors, filterDoctors, saveDoctor } from "./services/doctorServices.js";
import { createDoctorCard } from "./components/doctorCard.js";

// Expose the modal opener for the header button rendered by header.js
window.openModal = openModal;

const addDocBtn = document.getElementById("addDocBtn");
if (addDocBtn) {
  addDocBtn.addEventListener("click", () => openModal("addDoctor"));
}

if (document.readyState === "loading") {
  document.addEventListener("DOMContentLoaded", loadDoctorCards);
} else {
  loadDoctorCards();
}

// Fetch every doctor and render one card each
async function loadDoctorCards() {
  try {
    const doctors = await getDoctors();
    renderDoctorCards(doctors);
  } catch (error) {
    console.error("Failed to load doctors:", error);
  }
}

// Search bar and filters
document.getElementById("searchBar").addEventListener("input", filterDoctorsOnChange);
document.getElementById("filterTime").addEventListener("change", filterDoctorsOnChange);
document.getElementById("filterSpecialty").addEventListener("change", filterDoctorsOnChange);

async function filterDoctorsOnChange() {
  const searchBar = document.getElementById("searchBar").value.trim();
  const filterTime = document.getElementById("filterTime").value;
  const filterSpecialty = document.getElementById("filterSpecialty").value;

  const name = searchBar.length > 0 ? searchBar : null;
  const time = filterTime.length > 0 ? filterTime : null;
  const specialty = filterSpecialty.length > 0 ? filterSpecialty : null;

  try {
    const response = await filterDoctors(name, time, specialty);
    const doctors = response.doctors || [];
    const contentDiv = document.getElementById("content");
    if (doctors.length > 0) {
      renderDoctorCards(doctors);
    } else {
      contentDiv.innerHTML = "<p>No doctors found with the given filters.</p>";
    }
  } catch (error) {
    console.error("Failed to filter doctors:", error);
    alert("An error occurred while filtering doctors.");
  }
}

// Render a list of doctors into the content area
function renderDoctorCards(doctors) {
  const contentDiv = document.getElementById("content");
  contentDiv.innerHTML = "";
  doctors.forEach((doctor) => {
    contentDiv.appendChild(createDoctorCard(doctor));
  });
}

// Called by the Add Doctor modal's Save button (see components/modals.js)
window.adminAddDoctor = async function () {
  const name = document.getElementById("doctorName").value.trim();
  const specialty = document.getElementById("specialization").value;
  const email = document.getElementById("doctorEmail").value.trim();
  const password = document.getElementById("doctorPassword").value;
  const phone = document.getElementById("doctorPhone").value.trim();
  const availableTimes = Array.from(document.querySelectorAll('input[name="availability"]:checked'))
    .map((checkbox) => checkbox.value);

  const token = localStorage.getItem("token");
  if (!token) {
    alert("Admin session not found. Please log in again.");
    return;
  }

  const doctor = { name, specialty, email, password, phone, availableTimes };

  const { success, message } = await saveDoctor(doctor, token);
  if (success) {
    alert(message || "Doctor added successfully");
    document.getElementById("modal").style.display = "none";
    loadDoctorCards();
  } else {
    alert("Failed to add doctor: " + message);
  }
};
