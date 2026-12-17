import { NavLink } from "react-router-dom";
import { useAuth } from "../auth/useAuth";

function Navbar() {
  const { auth, logout } = useAuth();

  return (
    <nav className="navbar">
      <span className="logo">🎮 Game Gallery</span>
      <div className="nav-links">
        {auth ? (
          <>
            <NavLink to="/">Galerie</NavLink>
            <NavLink to="/neu">Spiel hinzufügen</NavLink>
            <span> {auth.username} </span>
            <button className="btn" onClick={logout}>Abmelden</button>
          </>
        ) : (
          <NavLink to="/login">Login</NavLink>
        )}
      </div>
    </nav>
  );
}

export default Navbar;
