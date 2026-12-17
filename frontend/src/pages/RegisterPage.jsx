import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { API_URL } from "../api/apiFetch";
import { useAuth } from "../auth/useAuth";

function RegisterPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState("");

  async function handleSubmit(event) {
    event.preventDefault();
    setFieldErrors({});
    setError("");

    const body = JSON.stringify({ username, password });

    try {
      const response = await fetch(`${API_URL}/auth/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body,
      });

      if (response.status === 400) {
        const data = await response.json();
        setFieldErrors(data.fieldErrors || {});
        return;
      }

      if (response.status === 409) {
        const data = await response.json();
        setError(data.message);
        return;
      }

      if (!response.ok) {
        throw new Error(`Status ${response.status}`);
      }

      const loginResponse = await fetch(`${API_URL}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body,
      });

      if (!loginResponse.ok) {
        throw new Error(`Login: Status ${loginResponse.status}`);
      }

      login(await loginResponse.json());
      navigate("/");
    } catch (err) {
      setError(`Registrierung fehlgeschlagen: ${err.message}`);
    }
  }

  return (
    <div className="page">
      <h1>Registrieren</h1>
      {error && <p className="error">{error}</p>}

      <form className="game-form" onSubmit={handleSubmit}>
        <label>
          Name
          <input value={username} onChange={(event) => setUsername(event.target.value)} />
          {fieldErrors.username && <span className="error">{fieldErrors.username}</span>}
        </label>

        <label>
          Passwort
          <input type="password" value={password}
                 onChange={(event) => setPassword(event.target.value)} />
          {fieldErrors.password && <span className="error">{fieldErrors.password}</span>}
        </label>

        <button className="btn" type="submit">Registrieren</button>
      </form>
    </div>
  );
}

export default RegisterPage;
