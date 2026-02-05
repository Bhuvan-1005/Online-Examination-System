import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import Navbar from "../components/Navbar";
import {
  FaTrophy,
  FaChartBar,
  FaBook,
  FaCheckCircle,
  FaTimesCircle,
} from "react-icons/fa";
import "./ExamResults.css";

const API_BASE_URL = "http://localhost:8080/api";

const ExamResults = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedResult, setSelectedResult] = useState(null);

  useEffect(() => {
    fetchResults();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const fetchResults = async () => {
    try {
      const response = await fetch(
        `${API_BASE_URL}/results?studentId=${user.userId}`,
        {
          method: "GET",
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

      const data = await response.json();

      if (data.results) {
        // Transform API response and fetch detailed results for each attempt
        const transformedResults = await Promise.all(
          data.results.map(async (r) => {
            // Fetch detailed results to get correct answer count
            let correctAnswers = 0;
            let totalQuestions = 0;

            try {
              const detailsResponse = await fetch(
                `${API_BASE_URL}/results/details?attemptId=${r.attemptId}`
              );
              const detailsData = await detailsResponse.json();

              if (detailsData.details) {
                totalQuestions = detailsData.details.length;
                correctAnswers = detailsData.details.filter(
                  (q) => q.isCorrect
                ).length;
              }
            } catch (error) {
              console.error(
                "Error fetching details for attempt:",
                r.attemptId,
                error
              );
            }

            return {
              id: r.resultId,
              attemptId: r.attemptId,
              examId: r.examId,
              examTitle: r.examTitle || "Exam",
              totalMarks: r.totalMarks,
              obtainedMarks: r.marksObtained,
              percentage: r.percentage,
              grade: r.grade,
              status: r.resultStatus,
              date: r.evaluatedAt
                ? new Date(r.evaluatedAt).toLocaleDateString()
                : "N/A",
              correctAnswers: correctAnswers,
              totalQuestions: totalQuestions,
            };
          })
        );

        setResults(transformedResults);
      }

      setLoading(false);
    } catch (error) {
      console.error("Error fetching results:", error);
      setLoading(false);
    }
  };

  const getGrade = (percentage) => {
    if (percentage >= 90) return { grade: "A+", color: "#10B981" };
    if (percentage >= 80) return { grade: "A", color: "#10B981" };
    if (percentage >= 70) return { grade: "B", color: "#F59E0B" };
    if (percentage >= 60) return { grade: "C", color: "#F59E0B" };
    if (percentage >= 50) return { grade: "D", color: "#EF4444" };
    return { grade: "F", color: "#EF4444" };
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

  const averageScore =
    results.length > 0
      ? (
          results.reduce((sum, r) => sum + r.percentage, 0) / results.length
        ).toFixed(1)
      : 0;

  return (
    <div className="results-page">
      <Navbar />

      <div className="results-container">
        <div className="page-header fade-in">
          <h1>
            <FaChartBar /> Exam Results
          </h1>
          <p>View your performance and track your progress</p>
        </div>

        <div className="results-summary fade-in">
          <div className="summary-card">
            <FaTrophy className="summary-icon" style={{ color: "#F59E0B" }} />
            <div>
              <h3>{averageScore}%</h3>
              <p>Average Score</p>
            </div>
          </div>

          <div className="summary-card">
            <FaCheckCircle
              className="summary-icon"
              style={{ color: "#10B981" }}
            />
            <div>
              <h3>{results.filter((r) => r.status === "PASSED").length}</h3>
              <p>Exams Passed</p>
            </div>
          </div>

          <div className="summary-card">
            <FaBook className="summary-icon" style={{ color: "#667eea" }} />
            <div>
              <h3>{results.length}</h3>
              <p>Total Exams</p>
            </div>
          </div>
        </div>

        <div className="results-list fade-in">
          <h2>All Completed Exams</h2>

          {results.length === 0 ? (
            <div className="empty-state">
              <div className="empty-icon">
                <FaBook />
              </div>
              <h3>No Completed Exams Yet</h3>
              <p>
                You haven't completed any exams yet. Start taking exams to see
                your results here.
              </p>
              <button
                className="btn btn-primary"
                onClick={() => navigate("/student/exams")}
              >
                Browse Available Exams
              </button>
            </div>
          ) : (
            results.map((result) => {
              const gradeInfo = getGrade(result.percentage);
              return (
                <div key={result.id} className="result-card">
                  <div className="result-header">
                    <div className="result-title-section">
                      <h3>{result.examTitle}</h3>
                      <p className="result-date">
                        📅 Completed on {result.date}
                      </p>
                    </div>
                    <div className="result-badges">
                      <div
                        className="grade-badge"
                        style={{ background: gradeInfo.color }}
                      >
                        {gradeInfo.grade}
                      </div>
                      {result.status === "PASSED" ? (
                        <span className="badge badge-success">
                          <FaCheckCircle /> Passed
                        </span>
                      ) : (
                        <span className="badge badge-danger">
                          <FaTimesCircle /> Failed
                        </span>
                      )}
                    </div>
                  </div>

                  <div className="result-stats">
                    <div className="stat">
                      <span className="stat-icon">📊</span>
                      <div className="stat-content">
                        <span className="stat-label">Score</span>
                        <span className="stat-value">
                          {result.obtainedMarks}/{result.totalMarks}
                        </span>
                      </div>
                    </div>

                    <div className="stat">
                      <span className="stat-icon">📈</span>
                      <div className="stat-content">
                        <span className="stat-label">Percentage</span>
                        <span className="stat-value">{result.percentage}%</span>
                      </div>
                    </div>

                    <div className="stat">
                      <span className="stat-icon">✅</span>
                      <div className="stat-content">
                        <span className="stat-label">Correct Answers</span>
                        <span className="stat-value">
                          {result.correctAnswers}/{result.totalQuestions}
                        </span>
                      </div>
                    </div>
                  </div>

                  <div className="result-progress">
                    <div className="progress-label">
                      <span>Performance</span>
                      <span>{result.percentage}%</span>
                    </div>
                    <div className="progress-bar-container">
                      <div
                        className="result-progress-fill"
                        style={{
                          width: `${result.percentage}%`,
                          background: gradeInfo.color,
                        }}
                      ></div>
                    </div>
                  </div>

                  <button
                    className="view-details-btn"
                    onClick={() =>
                      navigate(`/student/result/${result.attemptId}`)
                    }
                  >
                    📋 View Detailed Results
                  </button>
                </div>
              );
            })
          )}
        </div>
      </div>

      {selectedResult && (
        <div className="modal-overlay" onClick={() => setSelectedResult(null)}>
          <div
            className="modal-content result-detail"
            onClick={(e) => e.stopPropagation()}
          >
            <h2>{selectedResult.examTitle}</h2>
            <p className="detail-subject">{selectedResult.subject}</p>

            <div className="detail-grid">
              <div className="detail-item">
                <span>Total Marks:</span>
                <strong>{selectedResult.totalMarks}</strong>
              </div>
              <div className="detail-item">
                <span>Obtained Marks:</span>
                <strong>{selectedResult.obtainedMarks}</strong>
              </div>
              <div className="detail-item">
                <span>Passing Marks:</span>
                <strong>{selectedResult.passingMarks}</strong>
              </div>
              <div className="detail-item">
                <span>Percentage:</span>
                <strong>{selectedResult.percentage}%</strong>
              </div>
              <div className="detail-item">
                <span>Correct Answers:</span>
                <strong>
                  {selectedResult.correctAnswers}/
                  {selectedResult.totalQuestions}
                </strong>
              </div>
              <div className="detail-item">
                <span>Time Taken:</span>
                <strong>{selectedResult.timeTaken} minutes</strong>
              </div>
              <div className="detail-item">
                <span>Exam Date:</span>
                <strong>
                  {new Date(selectedResult.date).toLocaleDateString()}
                </strong>
              </div>
              <div className="detail-item">
                <span>Grade:</span>
                <strong
                  style={{ color: getGrade(selectedResult.percentage).color }}
                >
                  {getGrade(selectedResult.percentage).grade}
                </strong>
              </div>
            </div>

            <button
              className="btn btn-primary btn-block mt-3"
              onClick={() => setSelectedResult(null)}
            >
              Close
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default ExamResults;
