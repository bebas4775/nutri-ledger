const patientBody = document.getElementById("patient-body");
const syncStatus = document.getElementById("sync-status");
const verifiedCount = document.getElementById("verified-count");
const detail = document.getElementById("detail");

function statusClass(status) {
  if (status === "Terverifikasi") return "verified";
  if (status.includes("Peringatan")) return "danger";
  return "waiting";
}

function renderPatients(data) {
  patientBody.innerHTML = "";
  data.patients.forEach((patient) => {
    const row = document.createElement("tr");
    row.innerHTML = `
      <td>${patient.patient}</td>
      <td>${patient.gestationalAge}</td>
      <td><span class="status ${statusClass(patient.status)}">${patient.status}</span></td>
      <td>${patient.lastScan}</td>
    `;
    row.addEventListener("click", () => openDetail(data.latestScan, patient));
    patientBody.appendChild(row);
  });

  if (data.latestScan) {
    syncStatus.textContent = "Konfirmasi scan diterima dari aplikasi";
    verifiedCount.textContent = "96";
    openDetail(data.latestScan);
  }
}

function openDetail(scan, patient) {
  const fallback = patient || { patient: "Siti A.", gestationalAge: "24 minggu" };
  document.getElementById("detail-patient").textContent = scan?.patient || fallback.patient;
  document.getElementById("detail-age").textContent = scan?.gestationalAge || fallback.gestationalAge;
  document.getElementById("detail-time").textContent = scan?.verifiedAt || "Menunggu scan";
  document.getElementById("detail-token").textContent = scan?.tokenId || "-";
  document.getElementById("detail-patch").textContent = scan?.patchId || "PCH-7F3A11";
  document.getElementById("detail-nutrients").innerHTML = (scan?.nutrients || ["Zat Besi", "Zinc", "Asam Folat"])
    .map((item) => `<div><span>${item}</span><strong class="green">✓</strong></div>`)
    .join("");
  detail.classList.add("open");
}

async function loadPatients() {
  try {
    const response = await fetch("/api/patients");
    renderPatients(await response.json());
  } catch (error) {
    syncStatus.textContent = "Dashboard belum tersambung ke API";
  }
}

document.getElementById("close-detail").addEventListener("click", () => detail.classList.remove("open"));
loadPatients();
setInterval(loadPatients, 2500);
