import { useCallback, useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { adminGamesPath, getGameById, toApi, updateGame } from "../api/gamesApi";
import { useAuth } from "../auth/useAuth";
import GameForm from "../components/GameForm";


function EditGamePage() {
  const { id, userId } = useParams();
  const { auth } = useAuth();
  const navigate = useNavigate();

  const [game, setGame] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [conflict, setConflict] = useState("");

  const basePath = userId ? adminGamesPath(userId) : undefined;
  const backPath = userId ? `/admin/benutzer/${userId}/spiele` : "/";

  const loadGame = useCallback(async () => {
    setLoading(true);
    setError("");
    setConflict("");
    try {
      setGame(await getGameById(id, basePath));
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [id, basePath]);

  useEffect(() => {
    loadGame();
  }, [loadGame]);

  async function handleUpdate(formData) {
    const reviewerName = game.reviewerName || auth.username;
    try {
      await updateGame(id, toApi(formData, reviewerName, game.version), basePath);
      navigate(backPath);
    } catch (err) {
      if (err.status === 409) {
        setConflict(err.message);
      } else {
        setError(err.message);
      }
    }
  }

  if (loading) return <div className="page"><p>Lädt …</p></div>;
  if (error) return <div className="page"><p className="error">{error}</p></div>;

  return (
    <div className="page">
      <h1>Spiel bearbeiten</h1>
      {conflict && (
        <div className="conflict">
          <p className="error">{conflict}</p>
          <button className="btn" type="button" onClick={loadGame}>Aktuellen Stand laden</button>
        </div>
      )}
      <GameForm
        key={game.version}
        initialValues={game}
        onSubmit={handleUpdate}
        submitLabel="Änderungen speichern"
      />
    </div>
  );
}

export default EditGamePage;
