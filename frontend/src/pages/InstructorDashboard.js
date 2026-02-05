import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import Navbar from "../components/Navbar";
import {
  FaClipboardList,
  FaUsers,
  FaChartLine,
  FaPlus,
  FaBook,
  FaCalendar,
  FaEdit,
  FaTrash,
} from "react-icons/fa";
import "./InstructorDashboard.css";

const API_BASE_URL = "http://localhost:8080/api";

const InstructorDashboard = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [myExams, setMyExams] = useState([]);
  const [allResults, setAllResults] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchMyExams();
    fetchAllResults();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const fetchMyExams = async () => {
    try {
      const response = await fetch(
        `${API_BASE_URL}/exams/instructor?instructorId=${user.userId}`
      );
      const data = await response.json();
      if (data.exams) {
        setMyExams(data.exams);
      }
      setLoading(false);
    } catch (error) {
      console.error("Error fetching exams:", error);
      setLoading(false);
    }
  };

  const fetchAllResults = async () => {
    try {
      const response = await fetch(
        `${API_BASE_URL}/results/instructor?instructorId=${user.userId}`
      );
      const data = await response.json();
      if (data.results) {
        setAllResults(data.results);
      }
    } catch (error) {
      console.error("Error fetching results:", error);
    }
  };

  const handleEditExam = (examId) => {
    navigate(`/instructor/create-exam?edit=${examId}`);
  };

  const handleDeleteExam = async (examId) => {
    if (
      !window.confirm(
        "Are you sure you want to delete this exam? This action cannot be undone."
      )
    ) {
      return;
    }

    try {
      const response = await fetch(`${API_BASE_URL}/exams/${examId}`, {
        method: "DELETE",
        headers: {
          "Content-Type": "application/json",
        },
      });

      if (response.ok) {
        alert("Exam deleted successfully!");
        fetchMyExams(); // Refresh the list
      } else {
        const errorData = await response.json();
        alert(`Error: ${errorData.error || "Failed to delete exam"}`);
      }
    } catch (error) {
      console.error("Error deleting exam:", error);
      alert("Error deleting exam. Please try again.");
    }
  };

  const stats = {
    totalExams: myExams.length,
    activeExams: myExams.filter((e) => new Date(e.examDate) >= new Date())
      .length,
    totalStudents: 156,
    avgScore: 78.5,
  };

  return (
    <div className="dashboard-page">
      <Navbar />

      <div className="dashboard-container">
        <div className="dashboard-header fade-in">
          <h1>Welcome, {user?.fullName}!</h1>
          <p>Manage your exams and track student performance</p>
        </div>

        <div className="stats-grid fade-in">
          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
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
              <FaClipboardList />
            </div>
            <div className="stat-info">
              <h3>{stats.activeExams}</h3>
              <p>Active Exams</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #f093fb 0%, #f5576c 100%)",
              }}
            >
              <FaUsers />
            </div>
            <div className="stat-info">
              <h3>{stats.totalStudents}</h3>
              <p>Total Students</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)",
              }}
            >
              <FaChartLine />
            </div>
            <div className="stat-info">
              <h3>{stats.avgScore}%</h3>
              <p>Average Score</p>
            </div>
          </div>
        </div>

        <div className="quick-actions fade-in">
          <button
            className="action-card"
            onClick={() => navigate("/instructor/create-exam")}
          >
            <FaPlus className="action-icon" />
            <h3>Create New Exam</h3>
            <p>Design and publish a new examination</p>
          </button>

          <button
            className="action-card"
            onClick={() => navigate("/instructor/reports")}
          >
            <FaChartLine className="action-icon" />
            <h3>View Reports</h3>
            <p>Analyze student performance</p>
          </button>
        </div>

        <div className="manage-exams-section fade-in">
          <h2>📋 Manage Exams</h2>
          {loading ? (
            <div className="loading-spinner"></div>
          ) : myExams.length === 0 ? (
            <p className="no-exams">
              No exams created yet. Click "Create New Exam" to get started!
            </p>
          ) : (
            <div className="exams-grid">
              {myExams.map((exam) => (
                <div key={exam.examId} className="exam-card">
                  <div className="exam-card-header">
                    <h3>{exam.examTitle}</h3>
                  </div>
                  <div className="exam-card-body">
                    <p className="exam-description">{exam.description}</p>
                    <div className="exam-details">
                      <div className="detail-item">
                        <FaBook /> {exam.totalMarks} marks
                      </div>
                      <div className="detail-item">
                        <FaCalendar />{" "}
                        {exam.examDate
                          ? new Date(exam.examDate).toLocaleDateString()
                          : "Not scheduled"}
                      </div>
                    </div>
                  </div>
                  <div className="exam-card-footer">
                    <div className="footer-info">
                      <span className="duration">
                        {exam.durationMinutes} mins
                      </span>
                      <span className="passing">Pass: {exam.passingMarks}</span>
                    </div>
                    <div className="action-buttons">
                      <button
                        className="btn-icon btn-edit"
                        onClick={() => handleEditExam(exam.examId)}
                        title="Edit Exam"
                      >
                        <FaEdit />
                      </button>
                      <button
                        className="btn-icon btn-delete"
                        onClick={() => handleDeleteExam(exam.examId)}
                        title="Delete Exam"
                      >
                        <FaTrash />
                      </button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="all-results-section fade-in">
          <h2>All Student Results</h2>
          {allResults.length === 0 ? (
            <p className="no-results">No exam attempts yet.</p>
          ) : (
            <div className="results-table-container">
              <table className="results-table">
                <thead>
                  <tr>
                    <th>Student Name</th>
                    <th>Exam Title</th>
                    <th>Marks Obtained</th>
                    <th>Total Marks</th>
                    <th>Percentage</th>
                    <th>Grade</th>
                    <th>Status</th>
                    <th>Date</th>
                  </tr>
                </thead>
                <tbody>
                  {allResults.map((result) => (
                    <tr key={result.resultId}>
                      <td>{result.studentName}</td>
                      <td>{result.examTitle}</td>
                      <td>{result.marksObtained}</td>
                      <td>{result.totalMarks}</td>
                      <td>{result.percentage}%</td>
                      <td>
                        <span className={`grade grade-${result.grade}`}>
                          {result.grade}
                        </span>
                      </td>
                      <td>
                        <span
                          className={`status status-${result.resultStatus.toLowerCase()}`}
                        >
                          {result.resultStatus}
                        </span>
                      </td>
                      <td>
                        {result.evaluatedAt
                          ? new Date(result.evaluatedAt).toLocaleDateString()
                          : "N/A"}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default InstructorDashboard;
