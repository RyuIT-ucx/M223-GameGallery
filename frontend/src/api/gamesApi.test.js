import { beforeEach, describe, expect, it, vi } from "vitest";
import { createGame, getGames } from "./gamesApi";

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
