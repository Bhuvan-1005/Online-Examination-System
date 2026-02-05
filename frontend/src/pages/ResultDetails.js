import React, { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import Navbar from "../components/Navbar";
import {
  FaCheckCircle,
  FaTimesCircle,
  FaTrophy,
  FaArrowLeft,
} from "react-icons/fa";
import "./ResultDetails.css";

const API_BASE_URL = "http://localhost:8080/api";

const ResultDetails = () => {
  const { attemptId } = useParams();
  const navigate = useNavigate();
  const [result, setResult] = useState(null);
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchResultDetails();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [attemptId]);

  const fetchResultDetails = async () => {
    try {
      // Fetch detailed question results
      const detailsResponse = await fetch(
        `${API_BASE_URL}/results/details?attemptId=${attemptId}`,
        {
          method: "GET",
          headers: {
            "Content-Type": "application/json",
          },
        }
      );
      const detailsData = await detailsResponse.json();
      setResult(detailsData);

      // Calculate summary from details
      if (detailsData.details) {
        const totalMarks = detailsData.details.reduce(
          (sum, q) => sum + q.marks,
          0
        );
        const correctCount = detailsData.details.filter(
          (q) => q.isCorrect
        ).length;
        const obtainedMarks = detailsData.details
          .filter((q) => q.isCorrect)
          .reduce((sum, q) => sum + q.marks, 0);
        const percentage =
          totalMarks > 0
            ? Math.round((obtainedMarks / totalMarks) * 100 * 10) / 10
            : 0;

        setSummary({
          totalQuestions: detailsData.details.length,
          correctAnswers: correctCount,
          wrongAnswers: detailsData.details.length - correctCount,
          totalMarks,
          obtainedMarks,
          percentage,
          isPassed: percentage >= 50,
        });
      }

      setLoading(false);
    } catch (error) {
      console.error("Error fetching result details:", error);
      setLoading(false);
    }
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

  if (!result || !result.details) {
    return (
      <div>
        <Navbar />
        <div className="error-container">
          <h2>Result not found</h2>
          <button onClick={() => navigate("/student/results")}>
            Back to Results
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="result-details-page">
      <Navbar />

      <div className="result-details-container">
        <button
          className="back-button"
          onClick={() => navigate("/student/results")}
        >
          <FaArrowLeft /> Back to Results
        </button>

        {summary && (
          <div className="result-summary-card">
            <div className="result-icon">
              {summary.isPassed ? (
                <FaTrophy className="trophy-icon" />
              ) : (
                <FaTimesCircle className="fail-icon" />
              )}
            </div>
            <h1>Exam Results</h1>
            <div
              className={`result-status ${
                summary.isPassed ? "passed" : "failed"
              }`}
            >
              {summary.isPassed ? "PASSED" : "FAILED"}
            </div>
            <div className="score-details">
              <div className="score-item">
                <span className="label">Score:</span>
                <span className="value">
                  {summary.obtainedMarks} / {summary.totalMarks}
                </span>
              </div>
              <div className="score-item">
                <span className="label">Percentage:</span>
                <span className="value">{summary.percentage}%</span>
              </div>
              <div className="score-item">
                <span className="label">Correct Answers:</span>
                <span className="value">
                  {summary.correctAnswers} / {summary.totalQuestions}
                </span>
              </div>
            </div>
          </div>
        )}

        <div className="questions-review">
          <h2>Question Review</h2>
          {result.details.map((question, index) => (
            <div
              key={question.questionId}
              className={`question-review-card ${
                question.isCorrect ? "correct" : "incorrect"
              }`}
            >
              <div className="question-header">
                <h3>
                  {question.isCorrect ? (
                    <FaCheckCircle className="correct-icon" />
                  ) : (
                    <FaTimesCircle className="wrong-icon" />
                  )}
                  Question {index + 1}
                </h3>
                <span className="marks-badge">
                  {question.isCorrect ? question.marks : 0} / {question.marks}{" "}
                  marks
                </span>
              </div>

              <p className="question-text">{question.questionText}</p>

              <div className="answer-review">
                {/* Show for MCQ and TRUE_FALSE */}
                {(question.questionType === "MCQ" ||
                  question.questionType === "TRUE_FALSE") && (
                  <>
                    <div
                      className={`answer-item ${
                        question.isCorrect ? "correct" : "wrong"
                      }`}
                    >
                      <span className="answer-label">Your Answer:</span>
                      <span className="answer-value">
                        {question.selectedAnswer || "Not answered"}
                      </span>
                    </div>
                    <div className="answer-item correct-answer">
                      <span className="answer-label">Correct Answer:</span>
                      <span className="answer-value">
                        {question.correctAnswer || "N/A"}
                      </span>
                    </div>
                  </>
                )}

                {/* Show for SHORT_ANSWER */}
                {question.questionType === "SHORT_ANSWER" && (
                  <>
                    <div className="answer-item">
                      <span className="answer-label">Your Answer:</span>
                      <span className="answer-value">
                        {question.submittedAnswer || "Not answered"}
                      </span>
                    </div>
                    <div className="answer-item correct-answer">
                      <span className="answer-label">Expected Answer:</span>
                      <span className="answer-value">
                        {question.correctAnswer || "Manual evaluation required"}
                      </span>
                    </div>
                  </>
                )}
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};

export default ResultDetails;
