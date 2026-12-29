/*
  Import the openModal function to handle showing login popups/modals
  Import the base API URL from the config file
  Define constants for the admin and doctor login API endpoints using the base URL

  Use the window.onload event to ensure DOM elements are available after page load
  Inside this function:
    - Select the "adminLogin" and "doctorLogin" buttons using getElementById
    - If the admin login button exists:
        - Add a click event listener that calls openModal('adminLogin') to show the admin login modal
    - If the doctor login button exists:
        - Add a click event listener that calls openModal('doctorLogin') to show the doctor login modal


  Define a function named adminLoginHandler on the global window object
  This function will be triggered when the admin submits their login credentials

  Step 1: Get the entered username and password from the input fields
  Step 2: Create an admin object with these credentials

  Step 3: Use fetch() to send a POST request to the ADMIN_API endpoint
    - Set method to POST
    - Add headers with 'Content-Type: application/json'
    - Convert the admin object to JSON and send in the body

  Step 4: If the response is successful:
    - Parse the JSON response to get the token
    - Store the token in localStorage
    - Call selectRole('admin') to proceed with admin-specific behavior

  Step 5: If login fails or credentials are invalid:
    - Show an alert with an error message

  Step 6: Wrap everything in a try-catch to handle network or server errors
    - Show a generic error message if something goes wrong


  Define a function named doctorLoginHandler on the global window object
  This function will be triggered when a doctor submits their login credentials

  Step 1: Get the entered email and password from the input fields
  Step 2: Create a doctor object with these credentials

  Step 3: Use fetch() to send a POST request to the DOCTOR_API endpoint
    - Include headers and request body similar to admin login

  Step 4: If login is successful:
    - Parse the JSON response to get the token
    - Store the token in localStorage
    - Call selectRole('doctor') to proceed with doctor-specific behavior

  Step 5: If login fails:
    - Show an alert for invalid credentials

  Step 6: Wrap in a try-catch block to handle errors gracefully
    - Log the error to the console
    - Show a generic error message
*/


/*
 * Import Required Modules
 */

// Import openModal function
import { openModal } from "../components/modals.js";

// Import API Base URL
import { API_BASE_URL } from "../config/config.js";

// Define API endpoints
const ADMIN_API = API_BASE_URL + "/admin";
const DOCTOR_API = API_BASE_URL + "/doctor/login";


// Setup Button Event Listeners
window.onload = function () {

    // Select Admin Login button
    const adminBtn = document.getElementById("adminLogin");

    // Add click event listener for Admin Login
    if (adminBtn) {
        adminBtn.addEventListener("click", () => {
            openModal("adminLogin");
        });
    }

    // Select Doctor Login button
    const doctorBtn = document.getElementById("doctorLogin");

    // Add click event listener for Doctor Login
    if (doctorBtn) {
        doctorBtn.addEventListener("click", () => {
            openModal("doctorLogin");
        });
    }

};


// Admin Login Handler
window.adminLoginHandler = async function () {

    try {

        // Get username and password
        const username = document.getElementById("username").value;
        const password = document.getElementById("password").value;

        // Create admin object
        const admin = {
            username,
            password
        };

        // Send POST request to Admin API
        const response = await fetch(ADMIN_API, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(admin)
        });

        // Check if login is successful
        if (response.ok) {

            // Parse JSON response
            const data = await response.json();

            // Store authentication token
            localStorage.setItem("token", data.token);

            // Select Admin role
            selectRole("admin");

        } else {

            // Display invalid credentials message
            alert("Invalid credentials!");

        }

    } catch (error) {

        // Handle unexpected errors
        console.error("Admin login error:", error);

        alert("Something went wrong. Please try again.");

    }

};


// Doctor Login Handler
window.doctorLoginHandler = async function () {

    try {

        // Get email and password
        const email = document.getElementById("email").value;
        const password = document.getElementById("password").value;

        // Create doctor object
        const doctor = {
            email,
            password
        };

        // Send POST request to Doctor API
        const response = await fetch(DOCTOR_API, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(doctor)
        });

        // Check if login is successful
        if (response.ok) {

            // Parse JSON response
            const data = await response.json();

            // Store authentication token
            localStorage.setItem("token", data.token);

            // Select Doctor role
            selectRole("doctor");

        } else {

            // Display invalid credentials message
            alert("Invalid credentials!");

        }

    } catch (error) {

        // Handle unexpected errors
        console.error("Doctor login error:", error);

        alert("Something went wrong. Please try again.");

    }

};
