import { useCallback, useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { getUser } from "../api/adminApi";
import { adminGamesPath, deleteGame, getGames } from "../api/gamesApi";
import GameCard from "../components/GameCard";

function AdminUserGamesPage() {
  const { userId } = useParams();
  const [user, setUser] = useState(null);
  const [games, setGames] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadData = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      setUser(await getUser(userId));
      setGames(await getGames(adminGamesPath(userId)));
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [userId]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  async function handleDelete(id) {
    if (!window.confirm("Dieses Spiel wirklich löschen?")) return;
    try {
      await deleteGame(id, adminGamesPath(userId));
      setGames((previous) => previous.filter((game) => game.id !== id));
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="page">
      <h1>Spiele von {user ? user.username : "…"}</h1>
      <div className="game-actions">
        <Link className="btn" to="/admin/benutzer">Zurück</Link>
        <Link className="btn" to={`/admin/benutzer/${userId}/spiele/neu`}>Spiel hinzufügen</Link>
      </div>

      {loading && <p>Lädt …</p>}
      {error && <p className="error">{error}</p>}
      {!loading && games.length === 0 && <p>Dieser Benutzer hat noch keine Spiele.</p>}

      <div className="game-grid">
        {games.map((game) => (
          <GameCard
            key={game.id}
            game={game}
            onDelete={handleDelete}
            editPath={`/admin/benutzer/${userId}/spiele/${game.id}/bearbeiten`}
          />
        ))}
      </div>
    </div>
  );
}

export default AdminUserGamesPage;
