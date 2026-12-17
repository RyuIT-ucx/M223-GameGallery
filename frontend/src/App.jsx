import { Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import RequireLogin from "./components/RequireLogin";
import GalleryPage from "./pages/GalleryPage";
import AddGamePage from "./pages/AddGamePage";
import EditGamePage from "./pages/EditGamePage";
import LoginPage from "./pages/LoginPage";

function App() {
  return (
    <>
      <Navbar />
      <main>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route element={<RequireLogin />}>
            <Route path="/" element={<GalleryPage />} />
            <Route path="/neu" element={<AddGamePage />} />
            <Route path="/spiele/:id/bearbeiten" element={<EditGamePage />} />
          </Route>
        </Routes>
      </main>
    </>
  );
}

export default App;
