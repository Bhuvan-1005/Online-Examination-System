import React from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import {
  FaUser,
  FaSignOutAlt,
  FaHome,
  FaClipboardList,
  FaChartBar,
  FaBook,
} from "react-icons/fa";
import "./Navbar.css";

const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  const getDashboardPath = () => {
    switch (user?.role) {
      case "STUDENT":
        return "/student/dashboard";
      case "INSTRUCTOR":
        return "/instructor/dashboard";
      case "ADMIN":
        return "/admin/dashboard";
      default:
        return "/login";
    }
  };

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to={getDashboardPath()} className="navbar-brand">
          <FaBook className="brand-icon" />
          <span>Examination System</span>
        </Link>

        <div className="navbar-menu">
          {user?.role === "STUDENT" && (
            <>
              <Link to="/student/dashboard" className="nav-link">
                <FaHome /> Dashboard
              </Link>
              <Link to="/student/exams" className="nav-link">
                <FaClipboardList /> Exams
              </Link>
              <Link to="/student/results" className="nav-link">
                <FaChartBar /> Results
              </Link>
              <Link to="/student/subjects" className="nav-link">
                <FaBook /> Subjects
              </Link>
            </>
          )}

          {user?.role === "INSTRUCTOR" && (
            <>
              <Link to="/instructor/dashboard" className="nav-link">
                <FaHome /> Dashboard
              </Link>
              <Link to="/instructor/create-exam" className="nav-link">
                <FaClipboardList /> Create Exam
              </Link>
            </>
          )}

          {user?.role === "ADMIN" && (
            <>
              <Link to="/admin/dashboard" className="nav-link">
                <FaHome /> Dashboard
              </Link>
            </>
          )}
        </div>

        <div className="navbar-user">
          <div className="user-info">
            <FaUser className="user-icon" />
            <span>{user?.fullName || user?.username}</span>
            <span className="user-role">{user?.role}</span>
          </div>
          <button onClick={handleLogout} className="btn-logout">
            <FaSignOutAlt /> Logout
          </button>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
