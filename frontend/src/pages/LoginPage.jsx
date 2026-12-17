import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { API_URL } from "../api/apiFetch";
import { useAuth } from "../auth/useAuth";

function LoginPage() {
  const { auth, message, login, logout } = useAuth();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const navigate = useNavigate();

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");

    if (!username.trim() || !password.trim()) {
      setError("Bitte Name und Passwort eingeben.");
      return;
    }

    try {
      const response = await fetch(`${API_URL}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username, password }),
      });

      if (!response.ok) {
        const body = await response.json();
        setError(body.message || "Anmeldung fehlgeschlagen.");
        return;
      }

      const data = await response.json();
      login(data);
      navigate("/");
    } catch {
      setError("Der Server ist nicht erreichbar.");
    }
  }

  if (auth) {
    return (
      <div className="page">
        <h1>Login</h1>
        <p>Du bist als {auth.username} angemeldet.</p>
        <button className="btn" onClick={logout}>Abmelden</button>
      </div>
    );
  }

  return (
    <div className="page">
      <h1>Login</h1>
      {message && <p className="error">{message}</p>}
      {error && <p className="error">{error}</p>}

      <form className="game-form" onSubmit={handleSubmit}>
        <label>
          Name
          <input value={username} onChange={(event) => setUsername(event.target.value)} />
        </label>
        <label>
          Passwort
          <input type="password" value={password}
                 onChange={(event) => setPassword(event.target.value)} />
        </label>
        <button className="btn" type="submit">Anmelden</button>
      </form>
    </div>
  );
}

export default LoginPage;
