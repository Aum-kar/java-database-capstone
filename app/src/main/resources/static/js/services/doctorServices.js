// doctorServices.js
// All API calls related to doctors, kept out of the page scripts.
import { API_BASE_URL } from "../config/config.js";

const DOCTOR_API = API_BASE_URL + "/doctor";

// GET /doctor -> { doctors: [...] }
export async function getDoctors() {
  try {
    const response = await fetch(DOCTOR_API);
    const data = await response.json();
    return data.doctors || [];
  } catch (error) {
    console.error("Error :: getDoctors ::", error);
    return [];
  }
}

// DELETE /doctor/{id}/{token} (admin only)
export async function deleteDoctor(id, token) {
  try {
    const response = await fetch(`${DOCTOR_API}/${id}/${token}`, { method: "DELETE" });
    const data = await response.json();
    return { success: response.ok, message: data.message || "Something went wrong" };
  } catch (error) {
    console.error("Error :: deleteDoctor ::", error);
    return { success: false, message: "Network error while deleting the doctor" };
  }
}

// POST /doctor/{token} (admin only)
export async function saveDoctor(doctor, token) {
  try {
    const response = await fetch(`${DOCTOR_API}/${token}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(doctor)
    });
    const data = await response.json();
    return { success: response.ok, message: data.message || "Something went wrong" };
  } catch (error) {
    console.error("Error :: saveDoctor ::", error);
    return { success: false, message: "Network error while saving the doctor" };
  }
}

// GET /doctor/filter/{name}/{time}/{specialty}; "null" means "no filter"
export async function filterDoctors(name, time, specialty) {
  const n = name || "null";
  const t = time || "null";
  const s = specialty || "null";
  try {
    const response = await fetch(`${DOCTOR_API}/filter/${encodeURIComponent(n)}/${encodeURIComponent(t)}/${encodeURIComponent(s)}`);
    if (response.ok) {
      return await response.json();
    }
    console.error("Failed to filter doctors:", response.statusText);
    return { doctors: [] };
  } catch (error) {
    console.error("Error :: filterDoctors ::", error);
    alert("Something went wrong while filtering doctors!");
    return { doctors: [] };
  }
}
