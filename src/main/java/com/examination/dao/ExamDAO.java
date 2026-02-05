package com.examination.dao;

import com.examination.config.DatabaseConfig;
import com.examination.model.Exam;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class for Exam entity
 */
public class ExamDAO {
    private Connection connection;

    public ExamDAO() {
        try {
            this.connection = DatabaseConfig.getInstance().getConnection();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Create a new exam
     */
    public boolean createExam(Exam exam) {
        String sql = "INSERT INTO exams (exam_title, subject_id, instructor_id, description, duration_minutes, " +
                     "total_marks, passing_marks, exam_date, start_time, end_time, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, exam.getExamTitle());
            stmt.setInt(2, exam.getSubjectId());
            stmt.setInt(3, exam.getInstructorId());
            stmt.setString(4, exam.getDescription());
            stmt.setInt(5, exam.getDurationMinutes());
            stmt.setInt(6, exam.getTotalMarks());
            stmt.setInt(7, exam.getPassingMarks());
            stmt.setDate(8, exam.getExamDate());
            stmt.setTime(9, exam.getStartTime());
            stmt.setTime(10, exam.getEndTime());
            stmt.setBoolean(11, exam.isActive());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    exam.setExamId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating exam: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Find exam by ID
     */
    public Exam findById(int examId) {
        String sql = "SELECT * FROM exams WHERE exam_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, examId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractExamFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding exam by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get all active exams
     */
    public List<Exam> getAllActiveExams() {
        List<Exam> exams = new ArrayList<>();
        String sql = "SELECT * FROM exams WHERE is_active = true ORDER BY exam_date DESC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                exams.add(extractExamFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all active exams: " + e.getMessage());
            e.printStackTrace();
        }
        return exams;
    }

    /**
     * Get exams by subject
     */
    public List<Exam> getExamsBySubject(int subjectId) {
        List<Exam> exams = new ArrayList<>();
        String sql = "SELECT * FROM exams WHERE subject_id = ? AND is_active = true ORDER BY exam_date DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                exams.add(extractExamFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting exams by subject: " + e.getMessage());
            e.printStackTrace();
        }
        return exams;
    }

    /**
     * Get exams by instructor
     */
    public List<Exam> getExamsByInstructor(int instructorId) {
        List<Exam> exams = new ArrayList<>();
        String sql = "SELECT * FROM exams WHERE instructor_id = ? ORDER BY exam_date DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, instructorId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                exams.add(extractExamFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting exams by instructor: " + e.getMessage());
            e.printStackTrace();
        }
        return exams;
    }

    /**
     * Update exam
     */
    public boolean updateExam(Exam exam) {
        String sql = "UPDATE exams SET exam_title = ?, description = ?, duration_minutes = ?, " +
                     "total_marks = ?, passing_marks = ?, exam_date = ?, start_time = ?, end_time = ?, is_active = ? WHERE exam_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, exam.getExamTitle());
            stmt.setString(2, exam.getDescription());
            stmt.setInt(3, exam.getDurationMinutes());
            stmt.setInt(4, exam.getTotalMarks());
            stmt.setInt(5, exam.getPassingMarks());
            stmt.setDate(6, exam.getExamDate());
            stmt.setTime(7, exam.getStartTime());
            stmt.setTime(8, exam.getEndTime());
            stmt.setBoolean(9, exam.isActive());
            stmt.setInt(10, exam.getExamId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating exam: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Delete exam by ID
     */
    public boolean deleteExam(int examId) {
        String sql = "DELETE FROM exams WHERE exam_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, examId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting exam: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Helper method to extract Exam from ResultSet
     */
    private Exam extractExamFromResultSet(ResultSet rs) throws SQLException {
        Exam exam = new Exam();
        exam.setExamId(rs.getInt("exam_id"));
        exam.setExamTitle(rs.getString("exam_title"));
        exam.setSubjectId(rs.getInt("subject_id"));
        exam.setInstructorId(rs.getInt("instructor_id"));
        exam.setDescription(rs.getString("description"));
        exam.setDurationMinutes(rs.getInt("duration_minutes"));
        exam.setTotalMarks(rs.getInt("total_marks"));
        exam.setPassingMarks(rs.getInt("passing_marks"));
        exam.setExamDate(rs.getDate("exam_date"));
        exam.setStartTime(rs.getTime("start_time"));
        exam.setEndTime(rs.getTime("end_time"));
        exam.setActive(rs.getBoolean("is_active"));
        exam.setCreatedAt(rs.getTimestamp("created_at"));
        exam.setUpdatedAt(rs.getTimestamp("updated_at"));
        return exam;
    }
}
