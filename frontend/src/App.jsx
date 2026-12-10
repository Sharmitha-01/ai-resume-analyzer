import { Routes, Route } from "react-router-dom";

import Navbar from "./components/Navbar";
import Home from "./pages/Home";
import ResumeUpload from "./pages/ResumeUpload";
import History from "./pages/History";

function App() {
  return (
    <>
      <Navbar />

      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/upload" element={<ResumeUpload />} />
        <Route path="/history" element={<History />} />
      </Routes>
    </>
  );
}

export default App;