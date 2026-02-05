package com.examination.dao;

import com.examination.config.DatabaseConfig;
import com.examination.model.ExamAttempt;
import com.examination.model.ExamAttempt.AttemptStatus;
import com.examination.model.ExamAttempt.ResultStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class for ExamAttempt entity
 */
public class ExamAttemptDAO {
    private Connection connection;

    public ExamAttemptDAO() {
        try {
            this.connection = DatabaseConfig.getInstance().getConnection();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Create a new exam attempt
     */
    public boolean createExamAttempt(ExamAttempt attempt) {
        String sql = "INSERT INTO exam_attempts (exam_id, student_id, status, total_score, percentage, result) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, attempt.getExamId());
            stmt.setInt(2, attempt.getStudentId());
            stmt.setString(3, attempt.getStatus().name());
            stmt.setBigDecimal(4, attempt.getTotalScore());
            stmt.setBigDecimal(5, attempt.getPercentage());
            stmt.setString(6, attempt.getResult().name());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    attempt.setAttemptId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating exam attempt: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Find attempt by ID
     */
    public ExamAttempt findById(int attemptId) {
        String sql = "SELECT * FROM exam_attempts WHERE attempt_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, attemptId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractExamAttemptFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding exam attempt by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get attempts by student
     */
    public List<ExamAttempt> getAttemptsByStudent(int studentId) {
        List<ExamAttempt> attempts = new ArrayList<>();
        String sql = "SELECT * FROM exam_attempts WHERE student_id = ? ORDER BY start_time DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                attempts.add(extractExamAttemptFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting attempts by student: " + e.getMessage());
            e.printStackTrace();
        }
        return attempts;
    }

    /**
     * Get attempts by exam
     */
    public List<ExamAttempt> getAttemptsByExam(int examId) {
        List<ExamAttempt> attempts = new ArrayList<>();
        String sql = "SELECT * FROM exam_attempts WHERE exam_id = ? ORDER BY start_time DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, examId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                attempts.add(extractExamAttemptFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting attempts by exam: " + e.getMessage());
            e.printStackTrace();
        }
        return attempts;
    }

    /**
     * Check if student has already attempted exam
     */
    public boolean hasAttempted(int studentId, int examId) {
        String sql = "SELECT COUNT(*) FROM exam_attempts WHERE student_id = ? AND exam_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, examId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking attempt: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Update exam attempt
     */
    public boolean updateExamAttempt(ExamAttempt attempt) {
        String sql = "UPDATE exam_attempts SET end_time = ?, status = ?, total_score = ?, percentage = ?, result = ? WHERE attempt_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setTimestamp(1, attempt.getEndTime());
            stmt.setString(2, attempt.getStatus().name());
            stmt.setBigDecimal(3, attempt.getTotalScore());
            stmt.setBigDecimal(4, attempt.getPercentage());
            stmt.setString(5, attempt.getResult().name());
            stmt.setInt(6, attempt.getAttemptId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating exam attempt: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Helper method to extract ExamAttempt from ResultSet
     */
    private ExamAttempt extractExamAttemptFromResultSet(ResultSet rs) throws SQLException {
        ExamAttempt attempt = new ExamAttempt();
        attempt.setAttemptId(rs.getInt("attempt_id"));
        attempt.setExamId(rs.getInt("exam_id"));
        attempt.setStudentId(rs.getInt("student_id"));
        attempt.setStartTime(rs.getTimestamp("start_time"));
        attempt.setEndTime(rs.getTimestamp("end_time"));
        attempt.setStatus(AttemptStatus.valueOf(rs.getString("status")));
        attempt.setTotalScore(rs.getBigDecimal("total_score"));
        attempt.setPercentage(rs.getBigDecimal("percentage"));
        attempt.setResult(ResultStatus.valueOf(rs.getString("result")));
        return attempt;
    }
}
