const API_URL = "http://localhost:8080";
const APPRENTICES_URL = `${API_URL}/api/aprendices`;
const form = document.querySelector("#apprentice-form");
const formTitle = document.querySelector("#form-title");
const submitButton = document.querySelector("#submit-button");
const cancelEditButton = document.querySelector("#cancel-edit");
const formMessage = document.querySelector("#form-message");
const listMessage = document.querySelector("#list-message");
const apprenticeList = document.querySelector("#apprentice-list");
const healthStatus = document.querySelector("#health-status");
const searchForm = document.querySelector("#search-form");
const searchInput = document.querySelector("#search-text");

let editingId = null;

function showMessage(element, message, type = "") {
  element.textContent = message;
  element.className = `message ${type}`.trim();
}

async function request(url, options = {}) {
  const response = await fetch(url, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...options.headers,
    },
  });

  if (!response.ok) {
    const detail = await response.text();
    throw new Error(detail || `La solicitud falló (${response.status} ${response.statusText}).`);
  }

  return response.status === 204 ? null : response.json();
}

function appendCell(row, value) {
  const cell = document.createElement("td");
  cell.textContent = value || "—";
  row.append(cell);
  return cell;
}

function createActionButton(label, className, action) {
  const button = document.createElement("button");
  button.type = "button";
  button.textContent = label;
  button.className = className;
  button.addEventListener("click", action);
  return button;
}

function renderApprentices(apprentices) {
  apprenticeList.replaceChildren();

  if (apprentices.length === 0) {
    const row = document.createElement("tr");
    const cell = document.createElement("td");
    cell.colSpan = 7;
    cell.className = "empty-row";
    cell.textContent = "No se encontraron aprendices.";
    row.append(cell);
    apprenticeList.append(row);
    return;
  }

  for (const apprentice of apprentices) {
    const row = document.createElement("tr");
    appendCell(row, apprentice.documento);
    appendCell(row, `${apprentice.nombres} ${apprentice.apellidos}`);
    appendCell(row, apprentice.correo);
    appendCell(row, apprentice.telefono);
    appendCell(row, apprentice.ciudad);
    appendCell(row, apprentice.estado);

    const actions = document.createElement("td");
    actions.className = "actions";
    actions.append(
      createActionButton("Editar", "button-secondary", () => startEditing(apprentice)),
      createActionButton("Eliminar", "button-danger", () => deleteApprentice(apprentice)),
    );
    row.append(actions);
    apprenticeList.append(row);
  }
}

async function loadApprentices(url = APPRENTICES_URL) {
  showMessage(listMessage, "Cargando aprendices…");
  try {
    const apprentices = await request(url);
    renderApprentices(apprentices);
    showMessage(listMessage, `${apprentices.length} aprendiz(es) encontrado(s).`);
  } catch (error) {
    renderApprentices([]);
    showMessage(listMessage, `No fue posible cargar los aprendices: ${error.message}`, "error");
  }
}

function resetForm() {
  form.reset();
  editingId = null;
  formTitle.textContent = "Nuevo aprendiz";
  submitButton.textContent = "Guardar aprendiz";
  cancelEditButton.hidden = true;
}

function startEditing(apprentice) {
  editingId = apprentice.id;
  for (const [key, value] of Object.entries(apprentice)) {
    if (form.elements.namedItem(key)) {
      form.elements.namedItem(key).value = value ?? "";
    }
  }
  formTitle.textContent = `Editar aprendiz #${apprentice.id}`;
  submitButton.textContent = "Guardar cambios";
  cancelEditButton.hidden = false;
  showMessage(formMessage, "Edita los datos y guarda los cambios.");
  form.scrollIntoView({ behavior: "smooth", block: "start" });
}

async function deleteApprentice(apprentice) {
  const fullName = `${apprentice.nombres} ${apprentice.apellidos}`;
  if (!window.confirm(`¿Eliminar a ${fullName}? Esta acción no se puede deshacer.`)) {
    return;
  }

  try {
    await request(`${APPRENTICES_URL}/${encodeURIComponent(apprentice.id)}`, { method: "DELETE" });
    showMessage(listMessage, `${fullName} fue eliminado.`, "success");
    await loadApprentices(searchInput.value.trim()
      ? `${APPRENTICES_URL}/buscar?texto=${encodeURIComponent(searchInput.value.trim())}`
      : APPRENTICES_URL);
  } catch (error) {
    showMessage(listMessage, `No fue posible eliminar el aprendiz: ${error.message}`, "error");
  }
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  const apprentice = Object.fromEntries(new FormData(form).entries());
  apprentice.fechaNacimiento = apprentice.fechaNacimiento || null;

  const isEditing = editingId !== null;
  const url = isEditing
    ? `${APPRENTICES_URL}/${encodeURIComponent(editingId)}`
    : APPRENTICES_URL;

  submitButton.disabled = true;
  showMessage(formMessage, isEditing ? "Actualizando aprendiz…" : "Guardando aprendiz…");
  try {
    await request(url, {
      method: isEditing ? "PUT" : "POST",
      body: JSON.stringify(apprentice),
    });
    showMessage(formMessage, isEditing ? "Aprendiz actualizado correctamente." : "Aprendiz creado correctamente.", "success");
    resetForm();
    searchInput.value = "";
    await loadApprentices();
  } catch (error) {
    showMessage(formMessage, `No fue posible guardar el aprendiz: ${error.message}`, "error");
  } finally {
    submitButton.disabled = false;
  }
});

searchForm.addEventListener("submit", (event) => {
  event.preventDefault();
  const texto = searchInput.value.trim();
  const url = texto
    ? `${APPRENTICES_URL}/buscar?texto=${encodeURIComponent(texto)}`
    : APPRENTICES_URL;
  loadApprentices(url);
});

document.querySelector("#clear-search").addEventListener("click", () => {
  searchInput.value = "";
  loadApprentices();
});

document.querySelector("#reload-button").addEventListener("click", () => loadApprentices());
cancelEditButton.addEventListener("click", () => {
  resetForm();
  showMessage(formMessage, "");
});

async function checkHealth() {
  try {
    const health = await request(`${API_URL}/health`);
    if (health.status !== "UP") {
      throw new Error("La API no reportó estado activo.");
    }
    healthStatus.textContent = "API activa";
    healthStatus.classList.add("online");
  } catch (error) {
    healthStatus.textContent = "API no disponible";
    healthStatus.classList.add("offline");
    showMessage(listMessage, `No se pudo conectar con el backend: ${error.message}`, "error");
  }
}

checkHealth();
loadApprentices();
