import { apiFetch } from "./apiFetch";

const USERS = "/admin/users";

async function failWith(response, fallbackMessage) {
  const body = await response.json().catch(() => ({}));
  const error = new Error(body.message || fallbackMessage);
  error.status = response.status;
  error.fieldErrors = body.fieldErrors || {};
  throw error;
}

export async function getUsers() {
  const response = await apiFetch(USERS);
  if (!response.ok) {
    await failWith(response, "Benutzer konnten nicht geladen werden.");
  }
  return response.json();
}

export async function getUser(id) {
  const response = await apiFetch(`${USERS}/${id}`);
  if (!response.ok) {
    await failWith(response, "Benutzer konnte nicht geladen werden.");
  }
  return response.json();
}

export async function createUser(user) {
  const response = await apiFetch(USERS, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(user),
  });
  if (!response.ok) {
    await failWith(response, "Benutzer konnte nicht erstellt werden.");
  }
  return response.json();
}

export async function updateUser(id, user) {
  const response = await apiFetch(`${USERS}/${id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(user),
  });
  if (!response.ok) {
    await failWith(response, "Benutzer konnte nicht geändert werden.");
  }
  return response.json();
}

export async function deleteUser(id) {
  const response = await apiFetch(`${USERS}/${id}`, { method: "DELETE" });
  if (!response.ok) {
    await failWith(response, "Benutzer konnte nicht gelöscht werden.");
  }
  return true;
}
