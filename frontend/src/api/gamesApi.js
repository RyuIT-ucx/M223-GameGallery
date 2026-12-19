import { apiFetch } from "./apiFetch";

const OWN_GAMES = "/games";

export function adminGamesPath(userId) {
  return `/admin/users/${userId}/games`;
}

export function fromApi(game) {
  const firstReview = game.reviews?.[0];
  return {
    id: game.id,
    version: game.version,
    title: game.title,
    genre: game.genre ?? "",
    platform: game.platform ?? "",
    imageUrl: game.imageUrl ?? "",
    rating: firstReview?.rating ?? 0,
    note: firstReview?.comment ?? "",
    reviewerName: firstReview?.reviewerName ?? "",
  };
}

export function toApi(formData, reviewerName, version = null) {
  return {
    title: formData.title,
    genre: formData.genre,
    platform: formData.platform,
    imageUrl: formData.imageUrl,
    reviews: [
      {
        reviewerName,
        rating: formData.rating,
        comment: formData.note,
      },
    ],
    version,
  };
}

async function failWith(response, fallbackMessage) {
  let message = fallbackMessage;

  if (response.status === 404) {
    message = "Spiel nicht gefunden.";
  }

  if (response.status === 409) {
    const body = await response.json().catch(() => ({}));
    message = body.message || "Die Daten wurden inzwischen geändert. Bitte lade neu.";
  }

  const error = new Error(message);
  error.status = response.status;
  throw error;
}

export async function getGames(basePath = OWN_GAMES) {
  const response = await apiFetch(basePath);
  if (!response.ok) {
    await failWith(response, "Spiele konnten nicht geladen werden.");
  }
  const games = await response.json();
  return games.map(fromApi);
}

export async function getGameById(id, basePath = OWN_GAMES) {
  const response = await apiFetch(`${basePath}/${id}`);
  if (!response.ok) {
    await failWith(response, "Spiel konnte nicht geladen werden.");
  }
  return fromApi(await response.json());
}

export async function createGame(game, basePath = OWN_GAMES) {
  const response = await apiFetch(basePath, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(game),
  });
  if (!response.ok) {
    await failWith(response, "Spiel konnte nicht gespeichert werden.");
  }
  return fromApi(await response.json());
}

export async function updateGame(id, game, basePath = OWN_GAMES) {
  const response = await apiFetch(`${basePath}/${id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(game),
  });
  if (!response.ok) {
    await failWith(response, "Spiel konnte nicht aktualisiert werden.");
  }
  return fromApi(await response.json());
}

export async function deleteGame(id, basePath = OWN_GAMES) {
  const response = await apiFetch(`${basePath}/${id}`, { method: "DELETE" });
  if (!response.ok) {
    await failWith(response, "Spiel konnte nicht gelöscht werden.");
  }
  return true;
}
