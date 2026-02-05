package com.examination.dao;

import com.examination.config.DatabaseConfig;
import com.examination.model.StudentAnswer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class for StudentAnswer entity
 */
public class StudentAnswerDAO {
    private Connection connection;

    public StudentAnswerDAO() {
        try {
            this.connection = DatabaseConfig.getInstance().getConnection();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Create a new student answer
     */
    public boolean createStudentAnswer(StudentAnswer answer) {
        String sql = "INSERT INTO student_answers (attempt_id, question_id, answer_text, selected_option_id, is_correct, marks_obtained) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, answer.getAttemptId());
            stmt.setInt(2, answer.getQuestionId());
            stmt.setString(3, answer.getAnswerText());
            
            if (answer.getSelectedOptionId() > 0) {
                stmt.setInt(4, answer.getSelectedOptionId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            
            stmt.setBoolean(5, answer.isCorrect());
            stmt.setBigDecimal(6, answer.getMarksAwarded());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    answer.setAnswerId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating student answer: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Find answer by ID
     */
    public StudentAnswer findById(int answerId) {
        String sql = "SELECT * FROM student_answers WHERE answer_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, answerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractStudentAnswerFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding student answer by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get answers by attempt
     */
    public List<StudentAnswer> getAnswersByAttempt(int attemptId) {
        List<StudentAnswer> answers = new ArrayList<>();
        String sql = "SELECT * FROM student_answers WHERE attempt_id = ? ORDER BY question_id";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, attemptId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                answers.add(extractStudentAnswerFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting answers by attempt: " + e.getMessage());
            e.printStackTrace();
        }
        return answers;
    }

    /**
     * Update student answer
     */
    public boolean updateStudentAnswer(StudentAnswer answer) {
        String sql = "UPDATE student_answers SET answer_text = ?, selected_option_id = ?, is_correct = ?, marks_obtained = ? WHERE answer_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, answer.getAnswerText());
            
            if (answer.getSelectedOptionId() > 0) {
                stmt.setInt(2, answer.getSelectedOptionId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            
            stmt.setBoolean(3, answer.isCorrect());
            stmt.setBigDecimal(4, answer.getMarksAwarded());
            stmt.setInt(5, answer.getAnswerId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating student answer: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Helper method to extract StudentAnswer from ResultSet
     */
    private StudentAnswer extractStudentAnswerFromResultSet(ResultSet rs) throws SQLException {
        StudentAnswer answer = new StudentAnswer();
        answer.setAnswerId(rs.getInt("answer_id"));
        answer.setAttemptId(rs.getInt("attempt_id"));
        answer.setQuestionId(rs.getInt("question_id"));
        answer.setAnswerText(rs.getString("answer_text"));
        answer.setSelectedOptionId(rs.getInt("selected_option_id"));
        answer.setCorrect(rs.getBoolean("is_correct"));
        answer.setMarksAwarded(rs.getBigDecimal("marks_obtained"));
        answer.setAnsweredAt(rs.getTimestamp("answered_at"));
        return answer;
    }
}
