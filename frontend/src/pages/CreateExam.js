import React, { useState, useEffect } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import Navbar from "../components/Navbar";
import { FaPlus, FaTrash, FaCheck } from "react-icons/fa";
import "./CreateExam.css";

const API_BASE_URL = "http://localhost:8080/api";

const CreateExam = () => {
  const navigate = useNavigate();
  const { user } = useAuth();
  const [searchParams] = useSearchParams();
  const editExamId = searchParams.get("edit");
  const [isEditMode, setIsEditMode] = useState(false);
  const [subjects, setSubjects] = useState([]);
  const [examData, setExamData] = useState({
    title: "",
    subjectId: "",
    description: "",
    date: "",
    startTime: "",
    endTime: "",
    duration: "",
    totalMarks: "",
    passingMarks: "",
  });
  const [questions, setQuestions] = useState([]);

  useEffect(() => {
    fetchSubjects();
    if (editExamId) {
      setIsEditMode(true);
      fetchExamData(editExamId);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [editExamId]);

  const fetchSubjects = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/subjects`);
      const data = await response.json();
      if (data.subjects) {
        setSubjects(data.subjects);
      }
    } catch (error) {
      console.error("Error fetching subjects:", error);
    }
  };

  const fetchExamData = async (examId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/exams/start`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          examId: parseInt(examId),
          studentId: user.userId,
        }),
      });

      if (!response.ok) {
        // Try alternative endpoint to get exam details
        const examResponse = await fetch(`${API_BASE_URL}/exams`);
        const examsData = await examResponse.json();
        const exam = examsData.exams?.find(
          (e) => e.examId === parseInt(examId)
        );

        if (exam) {
          setExamData({
            title: exam.examTitle || "",
            subjectId: exam.subjectId?.toString() || "",
            description: exam.description || "",
            date: exam.examDate || "",
            startTime: exam.startTime || "",
            endTime: exam.endTime || "",
            duration: exam.durationMinutes?.toString() || "",
            totalMarks: exam.totalMarks?.toString() || "",
            passingMarks: exam.passingMarks?.toString() || "",
          });

          // Fetch questions
          const questionsResponse = await fetch(`${API_BASE_URL}/exams/start`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              examId: parseInt(examId),
              studentId: user.userId,
            }),
          });
          const questionsData = await questionsResponse.json();

          if (questionsData.questions) {
            const formattedQuestions = questionsData.questions.map((q) => ({
              text: q.questionText,
              type: q.questionType,
              marks: q.marks.toString(),
              options:
                q.options?.map((opt) => ({
                  text: opt.optionText,
                  isCorrect: false, // We don't get this from API for security
                })) || [],
            }));
            setQuestions(formattedQuestions);
          }
        }
        return;
      }

      const data = await response.json();
      if (data.success) {
        setExamData({
          title: data.examTitle || "",
          subjectId: "", // Will need to fetch from exam details
          description: "",
          date: "",
          startTime: "",
          endTime: "",
          duration: data.durationMinutes?.toString() || "",
          totalMarks: "",
          passingMarks: "",
        });

        if (data.questions) {
          const formattedQuestions = data.questions.map((q) => ({
            text: q.questionText,
            type: q.questionType,
            marks: q.marks.toString(),
            options:
              q.options?.map((opt) => ({
                text: opt.optionText,
                isCorrect: false,
              })) || [],
          }));
          setQuestions(formattedQuestions);
        }
      }
    } catch (error) {
      console.error("Error fetching exam data:", error);
      alert("Failed to load exam data for editing");
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    // Calculate total marks from questions
    const calculatedTotal = questions.reduce(
      (sum, q) => sum + parseInt(q.marks),
      0
    );

    if (calculatedTotal !== parseInt(examData.totalMarks)) {
      alert(
        `Total marks mismatch! Questions total: ${calculatedTotal}, Exam total: ${examData.totalMarks}`
      );
      return;
    }

    try {
      const examPayload = {
        examTitle: examData.title,
        subjectId: parseInt(examData.subjectId),
        instructorId: user.userId,
        description: examData.description,
        durationMinutes: parseInt(examData.duration),
        totalMarks: parseInt(examData.totalMarks),
        passingMarks: parseInt(examData.passingMarks),
        examDate: examData.date,
        startTime: examData.startTime,
        endTime: examData.endTime,
      };

      let examId;

      if (isEditMode && editExamId) {
        // Update existing exam
        const examResponse = await fetch(
          `${API_BASE_URL}/exams/${editExamId}`,
          {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(examPayload),
          }
        );

        const examResult = await examResponse.json();

        if (!examResult.success) {
          alert("Failed to update exam");
          return;
        }

        examId = parseInt(editExamId);
        alert("Exam updated successfully!");
      } else {
        // Create new exam
        const examResponse = await fetch(`${API_BASE_URL}/exams`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(examPayload),
        });

        const examResult = await examResponse.json();

        if (!examResult.success) {
          alert("Failed to create exam");
          return;
        }

        examId = examResult.examId;
      }

      // Add each question with options (only for new exams, editing questions not implemented yet)
      if (!isEditMode) {
        for (const question of questions) {
          const questionPayload = {
            examId: examId,
            questionText: question.text,
            questionType: question.type,
            marks: parseInt(question.marks),
            difficultyLevel: question.difficulty,
            correctAnswer:
              question.type === "SHORT_ANSWER" ? question.shortAnswer : null,
            options:
              question.type === "MCQ" || question.type === "TRUE_FALSE"
                ? question.options.map((opt, idx) => ({
                    optionText: opt.text,
                    isCorrect: idx === question.correctAnswer,
                    optionOrder: idx + 1,
                  }))
                : [],
          };

          await fetch(`${API_BASE_URL}/exams/questions`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(questionPayload),
          });
        }
      }

      alert(
        isEditMode
          ? "Exam updated successfully!"
          : "Exam created successfully with all questions!"
      );
      navigate("/instructor/dashboard");
    } catch (error) {
      console.error("Error saving exam:", error);
      alert("Failed to save exam: " + error.message);
    }
  };

  const addQuestion = () => {
    setQuestions([
      ...questions,
      {
        id: Date.now(),
        text: "",
        type: "MCQ",
        options: [
          { id: 1, text: "" },
          { id: 2, text: "" },
          { id: 3, text: "" },
          { id: 4, text: "" },
        ],
        correctAnswer: 0,
        shortAnswer: "",
        marks: 5,
        difficulty: "MEDIUM",
      },
    ]);
  };

  const updateQuestion = (questionId, field, value) => {
    setQuestions(
      questions.map((q) => {
        if (q.id === questionId) {
          return { ...q, [field]: value };
        }
        return q;
      })
    );
  };

  const updateOption = (questionId, optionIndex, value) => {
    setQuestions(
      questions.map((q) => {
        if (q.id === questionId) {
          const newOptions = [...q.options];
          newOptions[optionIndex].text = value;
          return { ...q, options: newOptions };
        }
        return q;
      })
    );
  };

  const setCorrectOption = (questionId, optionIndex) => {
    setQuestions(
      questions.map((q) => {
        if (q.id === questionId) {
          return { ...q, correctAnswer: optionIndex };
        }
        return q;
      })
    );
  };

  const removeQuestion = (questionId) => {
    setQuestions(questions.filter((q) => q.id !== questionId));
  };

  return (
    <div className="create-exam-page">
      <Navbar />

      <div className="create-exam-container">
        <div className="page-header fade-in">
          <h1>{isEditMode ? "Edit Exam" : "Create New Exam"}</h1>
          <p>
            {isEditMode
              ? "Update exam details and configuration"
              : "Design and configure your examination"}
          </p>
        </div>

        <form onSubmit={handleSubmit} className="exam-form fade-in">
          <div className="form-section">
            <h2>Exam Details</h2>

            <div className="input-group">
              <label>Exam Title *</label>
              <input
                type="text"
                value={examData.title}
                onChange={(e) =>
                  setExamData({ ...examData, title: e.target.value })
                }
                required
              />
            </div>

            <div className="input-row">
              <div className="input-group">
                <label>Subject *</label>
                <select
                  value={examData.subjectId}
                  onChange={(e) =>
                    setExamData({ ...examData, subjectId: e.target.value })
                  }
                  required
                >
                  <option value="">Select Subject</option>
                  {subjects.map((subject) => (
                    <option key={subject.subjectId} value={subject.subjectId}>
                      {subject.subjectName}
                    </option>
                  ))}
                </select>
              </div>

              <div className="input-group">
                <label>Exam Date *</label>
                <input
                  type="date"
                  value={examData.date}
                  onChange={(e) =>
                    setExamData({ ...examData, date: e.target.value })
                  }
                  required
                />
              </div>
            </div>

            <div className="input-row">
              <div className="input-group">
                <label>Start Time *</label>
                <input
                  type="time"
                  value={examData.startTime}
                  onChange={(e) =>
                    setExamData({ ...examData, startTime: e.target.value })
                  }
                  required
                />
              </div>

              <div className="input-group">
                <label>End Time *</label>
                <input
                  type="time"
                  value={examData.endTime}
                  onChange={(e) =>
                    setExamData({ ...examData, endTime: e.target.value })
                  }
                  required
                />
              </div>

              <div className="input-group">
                <label>Duration (minutes) *</label>
                <input
                  type="number"
                  value={examData.duration}
                  onChange={(e) =>
                    setExamData({ ...examData, duration: e.target.value })
                  }
                  required
                />
              </div>
            </div>

            <div className="input-row">
              <div className="input-group">
                <label>Total Marks *</label>
                <input
                  type="number"
                  value={examData.totalMarks}
                  onChange={(e) =>
                    setExamData({ ...examData, totalMarks: e.target.value })
                  }
                  required
                />
              </div>

              <div className="input-group">
                <label>Passing Marks *</label>
                <input
                  type="number"
                  value={examData.passingMarks}
                  onChange={(e) =>
                    setExamData({ ...examData, passingMarks: e.target.value })
                  }
                  required
                />
              </div>
            </div>

            <div className="input-group">
              <label>Description</label>
              <textarea
                value={examData.description}
                onChange={(e) =>
                  setExamData({ ...examData, description: e.target.value })
                }
                rows="4"
              />
            </div>
          </div>

          <div className="form-section">
            <div className="section-header">
              <h2>Questions ({questions.length})</h2>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={addQuestion}
              >
                <FaPlus /> Add Question
              </button>
            </div>

            <div className="questions-list">
              {questions.map((q, index) => (
                <div key={q.id} className="question-card">
                  <div className="question-header">
                    <h4>Question {index + 1}</h4>
                    <button
                      type="button"
                      className="btn-remove"
                      onClick={() => removeQuestion(q.id)}
                      title="Remove question"
                    >
                      <FaTrash />
                    </button>
                  </div>

                  <div className="input-group">
                    <label>Question Text *</label>
                    <textarea
                      value={q.text}
                      onChange={(e) =>
                        updateQuestion(q.id, "text", e.target.value)
                      }
                      rows="3"
                      required
                    />
                  </div>

                  <div className="input-row">
                    <div className="input-group">
                      <label>Question Type *</label>
                      <select
                        value={q.type}
                        onChange={(e) =>
                          updateQuestion(q.id, "type", e.target.value)
                        }
                        required
                      >
                        <option value="MCQ">Multiple Choice</option>
                        <option value="TRUE_FALSE">True/False</option>
                        <option value="SHORT_ANSWER">Short Answer</option>
                      </select>
                    </div>

                    <div className="input-group">
                      <label>Marks *</label>
                      <input
                        type="number"
                        value={q.marks}
                        onChange={(e) =>
                          updateQuestion(q.id, "marks", e.target.value)
                        }
                        min="1"
                        required
                      />
                    </div>

                    <div className="input-group">
                      <label>Difficulty *</label>
                      <select
                        value={q.difficulty}
                        onChange={(e) =>
                          updateQuestion(q.id, "difficulty", e.target.value)
                        }
                        required
                      >
                        <option value="EASY">Easy</option>
                        <option value="MEDIUM">Medium</option>
                        <option value="HARD">Hard</option>
                      </select>
                    </div>
                  </div>

                  {(q.type === "MCQ" || q.type === "TRUE_FALSE") && (
                    <div className="options-section">
                      <label>Options (Select the correct answer) *</label>
                      {q.options.map((option, optIdx) => (
                        <div key={option.id} className="option-item">
                          <input
                            type="radio"
                            name={`correct-${q.id}`}
                            checked={q.correctAnswer === optIdx}
                            onChange={() => setCorrectOption(q.id, optIdx)}
                          />
                          <input
                            type="text"
                            value={option.text}
                            onChange={(e) =>
                              updateOption(q.id, optIdx, e.target.value)
                            }
                            placeholder={`Option ${optIdx + 1}`}
                            required
                          />
                          {q.correctAnswer === optIdx && (
                            <span className="correct-indicator">
                              <FaCheck /> Correct Answer
                            </span>
                          )}
                        </div>
                      ))}
                    </div>
                  )}

                  {q.type === "SHORT_ANSWER" && (
                    <div className="input-group">
                      <label>Expected Answer (for reference)</label>
                      <textarea
                        value={q.shortAnswer}
                        onChange={(e) =>
                          updateQuestion(q.id, "shortAnswer", e.target.value)
                        }
                        rows="2"
                        placeholder="Expected answer or keywords..."
                      />
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>

          <div className="form-actions">
            <button
              type="button"
              className="btn btn-outline"
              onClick={() => navigate("/instructor/dashboard")}
            >
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              {isEditMode ? "Update Exam" : "Create Exam"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CreateExam;
