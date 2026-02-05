import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import Navbar from "../components/Navbar";
import {
  FaClipboardList,
  FaClock,
  FaCalendar,
  FaBook,
  FaPlay,
} from "react-icons/fa";
import "./ExamList.css";

const API_BASE_URL = "http://localhost:8080/api";

const ExamList = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [exams, setExams] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchExams();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const fetchExams = async () => {
    try {
      // Fetch exams
      const response = await fetch(`${API_BASE_URL}/exams`, {
        method: "GET",
        headers: {
          "Content-Type": "application/json",
        },
      });

      const data = await response.json();

      // Fetch student's results
      let attemptedExamIds = new Set();
      try {
        const resultsResponse = await fetch(
          `${API_BASE_URL}/results?studentId=${user.userId}`,
          {
            method: "GET",
            headers: {
              "Content-Type": "application/json",
            },
          }
        );
        const resultsData = await resultsResponse.json();
        if (resultsData.results) {
          attemptedExamIds = new Set(resultsData.results.map((r) => r.examId));
        }
      } catch (error) {
        console.error("Error fetching results:", error);
      }

      if (data.exams) {
        // Transform API response to match component's expected structure
        const transformedExams = data.exams.map((exam) => {
          const isAttempted = attemptedExamIds.has(exam.examId);
          return {
            id: exam.examId,
            title: exam.examTitle,
            description: exam.description,
            date: exam.examDate
              ? new Date(exam.examDate).toLocaleDateString()
              : "TBD",
            duration: exam.durationMinutes,
            totalMarks: exam.totalMarks,
            passingMarks: exam.passingMarks,
            status: isAttempted ? "completed" : "upcoming",
          };
        });

        setExams(transformedExams);
      }

      setLoading(false);
    } catch (error) {
      console.error("Error fetching exams:", error);
      setLoading(false);
    }
  };

  const handleStartExam = (examId) => {
    navigate(`/student/exam/${examId}`);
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
    <div className="exam-list-page">
      <Navbar />

      <div className="exam-list-container">
        <div className="page-header fade-in">
          <h1>
            <FaClipboardList /> Available Exams
          </h1>
          <p>Browse and take your scheduled exams</p>
        </div>

        <div className="exams-grid fade-in">
          {exams.length === 0 ? (
            <div className="no-exams">
              <FaClipboardList size={64} />
              <h3>No exams found</h3>
              <p>There are no exams matching your filter criteria</p>
            </div>
          ) : (
            exams.map((exam) => (
              <div key={exam.id} className="exam-card">
                <div className="exam-card-header">
                  <h3>{exam.title}</h3>
                  <span className={`status-badge ${exam.status}`}>
                    {exam.status === "completed"
                      ? "✓ Completed"
                      : "📝 Available"}
                  </span>
                </div>

                <div className="exam-card-body">
                  <p className="exam-description">{exam.description}</p>

                  <div className="exam-details">
                    <div className="detail-item">
                      <FaBook />
                      <span>{exam.subject}</span>
                    </div>
                    <div className="detail-item">
                      <FaCalendar />
                      <span>{new Date(exam.date).toLocaleDateString()}</span>
                    </div>
                    <div className="detail-item">
                      <FaClock />
                      <span>{exam.duration} minutes</span>
                    </div>
                  </div>

                  <div className="exam-marks">
                    <span>
                      Total Marks: <strong>{exam.totalMarks}</strong>
                    </span>
                    <span>
                      Passing: <strong>{exam.passingMarks}</strong>
                    </span>
                  </div>
                </div>

                <div className="exam-card-footer">
                  {exam.status === "completed" ? (
                    <button
                      className="btn btn-outline btn-block"
                      onClick={() => navigate("/student/results")}
                    >
                      📊 View Results
                    </button>
                  ) : (
                    <button
                      className="btn btn-primary btn-block"
                      onClick={() => handleStartExam(exam.id)}
                    >
                      <FaPlay /> Start Exam
                    </button>
                  )}
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
};

export default ExamList;
