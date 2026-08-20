/**
 * app.js
 *
 * Minimal frontend for the inventory dashboard. Calls the Spring Boot
 * REST API directly — no framework, kept simple to demonstrate the
 * JavaScript side of the stack without adding build tooling.
 */

const API_BASE = "http://localhost:8080/api";
const BLOOD_TYPES = ["A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"];

async function fetchInventoryCount(bloodType) {
  const res = await fetch(`${API_BASE}/inventory/count?bloodType=${encodeURIComponent(bloodType)}`);
  if (!res.ok) throw new Error(`Failed to fetch count for ${bloodType}`);
  return res.json();
}

async function loadDashboard() {
  const grid = document.getElementById("inventory-grid");
  grid.innerHTML = "<p>Loading...</p>";

  try {
    const results = await Promise.all(BLOOD_TYPES.map(fetchInventoryCount));
    grid.innerHTML = "";
    results.forEach(({ bloodType, availableUnits }) => {
      const card = document.createElement("div");
      card.className = "blood-card" + (availableUnits < 5 ? " low-stock" : "");
      card.innerHTML = `
        <h3>${bloodType}</h3>
        <p class="count">${availableUnits}</p>
        <p class="label">units available</p>
      `;
      grid.appendChild(card);
    });
  } catch (err) {
    grid.innerHTML = `<p class="error">Could not load inventory: ${err.message}. Is the backend running on port 8080?</p>`;
  }
}

async function registerDonor(event) {
  event.preventDefault();
  const form = event.target;
  const payload = {
    firstName: form.firstName.value,
    lastName: form.lastName.value,
    email: form.email.value,
    bloodType: form.bloodType.value,
    dateOfBirth: form.dateOfBirth.value,
  };

  const statusEl = document.getElementById("register-status");
  try {
    const res = await fetch(`${API_BASE}/donors`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || "Registration failed");
    statusEl.textContent = `Registered successfully, donor #${data.id}`;
    statusEl.className = "success";
    form.reset();
  } catch (err) {
    statusEl.textContent = err.message;
    statusEl.className = "error";
  }
}

document.addEventListener("DOMContentLoaded", () => {
  loadDashboard();
  document.getElementById("donor-form").addEventListener("submit", registerDonor);
  document.getElementById("refresh-btn").addEventListener("click", loadDashboard);
});
