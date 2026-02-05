package com.examination.dao;

import com.examination.config.DatabaseConfig;
import com.examination.model.Result;
import com.examination.model.Result.ResultStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class for Result entity
 */
public class ResultDAO {
    private Connection connection;

    public ResultDAO() {
        try {
            this.connection = DatabaseConfig.getInstance().getConnection();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Create a new result
     */
    public boolean createResult(Result result) {
        String sql = "INSERT INTO results (attempt_id, student_id, exam_id, total_marks, marks_obtained, " +
                     "percentage, grade, result_status, remarks, evaluated_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, result.getAttemptId());
            stmt.setInt(2, result.getStudentId());
            stmt.setInt(3, result.getExamId());
            stmt.setInt(4, result.getTotalMarks());
            stmt.setBigDecimal(5, result.getMarksObtained());
            stmt.setBigDecimal(6, result.getPercentage());
            stmt.setString(7, result.getGrade());
            stmt.setString(8, result.getResultStatus().name());
            stmt.setString(9, result.getRemarks());
            
            if (result.getEvaluatedBy() > 0) {
                stmt.setInt(10, result.getEvaluatedBy());
            } else {
                stmt.setNull(10, Types.INTEGER);
            }

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    result.setResultId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating result: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Find result by ID
     */
    public Result findById(int resultId) {
        String sql = "SELECT * FROM results WHERE result_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, resultId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractResultFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding result by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Find result by attempt
     */
    public Result findByAttempt(int attemptId) {
        String sql = "SELECT * FROM results WHERE attempt_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, attemptId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractResultFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding result by attempt: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get results by student
     */
    public List<Result> getResultsByStudent(int studentId) {
        List<Result> results = new ArrayList<>();
        String sql = "SELECT * FROM results WHERE student_id = ? ORDER BY evaluated_at DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                results.add(extractResultFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting results by student: " + e.getMessage());
            e.printStackTrace();
        }
        return results;
    }

    /**
     * Get results by exam
     */
    public List<Result> getResultsByExam(int examId) {
        List<Result> results = new ArrayList<>();
        String sql = "SELECT * FROM results WHERE exam_id = ? ORDER BY percentage DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, examId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                results.add(extractResultFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting results by exam: " + e.getMessage());
            e.printStackTrace();
        }
        return results;
    }

    /**
     * Update result
     */
    public boolean updateResult(Result result) {
        String sql = "UPDATE results SET marks_obtained = ?, percentage = ?, grade = ?, result_status = ?, remarks = ?, evaluated_by = ? WHERE result_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setBigDecimal(1, result.getMarksObtained());
            stmt.setBigDecimal(2, result.getPercentage());
            stmt.setString(3, result.getGrade());
            stmt.setString(4, result.getResultStatus().name());
            stmt.setString(5, result.getRemarks());
            
            if (result.getEvaluatedBy() > 0) {
                stmt.setInt(6, result.getEvaluatedBy());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }
            
            stmt.setInt(7, result.getResultId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating result: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Helper method to extract Result from ResultSet
     */
    private Result extractResultFromResultSet(ResultSet rs) throws SQLException {
        Result result = new Result();
        result.setResultId(rs.getInt("result_id"));
        result.setAttemptId(rs.getInt("attempt_id"));
        result.setStudentId(rs.getInt("student_id"));
        result.setExamId(rs.getInt("exam_id"));
        result.setTotalMarks(rs.getInt("total_marks"));
        result.setMarksObtained(rs.getBigDecimal("marks_obtained"));
        result.setPercentage(rs.getBigDecimal("percentage"));
        result.setGrade(rs.getString("grade"));
        result.setResultStatus(ResultStatus.valueOf(rs.getString("result_status")));
        result.setRemarks(rs.getString("remarks"));
        result.setEvaluatedBy(rs.getInt("evaluated_by"));
        result.setEvaluatedAt(rs.getTimestamp("evaluated_at"));
        return result;
    }
}
