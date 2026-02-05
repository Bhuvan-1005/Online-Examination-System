import React, { useState, useEffect } from "react";
import { useAuth } from "../context/AuthContext";
import Navbar from "../components/Navbar";
import { FaBook, FaUsers } from "react-icons/fa";
import "./SubjectList.css";

const API_BASE_URL = "http://localhost:8080/api";

const SubjectList = () => {
  const { user } = useAuth();
  const [subjects, setSubjects] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchSubjects();
  }, []);

  const fetchSubjects = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/subjects`, {
        method: "GET",
        headers: {
          "Content-Type": "application/json",
        },
      });

      const data = await response.json();

      if (data.subjects) {
        const transformedSubjects = data.subjects.map((subject) => ({
          id: subject.subjectId || subject.id,
          name: subject.subjectName || subject.name,
          code: subject.subjectCode || subject.code,
          description: subject.description,
          instructorId: subject.instructorId,
          instructorName: subject.instructorName,
          students: 0, // Can be enhanced later
        }));

        setSubjects(transformedSubjects);
      }

      setLoading(false);
    } catch (error) {
      console.error("Error fetching subjects:", error);
      setLoading(false);
    }
  };

  const handleEnroll = async (subjectId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/subjects/enroll`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          studentId: user.userId,
          subjectId: subjectId,
        }),
      });

      const data = await response.json();

      if (response.ok && data.success) {
        alert("Enrolled successfully!");
        fetchSubjects(); // Refresh the list
      } else {
        alert(data.error || "Failed to enroll");
      }
    } catch (error) {
      console.error("Error enrolling:", error);
      alert("Failed to enroll. Please try again.");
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

  return (
    <div className="subjects-page">
      <Navbar />

      <div className="subjects-container">
        <div className="page-header fade-in">
          <h1>
            <FaBook /> Subjects
          </h1>
          <p>Browse available subjects and courses</p>
        </div>

        <div className="subjects-grid fade-in">
          {subjects.map((subject, index) => {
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
                style={{ background: gradients[index % gradients.length] }}
              >
                <div className="subject-card-content">
                  <div className="subject-header">
                    <div className="subject-icon-box">
                      <FaBook />
                    </div>
                    <span className="subject-code">{subject.code}</span>
                  </div>

                  <h3>{subject.name}</h3>
                  <p className="subject-description">
                    {subject.description || "No description available"}
                  </p>

                  <div className="subject-info">
                    <div className="info-item">
                      <span>Professor: {subject.instructorName || "N/A"}</span>
                    </div>
                    <div className="info-item">
                      <FaUsers />
                      <span>{subject.students} students enrolled</span>
                    </div>
                  </div>

                  <button
                    className="btn btn-enroll"
                    onClick={() => handleEnroll(subject.id)}
                  >
                    Enroll Now
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};

export default SubjectList;
