import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { createUser, deleteUser, getUsers, updateUser } from "../api/adminApi";
import UserForm from "../components/UserForm";

function AdminUsersPage() {
  const [users, setUsers] = useState([]);
  const [error, setError] = useState("");
  const [createErrors, setCreateErrors] = useState({});
  const [editErrors, setEditErrors] = useState({});
  const [showCreate, setShowCreate] = useState(false);
  const [editingId, setEditingId] = useState(null);

  const loadUsers = useCallback(async () => {
    try {
      setUsers(await getUsers());
    } catch (err) {
      setError(err.message);
    }
  }, []);

  useEffect(() => {
    loadUsers();
  }, [loadUsers]);

  async function handleCreate(values) {
    setError("");
    setCreateErrors({});
    try {
      await createUser(values);
      setShowCreate(false);
      await loadUsers();
    } catch (err) {
      setCreateErrors(err.fieldErrors);
      setError(err.message);
    }
  }

  async function handleUpdate(user, values) {
    setError("");
    setEditErrors({});
    try {
      await updateUser(user.id, {
        username: values.username,
        role: values.role,
        password: values.password || null,
        version: user.version,
      });
      setEditingId(null);
      await loadUsers();
    } catch (err) {
      setEditErrors(err.fieldErrors);
      setError(err.message);
      if (err.status === 409) {
        await loadUsers();
      }
    }
  }

  async function handleDelete(user) {
    if (!window.confirm(`Benutzer ${user.username} und alle seine Spiele löschen?`)) return;
    setError("");
    try {
      await deleteUser(user.id);
      await loadUsers();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="page">
      <h1>Benutzerverwaltung</h1>
      {error && <p className="error">{error}</p>}

      {showCreate ? (
        <UserForm
          passwordRequired
          fieldErrors={createErrors}
          onSubmit={handleCreate}
          onCancel={() => setShowCreate(false)}
          submitLabel="Benutzer erstellen"
        />
      ) : (
        <button className="btn" onClick={() => setShowCreate(true)}>Neuer Benutzer</button>
      )}

      <ul className="user-list">
        {users.map((user) => (
          <li key={user.id}>
            {editingId === user.id ? (
              <UserForm
                key={user.version}
                initialValues={user}
                fieldErrors={editErrors}
                onSubmit={(values) => handleUpdate(user, values)}
                onCancel={() => setEditingId(null)}
              />
            ) : (
              <div className="user-row">
                <span>{user.username} – {user.role}</span>
                <div className="game-actions">
                  <Link className="btn" to={`/admin/benutzer/${user.id}/spiele`}>Spiele</Link>
                  <button className="btn" onClick={() => setEditingId(user.id)}>Bearbeiten</button>
                  <button className="btn btn-danger" onClick={() => handleDelete(user)}>Löschen</button>
                </div>
              </div>
            )}
          </li>
        ))}
      </ul>
    </div>
  );
}

export default AdminUsersPage;
