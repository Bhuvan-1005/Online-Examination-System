import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { FaUser, FaLock, FaBook } from "react-icons/fa";
import "./Login.css";

const Login = () => {
  const [credentials, setCredentials] = useState({
    username: "",
    password: "",
    role: "STUDENT",
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => {
    setCredentials({ ...credentials, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      // Real API call to backend
      const response = await fetch("http://localhost:8080/api/auth/login", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          username: credentials.username,
          password: credentials.password,
          role: credentials.role,
        }),
      });

      const data = await response.json();

      if (response.ok && data.success) {
        const user = data.user;
        login(user);

        // Store token in localStorage
        localStorage.setItem("token", data.token);

        // Navigate based on role
        switch (user.role) {
          case "STUDENT":
            navigate("/student/dashboard");
            break;
          case "INSTRUCTOR":
            navigate("/instructor/dashboard");
            break;
          default:
            navigate("/login");
        }
      } else {
        setError(data.error || "Invalid username, password or role");
      }
    } catch (err) {
      setError(
        "Failed to connect to server. Please ensure the backend is running."
      );
      console.error("Login error:", err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <div className="login-card fade-in">
        <div className="login-header">
          <FaBook className="login-icon" />
          <h1>Examination System</h1>
          <p>Sign in to your account</p>
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        <form onSubmit={handleSubmit} className="login-form">
          <div className="input-group">
            <label htmlFor="username">
              <FaUser /> Username
            </label>
            <input
              type="text"
              id="username"
              name="username"
              value={credentials.username}
              onChange={handleChange}
              placeholder="Enter your username"
              required
            />
          </div>

          <div className="input-group">
            <label htmlFor="role">
              <FaUser /> Select Role
            </label>
            <select
              id="role"
              name="role"
              value={credentials.role}
              onChange={handleChange}
              className="role-dropdown"
              required
            >
              <option value="STUDENT">Student</option>
              <option value="INSTRUCTOR">Professor</option>
            </select>
          </div>

          <div className="input-group">
            <label htmlFor="password">
              <FaLock /> Password
            </label>
            <input
              type="password"
              id="password"
              name="password"
              value={credentials.password}
              onChange={handleChange}
              placeholder="Enter your password"
              required
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary btn-block"
            disabled={loading}
          >
            {loading ? "Signing in..." : "Sign In"}
          </button>
        </form>

        <div className="login-footer">
          <p>
            Don't have an account? <Link to="/register">Register here</Link>
          </p>
        </div>

        <div className="demo-credentials">
          <h3>Demo Credentials (from database):</h3>
          <p>
            <strong>Professor:</strong> username: prof_smith, password: prof123
          </p>
          <p>
            <strong>Student:</strong> username: student001, password: stud123
          </p>
        </div>
      </div>
    </div>
  );
};

export default Login;
