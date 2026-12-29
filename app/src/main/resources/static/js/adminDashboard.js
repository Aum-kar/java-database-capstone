
import { openModal } from "./components/modals.js";
import { getDoctors, filterDoctors, saveDoctor } from "./services/doctorServices.js";
import { createDoctorCard } from "./components/doctorCard.js";

// Open Add Doctor modal
document.addEventListener("DOMContentLoaded", () => {
  const addDocBtn = document.getElementById("addDocBtn");

  if (addDocBtn) {
    addDocBtn.addEventListener("click", () => {
      openModal("addDoctor");
    });
  }

  // Load all doctors when the page loads
  loadDoctorCards();

  // Attach search and filter event listeners
  const searchBar = document.getElementById("searchBar");
  const filterTime = document.getElementById("filterTime");
  const filterSpecialty = document.getElementById("filterSpecialty");

  if (searchBar) {
    searchBar.addEventListener("input", filterDoctorsOnChange);
  }

  if (filterTime) {
    filterTime.addEventListener("change", filterDoctorsOnChange);
  }

  if (filterSpecialty) {
    filterSpecialty.addEventListener("change", filterDoctorsOnChange);
  }
});

// Fetch and display all doctors
async function loadDoctorCards() {
  try {
    const doctors = await getDoctors();
    renderDoctorCards(doctors);
  } catch (error) {
    console.error("Error loading doctor cards:", error);
  }
}

// Filter doctors based on search and dropdown values
async function filterDoctorsOnChange() {
  try {
    const name = document.getElementById("searchBar")?.value.trim() || null;
    const time = document.getElementById("filterTime")?.value || null;
    const specialty = document.getElementById("filterSpecialty")?.value || null;

    const response = await filterDoctors(name, time, specialty);
    const doctors = response.doctors || [];

    if (doctors.length > 0) {
      renderDoctorCards(doctors);
    } else {
      const contentDiv = document.getElementById("content");
      contentDiv.innerHTML = "<p>No doctors found with the given filters.</p>";
    }
  } catch (error) {
    console.error("Error filtering doctors:", error);
    alert("Error filtering doctors. Please try again.");
  }
}

// Render a list of doctor cards
function renderDoctorCards(doctors) {
  const contentDiv = document.getElementById("content");

  contentDiv.innerHTML = "";

  doctors.forEach(doctor => {
    const doctorCard = createDoctorCard(doctor);
    contentDiv.appendChild(doctorCard);
  });
}

// Add a new doctor
async function adminAddDoctor() {
  // Collect doctor form values
  const name = document.getElementById("doctorName").value;
  const email = document.getElementById("doctorEmail").value;
  const phone = document.getElementById("doctorPhone").value;
  const password = document.getElementById("doctorPassword").value;
  const specialty = document.getElementById("specialization").value;

  // Collect selected availability times
  const availability = Array.from(
    document.querySelectorAll('input[name="availability"]:checked')
  ).map(checkbox => checkbox.value);

  // Retrieve authentication token
  const token = localStorage.getItem("token");

  if (!token) {
    alert("Authentication token not found. Please log in again.");
    return;
  }

  // Build doctor object
  const doctor = {
    name,
    email,
    phone,
    password,
    specialty,
    availableTime: availability.join(",")
  };

  try {
    // Save doctor using the service
    const response = await saveDoctor(doctor, token);

    if (response.success) {
      alert("Doctor added successfully!");

      // Close the modal
      document.getElementById("modal").style.display = "none";

      // Reload the page
      window.location.reload();
    } else {
      alert(response.message || "Failed to add doctor.");
    }
  } catch (error) {
    console.error("Error adding doctor:", error);
    alert("An error occurred while adding the doctor.");
  }
}

// Make adminAddDoctor accessible to modals.js
window.adminAddDoctor = adminAddDoctor;
