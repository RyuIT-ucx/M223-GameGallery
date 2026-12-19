import { beforeEach, describe, expect, it, vi } from "vitest";
import { createGame, fromApi, getGames, toApi, updateGame } from "./gamesApi";

describe("gamesApi", () => {
  beforeEach(() => {
    sessionStorage.clear();
    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => [],
    });
  });

  it("lädt die Spiele", async () => {
    await getGames();

    expect(fetch).toHaveBeenCalledWith(
      expect.stringContaining("/games"),
      expect.any(Object)
    );
  });

  it("schickt beim Erstellen einen POST-Request", async () => {
    await createGame({ title: "Test" });

    expect(fetch).toHaveBeenCalledWith(
      expect.stringContaining("/games"),
      expect.objectContaining({ method: "POST" })
    );
  });

  it("schickt das gespeicherte Token mit", async () => {
    sessionStorage.setItem("auth", JSON.stringify({ token: "test-token" }));

    await getGames();

    expect(fetch).toHaveBeenCalledWith(
      expect.stringContaining("/games"),
      expect.objectContaining({
        headers: expect.objectContaining({
          Authorization: "Bearer test-token",
        }),
      })
    );
  });
});

describe("gamesApi mapping", () => {
  it("übersetzt das Backend-Format ins Formular-Format", () => {
    const game = fromApi({
      id: 7,
      version: 2,
      title: "Celeste",
      genre: "Platformer",
      platform: "PC",
      imageUrl: "",
      reviews: [{ id: 1, reviewerName: "anna", rating: 5, comment: "Top" }],
    });

    expect(game).toEqual(expect.objectContaining({ id: 7, version: 2, rating: 5, note: "Top", reviewerName: "anna" }));
  });

  it("schickt Bewertung und Version ans Backend", () => {
    const body = toApi({ title: "Celeste", genre: "", platform: "", imageUrl: "", rating: 4, note: "Gut" }, "anna", 3);

    expect(body.version).toBe(3);
    expect(body.reviews).toEqual([{ reviewerName: "anna", rating: 4, comment: "Gut" }]);
  });

  it("gibt bei 409 den Status und die Meldung weiter", async () => {
    global.fetch = vi.fn().mockResolvedValue({
      ok: false,
      status: 409,
      json: async () => ({ message: "Bitte neu laden." }),
    });

    await expect(updateGame(1, {})).rejects.toMatchObject({ status: 409, message: "Bitte neu laden." });
  });
});
