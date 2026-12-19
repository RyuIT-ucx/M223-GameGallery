import { beforeEach, describe, expect, it, vi } from "vitest";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import AuthProvider from "./auth/AuthProvider";
import App from "./App";

function renderApp(path) {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <AuthProvider>
        <App />
      </AuthProvider>
    </MemoryRouter>
  );
}

describe("App", () => {
  beforeEach(() => {
    sessionStorage.clear();
  });

  it("zeigt ohne Login die Login-Seite statt der Sammlung", () => {
    renderApp("/");

    expect(screen.getByRole("heading", { name: "Login" })).toBeInTheDocument();
    expect(screen.queryByText("Meine Spiele")).not.toBeInTheDocument();
  });

  it("öffnet nach gültigem Login die eigene Sammlung", async () => {
    global.fetch = vi.fn()
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => ({ token: "abc", username: "anna", role: "USER" }),
      })
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => [],
      });

    renderApp("/login");

    await userEvent.type(screen.getByLabelText("Name"), "anna");
    await userEvent.type(screen.getByLabelText("Passwort"), "Passwort123");
    await userEvent.click(screen.getByRole("button", { name: "Anmelden" }));

    expect(await screen.findByText("Meine Spiele")).toBeInTheDocument();
    expect(JSON.parse(sessionStorage.getItem("auth")).token).toBe("abc");
  });

  it("zeigt einem USER die Benutzerverwaltung nicht", () => {
    sessionStorage.setItem("auth", JSON.stringify({ token: "abc", username: "anna", role: "USER" }));
    global.fetch = vi.fn().mockResolvedValue({ ok: true, status: 200, json: async () => [] });

    renderApp("/admin/benutzer");

    expect(screen.getByText("Kein Zugriff")).toBeInTheDocument();
  });
});
