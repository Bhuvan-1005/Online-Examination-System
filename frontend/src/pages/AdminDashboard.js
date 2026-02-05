import React from "react";
import { useAuth } from "../context/AuthContext";
import Navbar from "../components/Navbar";
import { FaUsers, FaClipboardList, FaBook, FaChartBar } from "react-icons/fa";
import "./AdminDashboard.css";

const AdminDashboard = () => {
  // eslint-disable-next-line no-unused-vars
  const { user } = useAuth();

  const stats = {
    totalUsers: 342,
    totalExams: 48,
    totalSubjects: 15,
    systemHealth: 98,
  };

  return (
    <div className="dashboard-page">
      <Navbar />

      <div className="dashboard-container">
        <div className="dashboard-header fade-in">
          <h1>Admin Dashboard</h1>
          <p>System overview and management</p>
        </div>

        <div className="stats-grid fade-in">
          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
              }}
            >
              <FaUsers />
            </div>
            <div className="stat-info">
              <h3>{stats.totalUsers}</h3>
              <p>Total Users</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #f093fb 0%, #f5576c 100%)",
              }}
            >
              <FaClipboardList />
            </div>
            <div className="stat-info">
              <h3>{stats.totalExams}</h3>
              <p>Total Exams</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)",
              }}
            >
              <FaBook />
            </div>
            <div className="stat-info">
              <h3>{stats.totalSubjects}</h3>
              <p>Total Subjects</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)",
              }}
            >
              <FaChartBar />
            </div>
            <div className="stat-info">
              <h3>{stats.systemHealth}%</h3>
              <p>System Health</p>
            </div>
          </div>
        </div>

        <div className="admin-content fade-in">
          <div className="admin-card">
            <h2>System Management</h2>
            <p>Manage users, subjects, and system settings</p>
            <button className="btn btn-primary mt-3">Manage Users</button>
          </div>

          <div className="admin-card">
            <h2>Reports & Analytics</h2>
            <p>View comprehensive system reports and analytics</p>
            <button className="btn btn-primary mt-3">View Reports</button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;
