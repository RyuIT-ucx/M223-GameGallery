import { Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import RequireLogin from "./components/RequireLogin";
import RequireRole from "./components/RequireRole";
import GalleryPage from "./pages/GalleryPage";
import AddGamePage from "./pages/AddGamePage";
import EditGamePage from "./pages/EditGamePage";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import AdminUsersPage from "./pages/AdminUsersPage";
import AdminUserGamesPage from "./pages/AdminUserGamesPage";

function App() {
  return (
    <>
      <Navbar />
      <main>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          <Route element={<RequireLogin />}>
            <Route path="/" element={<GalleryPage />} />
            <Route path="/neu" element={<AddGamePage />} />
            <Route path="/spiele/:id/bearbeiten" element={<EditGamePage />} />

            <Route element={<RequireRole role="ADMIN" />}>
              <Route path="/admin/benutzer" element={<AdminUsersPage />} />
              <Route path="/admin/benutzer/:userId/spiele" element={<AdminUserGamesPage />} />
              <Route path="/admin/benutzer/:userId/spiele/neu" element={<AddGamePage />} />
              <Route path="/admin/benutzer/:userId/spiele/:id/bearbeiten" element={<EditGamePage />} />
            </Route>
          </Route>
        </Routes>
      </main>
    </>
  );
}

export default App;
