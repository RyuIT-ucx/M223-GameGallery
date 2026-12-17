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
            </Route>
          </Route>
        </Routes>
      </main>
    </>
  );
}

export default App;
