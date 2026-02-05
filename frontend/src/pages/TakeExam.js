import React, { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import Navbar from "../components/Navbar";
import { FaClock, FaCheckCircle, FaQuestionCircle } from "react-icons/fa";
import "./TakeExam.css";

const API_BASE_URL = "http://localhost:8080/api";

const TakeExam = () => {
  const { examId } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();

  const [exam, setExam] = useState(null);
  const [questions, setQuestions] = useState([]);
  const [attemptId, setAttemptId] = useState(null);
  const [currentQuestion, setCurrentQuestion] = useState(0);
  const [answers, setAnswers] = useState({});
  const [timeLeft, setTimeLeft] = useState(0);
  const [loading, setLoading] = useState(true);
  const [showConfirmation, setShowConfirmation] = useState(false);
  const [showInstructions, setShowInstructions] = useState(true);
  const [examStarted, setExamStarted] = useState(false);

  useEffect(() => {
    fetchExamData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [examId]);

  useEffect(() => {
    if (examStarted && timeLeft > 0) {
      const timer = setTimeout(() => setTimeLeft(timeLeft - 1), 1000);
      return () => clearTimeout(timer);
    } else if (examStarted && timeLeft === 0 && exam) {
      handleSubmit();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [timeLeft, examStarted]);

  const fetchExamData = async () => {
    try {
      // Start the exam and get questions
      const response = await fetch(`${API_BASE_URL}/exams/start`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          examId: parseInt(examId),
          studentId: user.userId,
        }),
      });

      const data = await response.json();

      if (data.success) {
        setAttemptId(data.attemptId);

        // Get exam details from the questions data
        const examDetails = {
          id: examId,
          title: data.examTitle || "Exam",
          totalMarks: data.questions.reduce((sum, q) => sum + q.marks, 0),
          duration: data.durationMinutes || 120,
        };

        setExam(examDetails);
        setQuestions(data.questions);
        setTimeLeft(examDetails.duration * 60); // Convert to seconds
        setShowInstructions(true);
      } else {
        alert("Failed to start exam: " + (data.error || "Unknown error"));
        navigate("/student/exams");
      }

      setLoading(false);
    } catch (error) {
      console.error("Error fetching exam:", error);
      alert("Failed to load exam. Please try again.");
      setLoading(false);
    }
  };

  const handleAnswerSelect = (questionId, optionId) => {
    setAnswers({ ...answers, [questionId]: optionId });
  };

  const handleNext = () => {
    if (currentQuestion < questions.length - 1) {
      setCurrentQuestion(currentQuestion + 1);
    }
  };

  const handlePrevious = () => {
    if (currentQuestion > 0) {
      setCurrentQuestion(currentQuestion - 1);
    }
  };

  const handleSubmit = async () => {
    try {
      if (!attemptId) {
        alert("No active exam attempt found.");
        return;
      }

      // Format answers for submission - handle different question types
      const formattedAnswers = questions.map((q) => {
        const answer = answers[q.questionId];

        if (q.questionType === "MCQ" || q.questionType === "TRUE_FALSE") {
          // Both MCQ and TRUE_FALSE use optionId selection
          return {
            questionId: q.questionId,
            selectedOptionId: answer || null,
            answerText: null,
          };
        } else {
          // SHORT_ANSWER
          return {
            questionId: q.questionId,
            selectedOptionId: null,
            answerText: answer || "",
          };
        }
      });

      // Submit exam answers
      const response = await fetch(`${API_BASE_URL}/exams/submit`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          attemptId: attemptId,
          answers: formattedAnswers,
        }),
      });

      const data = await response.json();

      if (data.success) {
        // Navigate to detailed results page
        navigate(`/student/result/${data.attemptId}`);
      } else {
        alert("Failed to submit exam: " + (data.error || "Unknown error"));
      }
    } catch (error) {
      console.error("Error submitting exam:", error);
      alert("Failed to submit exam. Please try again.");
    }
  };

  const startExam = () => {
    setShowInstructions(false);
    setExamStarted(true);
  };

  const formatTime = (seconds) => {
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    const secs = seconds % 60;
    return `${hours.toString().padStart(2, "0")}:${minutes
      .toString()
      .padStart(2, "0")}:${secs.toString().padStart(2, "0")}`;
  };

  const getQuestionTypeIcon = (type) => {
    switch (type) {
      case "MCQ":
        return "📝";
      case "TRUE_FALSE":
        return "✓✗";
      case "SHORT_ANSWER":
        return "✍️";
      default:
        return "❓";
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

  // Check if exam data and questions are loaded
  if (!exam || questions.length === 0) {
    return (
      <div className="take-exam-page">
        <Navbar />
        <div className="error-state-container">
          <div className="error-state-card">
            <div className="error-icon-wrapper">
              <div className="error-icon">
                <FaQuestionCircle />
              </div>
            </div>
            <h2>No Exam Questions Available</h2>
            <p className="error-message">
              We couldn't load the exam questions at this time. This might be
              because:
            </p>
            <ul className="error-reasons">
              <li>📋 The exam hasn't been configured with questions yet</li>
              <li>⏰ The exam period may have ended</li>
              <li>🔧 There might be a temporary technical issue</li>
            </ul>
            <div className="error-actions">
              <button
                className="btn btn-primary"
                onClick={() => navigate("/student/exams")}
              >
                <FaClock /> Back to Exams
              </button>
              <button className="btn btn-outline" onClick={fetchExamData}>
                🔄 Try Again
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }

  const question = questions[currentQuestion];

  // Additional safety check for current question
  if (!question) {
    return (
      <div className="take-exam-page">
        <Navbar />
        <div className="error-state-container">
          <div className="error-state-card">
            <div className="error-icon-wrapper">
              <div className="error-icon warning">
                <FaQuestionCircle />
              </div>
            </div>
            <h2>Question Not Found</h2>
            <p className="error-message">
              The current question could not be loaded. Please go back and try
              again.
            </p>
            <div className="error-actions">
              <button
                className="btn btn-primary"
                onClick={() => navigate("/student/exams")}
              >
                <FaClock /> Back to Exams
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }

  const answeredCount = Object.keys(answers).length;
  const totalQuestions = questions.length;

  // Show instructions screen
  if (showInstructions) {
    return (
      <div className="take-exam-page">
        <Navbar />
        <div className="instructions-container">
          <div className="instructions-card">
            <div className="instructions-header">
              <h1>📋 Exam Instructions</h1>
              <div className="exam-meta">
                <span className="exam-badge">🎯 {exam.title || "Exam"}</span>
                <span className="time-badge">
                  ⏱️ Duration: {exam.duration} minutes
                </span>
                <span className="marks-badge">
                  💯 Total Marks: {exam.totalMarks}
                </span>
              </div>
            </div>

            <div className="instructions-content">
              <h3>🔔 Important Guidelines</h3>
              <ul className="instructions-list">
                <li>
                  <strong>Time Limit:</strong> You have{" "}
                  <strong>{exam.duration} minutes</strong> to complete this
                  exam. The timer will start as soon as you click "Start Exam".
                </li>
                <li>
                  <strong>Questions:</strong> This exam contains{" "}
                  <strong>{totalQuestions} questions</strong> worth{" "}
                  <strong>{exam.totalMarks} marks</strong> in total.
                </li>
                <li>
                  <strong>Question Types:</strong>
                  <ul className="question-types">
                    <li>📝 Multiple Choice Questions (MCQ)</li>
                    <li>✓✗ True/False Questions</li>
                    <li>✍️ Short Answer Questions</li>
                  </ul>
                </li>
                <li>
                  <strong>Navigation:</strong> You can navigate between
                  questions using the "Previous" and "Next" buttons, or by
                  clicking on question numbers in the navigator.
                </li>
                <li>
                  <strong>Answering:</strong> Make sure to answer all questions.
                  You can review and change your answers before submitting.
                </li>
                <li>
                  <strong>Auto-Submit:</strong> The exam will be automatically
                  submitted when the timer reaches zero.
                </li>
                <li>
                  <strong>Submission:</strong> Once submitted, you cannot change
                  your answers. Make sure to review before clicking "Submit
                  Exam".
                </li>
              </ul>

              <div className="good-luck">
                <h2>🌟 Good Luck! 🌟</h2>
                <p>
                  Take your time, read each question carefully, and do your
                  best!
                </p>
              </div>
            </div>

            <div className="instructions-footer">
              <button
                className="btn btn-outline"
                onClick={() => navigate("/student/exams")}
              >
                Cancel
              </button>
              <button className="btn btn-primary btn-large" onClick={startExam}>
                🚀 Start Exam
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="take-exam-page">
      <Navbar />

      <div className="exam-header">
        <div className="exam-info">
          <h2>{exam.title || "Exam"}</h2>
          <p>{exam.subject || ""}</p>
        </div>
        <div className="exam-timer">
          <FaClock />
          <span className={timeLeft < 300 ? "warning" : ""}>
            {formatTime(timeLeft)}
          </span>
        </div>
      </div>

      <div className="exam-container">
        <div className="exam-progress">
          <div className="progress-info">
            <span>
              Question {currentQuestion + 1} of {totalQuestions}
            </span>
            <span>{answeredCount} answered</span>
          </div>
          <div className="progress-bar">
            <div
              className="progress-fill"
              style={{
                width: `${((currentQuestion + 1) / totalQuestions) * 100}%`,
              }}
            ></div>
          </div>
        </div>

        <div className="question-card fade-in">
          <div className="question-header">
            <h3>
              <FaQuestionCircle /> Question {currentQuestion + 1}
            </h3>
            <div className="question-badges">
              <span className="type-badge">
                {getQuestionTypeIcon(question.questionType)}{" "}
                {question.questionType.replace("_", " ")}
              </span>
              <span className="marks-badge">💯 {question.marks} marks</span>
            </div>
          </div>

          <p className="question-text">{question.questionText}</p>

          {/* Render options for MCQ and TRUE_FALSE */}
          {question.options && question.options.length > 0 && (
            <div className="options-list">
              {question.options.map((option) => (
                <div
                  key={option.optionId}
                  className={`option-item ${
                    answers[question.questionId] === option.optionId
                      ? "selected"
                      : ""
                  }`}
                  onClick={() =>
                    handleAnswerSelect(question.questionId, option.optionId)
                  }
                >
                  <div className="option-radio">
                    {answers[question.questionId] === option.optionId && (
                      <FaCheckCircle />
                    )}
                  </div>
                  <span>{option.optionText}</span>
                </div>
              ))}
            </div>
          )}

          {/* Render textarea for SHORT_ANSWER */}
          {question.questionType === "SHORT_ANSWER" && (
            <div className="short-answer-section">
              <textarea
                className="short-answer-input"
                rows="6"
                placeholder="Type your answer here..."
                value={answers[question.questionId] || ""}
                onChange={(e) =>
                  handleAnswerSelect(question.questionId, e.target.value)
                }
              />
            </div>
          )}
        </div>

        <div className="exam-navigation">
          <button
            className="btn btn-outline"
            onClick={handlePrevious}
            disabled={currentQuestion === 0}
          >
            Previous
          </button>

          <button
            className="btn btn-danger"
            onClick={() => setShowConfirmation(true)}
          >
            Submit Exam
          </button>

          {currentQuestion < questions.length - 1 ? (
            <button className="btn btn-primary" onClick={handleNext}>
              Next
            </button>
          ) : (
            <button
              className="btn btn-secondary"
              onClick={() => setShowConfirmation(true)}
            >
              Finish
            </button>
          )}
        </div>

        <div className="question-navigator">
          <h4>All Questions</h4>
          <div className="question-grid">
            {questions.map((q, index) => (
              <button
                key={q.questionId}
                className={`question-number ${
                  currentQuestion === index ? "current" : ""
                } ${answers[q.questionId] ? "answered" : ""}`}
                onClick={() => setCurrentQuestion(index)}
              >
                {index + 1}
              </button>
            ))}
          </div>
        </div>
      </div>

      {showConfirmation && (
        <div
          className="modal-overlay"
          onClick={() => setShowConfirmation(false)}
        >
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <h3>Submit Exam?</h3>
            <p>
              You have answered {answeredCount} out of {totalQuestions}{" "}
              questions.
            </p>
            <p>Are you sure you want to submit?</p>
            <div className="modal-actions">
              <button
                className="btn btn-outline"
                onClick={() => setShowConfirmation(false)}
              >
                Cancel
              </button>
              <button className="btn btn-primary" onClick={handleSubmit}>
                Yes, Submit
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default TakeExam;
