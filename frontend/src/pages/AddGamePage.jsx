import { useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { adminGamesPath, createGame, toApi } from "../api/gamesApi";
import { useAuth } from "../auth/useAuth";
import GameForm from "../components/GameForm";


function AddGamePage() {
  const { userId } = useParams();
  const { auth } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState("");

  const basePath = userId ? adminGamesPath(userId) : undefined;
  const backPath = userId ? `/admin/benutzer/${userId}/spiele` : "/";

  async function handleCreate(formData) {
    try {
      await createGame(toApi(formData, auth.username), basePath);
      navigate(backPath);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="page">
      <h1>Neues Spiel hinzufügen</h1>
      {error && <p className="error">{error}</p>}
      <GameForm onSubmit={handleCreate} submitLabel="Spiel hinzufügen" />
    </div>
  );
}

export default AddGamePage;
