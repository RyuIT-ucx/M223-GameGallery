import { useEffect, useState } from "react";
import { apiFetch } from "../api/apiFetch";

function AdminUsersPage() {
  const [users, setUsers] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadUsers() {
      try {
        const response = await apiFetch("/users");

        if (!response.ok) {
          throw new Error(`Status ${response.status}`);
        }

        setUsers(await response.json());
      } catch (err) {
        setError(`Benutzer konnten nicht geladen werden: ${err.message}`);
      }
    }

    loadUsers();
  }, []);

  return (
    <div className="page">
      <h1>Benutzerverwaltung</h1>
      {error && <p className="error">{error}</p>}

      <ul>
        {users.map((user) => (
          <li key={user.id}>
            {user.username} – {user.role}
          </li>
        ))}
      </ul>
    </div>
  );
}

export default AdminUsersPage;
