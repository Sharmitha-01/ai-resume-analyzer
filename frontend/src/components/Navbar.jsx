import { useState } from "react";
import { Link, NavLink } from "react-router-dom";

function Navbar() {
  const [open, setOpen] = useState(false);
  const close = () => setOpen(false);
  const linkClass = ({ isActive }) => `nav-link fw-semibold${isActive ? " active" : ""}`;

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm">
      <div className="container">
        <Link className="navbar-brand fw-bold fs-3" to="/" onClick={close}>
          AI Resume Analyzer
        </Link>

        <button
          className="navbar-toggler"
          type="button"
          aria-controls="navbarNav"
          aria-expanded={open}
          aria-label="Toggle navigation"
          onClick={() => setOpen(!open)}
        >
          <span className="navbar-toggler-icon"></span>
        </button>

        <div className={`collapse navbar-collapse${open ? " show" : ""}`} id="navbarNav">
          <ul className="navbar-nav ms-auto">
            <li className="nav-item mx-2">
              <NavLink className={linkClass} to="/" end onClick={close}>🏠 Home</NavLink>
            </li>
            <li className="nav-item mx-2">
              <NavLink className={linkClass} to="/upload" onClick={close}>📄 Upload Resume</NavLink>
            </li>
            <li className="nav-item mx-2">
              <NavLink className={linkClass} to="/history" onClick={close}>📜 History</NavLink>
            </li>
            <li className="nav-item mx-2">
              <a className="nav-link fw-semibold" href="/#about" onClick={close}>ℹ️ About</a>
            </li>
          </ul>
        </div>
      </div>
    </nav>
  );
}

export default Navbar;
