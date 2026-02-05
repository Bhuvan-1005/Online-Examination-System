import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import Navbar from "../components/Navbar";
import {
  FaClipboardList,
  FaTrophy,
  FaBook,
  FaChartLine,
  FaClock,
  FaCheckCircle,
} from "react-icons/fa";
import "./StudentDashboard.css";

const StudentDashboard = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [stats, setStats] = useState({
    totalExams: 0,
    completedExams: 0,
    upcomingExams: 0,
    averageScore: 0,
    enrolledSubjects: 0,
  });
  const [recentExams, setRecentExams] = useState([]);
  const [upcomingExams, setUpcomingExams] = useState([]);
  const [enrolledSubjects, setEnrolledSubjects] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchDashboardData = async () => {
      try {
        // Fetch all active exams
        const examsResp = await fetch("http://localhost:8080/api/exams");
        const examsData = await examsResp.json();
        const exams = examsData.exams || [];

        // Fetch student results
        const studentId = user?.userId;
        let results = [];
        if (studentId) {
          const resResp = await fetch(
            `http://localhost:8080/api/results?studentId=${studentId}`
          );
          const resData = await resResp.json();
          results = resData.results || [];
        }

        // Compute stats
        const now = new Date();
        const upcoming = exams.filter(
          (e) => e.examDate && new Date(e.examDate) > now
        );
        const completedCount = results.length;
        const totalExams = exams.length;
        const avgScore =
          results.length > 0
            ? Math.round(
                (results.reduce((s, r) => s + (r.percentage || 0), 0) /
                  results.length) *
                  10
              ) / 10
            : 0;

        // recent exams from results (use evaluatedAt or null)
        const recent = results.slice(0, 5).map((r) => ({
          id: r.resultId,
          title: r.examTitle || `Exam ${r.examId}`,
          subject: null,
          score:
            r.percentage ||
            Math.round(
              ((r.marksObtained || 0) / Math.max(1, r.totalMarks || 1)) * 100
            ),
          date: r.evaluatedAt || null,
          status: r.resultStatus || "Completed",
          attemptId: r.attemptId,
        }));

        const upcomingList = upcoming.map((e) => ({
          id: e.examId,
          title: e.examTitle,
          subject: e.subjectName || null,
          date: e.examDate,
          time: null,
          duration: e.durationMinutes || e.duration || null,
        }));

        // derive enrolled subjects from exams related to student's results and upcoming exams
        const enrolledSubjectSet = new Set();
        const enrolledSubjectsData = [];
        results.forEach((r) => {
          const exam = exams.find((ex) => ex.examId === r.examId);
          if (exam && exam.subjectName)
            enrolledSubjectSet.add(exam.subjectName);
        });
        upcoming.forEach((e) => {
          if (e.subjectName) enrolledSubjectSet.add(e.subjectName);
        });

        // Fetch enrolled subjects directly from enrollments API
        try {
          const enrollmentsResp = await fetch(
            `http://localhost:8080/api/enrollments?studentId=${studentId}`
          );
          const enrollmentsData = await enrollmentsResp.json();
          const enrollments = enrollmentsData.enrollments || [];

          // Add enrolled subjects to the list
          enrolledSubjectsData.push(...enrollments);
        } catch (error) {
          console.error("Error fetching enrollments:", error);
        }

        setStats({
          totalExams,
          completedExams: completedCount,
          upcomingExams: upcomingList.length,
          averageScore: avgScore,
          enrolledSubjects: enrolledSubjectsData.length,
        });

        setRecentExams(recent);
        setUpcomingExams(upcomingList);
        setEnrolledSubjects(enrolledSubjectsData);
        setLoading(false);
      } catch (error) {
        console.error("Error fetching dashboard data:", error);
        setLoading(false);
      }
    };

    if (user) fetchDashboardData();
  }, [user]);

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
    <div className="dashboard-page">
      <Navbar />

      <div className="dashboard-container">
        <div className="dashboard-header fade-in">
          <h1>Welcome back, {user?.fullName}!</h1>
          <p>Here's your academic progress overview</p>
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
                background: "linear-gradient(135deg, #f093fb 0%, #f5576c 100%)",
              }}
            >
              <FaCheckCircle />
            </div>
            <div className="stat-info">
              <h3>{stats.completedExams}</h3>
              <p>Completed</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)",
              }}
            >
              <FaClock />
            </div>
            <div className="stat-info">
              <h3>{stats.upcomingExams}</h3>
              <p>Upcoming</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)",
              }}
            >
              <FaTrophy />
            </div>
            <div className="stat-info">
              <h3>{stats.averageScore}%</h3>
              <p>Average Score</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #fa709a 0%, #fee140 100%)",
              }}
            >
              <FaBook />
            </div>
            <div className="stat-info">
              <h3>{stats.enrolledSubjects}</h3>
              <p>Enrolled Subjects</p>
            </div>
          </div>

          <div className="stat-card">
            <div
              className="stat-icon"
              style={{
                background: "linear-gradient(135deg, #30cfd0 0%, #330867 100%)",
              }}
            >
              <FaChartLine />
            </div>
            <div className="stat-info">
              <h3>Top 10%</h3>
              <p>Class Rank</p>
            </div>
          </div>
        </div>

        <div className="dashboard-content">
          <div className="content-section fade-in">
            <div className="section-header">
              <h2>
                <FaCheckCircle /> Recent Exam Results
              </h2>
              <button
                className="btn btn-outline"
                onClick={() => navigate("/student/results")}
              >
                View All Results
              </button>
            </div>

            <div className="exams-list">
              {recentExams.map((exam) => (
                <div key={exam.id} className="exam-item">
                  <div className="exam-info">
                    <h3>{exam.title}</h3>
                    <p className="exam-subject">{exam.subject}</p>
                    <p className="exam-date">
                      {new Date(exam.date).toLocaleDateString()}
                    </p>
                  </div>
                  <div className="exam-score">
                    <div
                      className={`score-badge ${
                        exam.score >= 80
                          ? "high"
                          : exam.score >= 60
                          ? "medium"
                          : "low"
                      }`}
                    >
                      {exam.score}%
                    </div>
                    <span className="badge badge-success">{exam.status}</span>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="content-section fade-in">
            <div className="section-header">
              <h2>
                <FaClock /> Upcoming Exams
              </h2>
              <button
                className="btn btn-outline"
                onClick={() => navigate("/student/exams")}
              >
                View All Exams
              </button>
            </div>

            <div className="upcoming-list">
              {upcomingExams.map((exam) => (
                <div key={exam.id} className="upcoming-item">
                  <div className="upcoming-info">
                    <h3>{exam.title}</h3>
                    <p className="exam-subject">{exam.subject}</p>
                    <div className="exam-details">
                      <span>
                        <FaClock /> {exam.duration} minutes
                      </span>
                      <span>
                        {new Date(exam.date).toLocaleDateString()} at{" "}
                        {exam.time}
                      </span>
                    </div>
                  </div>
                  <button
                    className="btn btn-primary"
                    onClick={() => navigate(`/student/exam/${exam.id}`)}
                  >
                    Start Exam
                  </button>
                </div>
              ))}
            </div>
          </div>

          <div className="content-section fade-in">
            <div className="section-header">
              <h2>
                <FaBook /> Enrolled Subjects
              </h2>
            </div>

            <div className="subjects-grid">
              {enrolledSubjects.length > 0 ? (
                enrolledSubjects.map((subject, index) => {
                  const gradients = [
                    "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                    "linear-gradient(135deg, #f093fb 0%, #f5576c 100%)",
                    "linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)",
                    "linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)",
                    "linear-gradient(135deg, #fa709a 0%, #fee140 100%)",
                  ];
                  return (
                    <div
                      key={subject.id}
                      className="subject-card"
                      style={{
                        background: gradients[index % gradients.length],
                      }}
                    >
                      <div className="subject-icon">
                        <FaBook />
                      </div>
                      <div className="subject-info">
                        <h3>{subject.name || subject.subjectName}</h3>
                        <p className="subject-code">
                          {subject.code || subject.subjectCode || "N/A"}
                        </p>
                        <p className="subject-instructor">
                          Professor: {subject.instructorName || "N/A"}
                        </p>
                      </div>
                    </div>
                  );
                })
              ) : (
                <p className="no-data">No enrolled subjects yet</p>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default StudentDashboard;
