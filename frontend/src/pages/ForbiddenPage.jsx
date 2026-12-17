import { Link } from "react-router-dom";

function ForbiddenPage() {
  return (
    <div className="page">
      <h1>Kein Zugriff</h1>
      <p>Diese Seite ist nur für ADMIN.</p>
      <Link className="btn" to="/">Zur Galerie</Link>
    </div>
  );
}

export default ForbiddenPage;
