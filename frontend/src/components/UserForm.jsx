import { useState } from "react";

function UserForm({
  initialValues = { username: "", role: "USER" },
  passwordRequired = false,
  fieldErrors = {},
  onSubmit,
  onCancel,
  submitLabel = "Speichern",
}) {
  const [username, setUsername] = useState(initialValues.username);
  const [password, setPassword] = useState("");
  const [role, setRole] = useState(initialValues.role);
  const [errors, setErrors] = useState({});

  function handleSubmit(event) {
    event.preventDefault();

    const validationErrors = {};
    if (username.trim().length < 3) {
      validationErrors.username = "Der Name braucht mindestens 3 Zeichen.";
    }
    if (passwordRequired && password.length < 8) {
      validationErrors.password = "Das Passwort braucht mindestens 8 Zeichen.";
    }
    if (!passwordRequired && password.length > 0 && password.length < 8) {
      validationErrors.password = "Das Passwort braucht mindestens 8 Zeichen.";
    }
    setErrors(validationErrors);

    if (Object.keys(validationErrors).length === 0) {
      onSubmit({ username: username.trim(), password, role });
    }
  }

  const shownErrors = { ...fieldErrors, ...errors };

  return (
    <form className="game-form" onSubmit={handleSubmit} noValidate>
      <label>
        Name
        <input value={username} onChange={(event) => setUsername(event.target.value)} />
      </label>
      {shownErrors.username && <p className="error">{shownErrors.username}</p>}

      <label>
        {passwordRequired ? "Passwort" : "Neues Passwort (leer lassen = unverändert)"}
        <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} />
      </label>
      {shownErrors.password && <p className="error">{shownErrors.password}</p>}

      <label>
        Rolle
        <select value={role} onChange={(event) => setRole(event.target.value)}>
          <option value="USER">USER</option>
          <option value="ADMIN">ADMIN</option>
        </select>
      </label>

      <div className="game-actions">
        <button className="btn" type="submit">{submitLabel}</button>
        {onCancel && (
          <button className="btn" type="button" onClick={onCancel}>Abbrechen</button>
        )}
      </div>
    </form>
  );
}

export default UserForm;
