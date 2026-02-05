import React from "react";
import {
  BrowserRouter as Router,
  Routes,
  Route,
  Navigate,
} from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";
import Login from "./pages/Login";
import Register from "./pages/Register";
import StudentDashboard from "./pages/StudentDashboard";
import InstructorDashboard from "./pages/InstructorDashboard";
import ExamList from "./pages/ExamList";
import TakeExam from "./pages/TakeExam";
import ExamResults from "./pages/ExamResults";
import ResultDetails from "./pages/ResultDetails";
import CreateExam from "./pages/CreateExam";
import SubjectList from "./pages/SubjectList";
import ViewReports from "./pages/ViewReports";
import PrivateRoute from "./components/PrivateRoute";
import "./App.css";

function App() {
  return (
    <AuthProvider>
      <Router>
        <div className="App">
          <Routes>
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />

            {/* Student Routes */}
            <Route
              path="/student/dashboard"
              element={
                <PrivateRoute role="STUDENT">
                  <StudentDashboard />
                </PrivateRoute>
              }
            />
            <Route
              path="/student/exams"
              element={
                <PrivateRoute role="STUDENT">
                  <ExamList />
                </PrivateRoute>
              }
            />
            <Route
              path="/student/exam/:examId"
              element={
                <PrivateRoute role="STUDENT">
                  <TakeExam />
                </PrivateRoute>
              }
            />
            <Route
              path="/student/results"
              element={
                <PrivateRoute role="STUDENT">
                  <ExamResults />
                </PrivateRoute>
              }
            />
            <Route
              path="/student/result/:attemptId"
              element={
                <PrivateRoute role="STUDENT">
                  <ResultDetails />
                </PrivateRoute>
              }
            />
            <Route
              path="/student/subjects"
              element={
                <PrivateRoute role="STUDENT">
                  <SubjectList />
                </PrivateRoute>
              }
            />

            {/* Instructor Routes */}
            <Route
              path="/instructor/dashboard"
              element={
                <PrivateRoute role="INSTRUCTOR">
                  <InstructorDashboard />
                </PrivateRoute>
              }
            />
            <Route
              path="/instructor/create-exam"
              element={
                <PrivateRoute role="INSTRUCTOR">
                  <CreateExam />
                </PrivateRoute>
              }
            />
            <Route
              path="/instructor/exams"
              element={
                <PrivateRoute role="INSTRUCTOR">
                  <ExamList />
                </PrivateRoute>
              }
            />
            <Route
              path="/instructor/reports"
              element={
                <PrivateRoute role="INSTRUCTOR">
                  <ViewReports />
                </PrivateRoute>
              }
            />

            <Route path="/" element={<Navigate to="/login" />} />
          </Routes>
        </div>
      </Router>
    </AuthProvider>
  );
}

export default App;
