import React, { useState, useEffect } from "react";
import { useAuth } from "../context/AuthContext";
import Navbar from "../components/Navbar";
import {
  FaChartLine,
  FaUser,
  FaClipboardList,
  FaTrophy,
  FaCheckCircle,
  FaTimesCircle,
} from "react-icons/fa";
import "./ViewReports.css";

const API_BASE_URL = "http://localhost:8080/api";

const ViewReports = () => {
  const { user } = useAuth();
  const [allResults, setAllResults] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filterExam, setFilterExam] = useState("all");
  const [exams, setExams] = useState([]);

  useEffect(() => {
    fetchAllResults();
    fetchMyExams();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const fetchMyExams = async () => {
    try {
      const response = await fetch(
        `${API_BASE_URL}/exams/instructor?instructorId=${user.userId}`
      );
      const data = await response.json();
      if (data.exams) {
        setExams(data.exams);
      }
    } catch (error) {
      console.error("Error fetching exams:", error);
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
      setLoading(false);
    } catch (error) {
      console.error("Error fetching results:", error);
      setLoading(false);
    }
  };

  const filteredResults =
    filterExam === "all"
      ? allResults
      : allResults.filter((result) => result.examId === parseInt(filterExam));

  const stats = {
    totalAttempts: allResults.length,
    passedCount: allResults.filter((r) => r.resultStatus === "PASS").length,
    failedCount: allResults.filter((r) => r.resultStatus === "FAIL").length,
    avgScore:
      allResults.length > 0
        ? (
            allResults.reduce((sum, r) => sum + r.percentage, 0) /
            allResults.length
          ).toFixed(1)
        : 0,
  };

  if (loading) {
    return (
      <div>
        <Navbar />
        <div className="dashboard-loading">
          <div className="loading-spinner"></div>
        </div>
      </div>
    );
  }

  return (
    <div className="view-reports-page">
      <Navbar />

      <div className="reports-container">
        <div className="page-header fade-in">
          <h1>
            <FaChartLine /> Student Performance Reports
          </h1>
          <p>Comprehensive analysis of student exam results</p>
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
              <h3>{stats.totalAttempts}</h3>
              <p>Total Attempts</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #11998e 0%, #38ef7d 100%)",
              }}
            >
              <FaCheckCircle />
            </div>
            <div className="stat-info">
              <h3>{stats.passedCount}</h3>
              <p>Passed</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #f093fb 0%, #f5576c 100%)",
              }}
            >
              <FaTimesCircle />
            </div>
            <div className="stat-info">
              <h3>{stats.failedCount}</h3>
              <p>Failed</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)",
              }}
            >
              <FaTrophy />
            </div>
            <div className="stat-info">
              <h3>{stats.avgScore}%</h3>
              <p>Average Score</p>
            </div>
          </div>
        </div>

        <div className="filter-section fade-in">
          <label htmlFor="exam-filter">Filter by Exam:</label>
          <select
            id="exam-filter"
            value={filterExam}
            onChange={(e) => setFilterExam(e.target.value)}
            className="exam-filter-dropdown"
          >
            <option value="all">All Exams</option>
            {exams.map((exam) => (
              <option key={exam.examId} value={exam.examId}>
                {exam.examTitle}
              </option>
            ))}
          </select>
        </div>

        <div className="results-section fade-in">
          <h2>📊 Student Results</h2>
          {filteredResults.length === 0 ? (
            <div className="no-results">
              <FaClipboardList size={48} />
              <p>No exam results found</p>
            </div>
          ) : (
            <div className="results-table-container">
              <table className="results-table">
                <thead>
                  <tr>
                    <th>
                      <FaUser /> Student Name
                    </th>
                    <th>
                      <FaClipboardList /> Exam Title
                    </th>
                    <th>Marks Obtained</th>
                    <th>Total Marks</th>
                    <th>Percentage</th>
                    <th>Grade</th>
                    <th>Status</th>
                    <th>Submitted At</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredResults.map((result, index) => (
                    <tr key={index}>
                      <td>
                        <div className="student-name">
                          <FaUser className="table-icon" />
                          {result.studentName}
                        </div>
                      </td>
                      <td>{result.examTitle}</td>
                      <td className="marks">{result.marksObtained}</td>
                      <td className="marks">{result.totalMarks}</td>
                      <td>
                        <span className="percentage">
                          {result.percentage.toFixed(1)}%
                        </span>
                      </td>
                      <td>
                        <span
                          className={`grade grade-${result.grade.toLowerCase()}`}
                        >
                          {result.grade}
                        </span>
                      </td>
                      <td>
                        <span
                          className={`status-badge ${
                            result.resultStatus === "PASS" ? "passed" : "failed"
                          }`}
                        >
                          {result.resultStatus === "PASS"
                            ? "✓ Passed"
                            : "✗ Failed"}
                        </span>
                      </td>
                      <td className="date">
                        {result.evaluatedAt
                          ? new Date(result.evaluatedAt).toLocaleString()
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

export default ViewReports;
