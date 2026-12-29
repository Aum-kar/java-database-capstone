/*
Import the overlay function for booking appointments from loggedPatient.js

  Import the deleteDoctor API function to remove doctors (admin role) from docotrServices.js

  Import function to fetch patient details (used during booking) from patientServices.js

  Function to create and return a DOM element for a single doctor card
    Create the main container for the doctor card
    Retrieve the current user role from localStorage
    Create a div to hold doctor information
    Create and set the doctor’s name
    Create and set the doctor's specialization
    Create and set the doctor's email
    Create and list available appointment times
    Append all info elements to the doctor info container
    Create a container for card action buttons
    === ADMIN ROLE ACTIONS ===
      Create a delete button
      Add click handler for delete button
     Get the admin token from localStorage
        Call API to delete the doctor
        Show result and remove card if successful
      Add delete button to actions container
   
    === PATIENT (NOT LOGGED-IN) ROLE ACTIONS ===
      Create a book now button
      Alert patient to log in before booking
      Add button to actions container
  
    === LOGGED-IN PATIENT ROLE ACTIONS === 
      Create a book now button
      Handle booking logic for logged-in patient   
        Redirect if token not available
        Fetch patient data with token
        Show booking overlay UI with doctor and patient info
      Add button to actions container
   
  Append doctor info and action buttons to the car
  Return the complete doctor card element
*/


import { showBookingOverlay } from '../loggedPatient.js';
import { deleteDoctor } from '../services/doctorServices.js';
import { getPatientData } from '../services/patientServices.js';

export function createDoctorCard(doctor) {

    // Create the main doctor card
    const card = document.createElement("div");
    card.classList.add("doctor-card");

    // Retrieve current user role
    const role = localStorage.getItem("role");

    // Doctor information container
    const doctorInfo = document.createElement("div");
    doctorInfo.classList.add("doctor-info");

    // Doctor name
    const name = document.createElement("h3");
    name.textContent = doctor.name;

    // Doctor specialization
    const specialization = document.createElement("p");
    specialization.textContent = `Specialization: ${doctor.specialty}`;

    // Doctor email
    const email = document.createElement("p");
    email.textContent = `Email: ${doctor.email}`;

    // Available appointment times
    const availability = document.createElement("p");
    availability.textContent =
        `Available Times: ${doctor.availableTimes.join(", ")}`;

    // Append doctor details
    doctorInfo.appendChild(name);
    doctorInfo.appendChild(specialization);
    doctorInfo.appendChild(email);
    doctorInfo.appendChild(availability);

    // Action buttons container
    const actions = document.createElement("div");
    actions.classList.add("doctor-actions");


    // ========== ADMIN ROLE ACTIONS ==========
    if (role === "admin") {

        const deleteButton = document.createElement("button");
        deleteButton.textContent = "Delete Doctor";

        deleteButton.addEventListener("click", async () => {

            const token = localStorage.getItem("token");

            const { success, message } =
                await deleteDoctor(doctor.id, token);

            if (success) {
                alert("Doctor deleted successfully!");
                card.remove();
            } else {
                alert("Failed to delete doctor: " + message);
            }
        });

        actions.appendChild(deleteButton);
    }


    // ========== PATIENT (NOT LOGGED-IN) ROLE ACTIONS ==========
    else if (role === "patient" || !role) {

        const bookButton = document.createElement("button");
        bookButton.textContent = "Book Now";

        bookButton.addEventListener("click", () => {
            alert("Please log in to book an appointment.");
        });

        actions.appendChild(bookButton);
    }


    // ========== LOGGED-IN PATIENT ROLE ACTIONS ==========
    else if (role === "loggedPatient") {

        const bookButton = document.createElement("button");
        bookButton.textContent = "Book Now";

        bookButton.addEventListener("click", async (e) => {

            const token = localStorage.getItem("token");

            if (!token) {
                alert("Please log in to book an appointment.");
                window.location.href = "/login.html";
                return;
            }

            // Fetch patient details
            const patient = await getPatientData(token);

            if (!patient) {
                alert("Unable to retrieve patient details. Please log in again.");
                return;
            }

            // Show booking overlay
            showBookingOverlay(e, doctor, patient);
        });

        actions.appendChild(bookButton);
    }

    // Append information and actions to card
    card.appendChild(doctorInfo);
    card.appendChild(actions);

    // Return completed doctor card
    return card;
}
