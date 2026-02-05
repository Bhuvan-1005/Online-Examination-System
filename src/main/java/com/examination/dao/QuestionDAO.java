package com.examination.dao;

import com.examination.config.DatabaseConfig;
import com.examination.model.Question;
import com.examination.model.Question.QuestionType;
import com.examination.model.Question.DifficultyLevel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class for Question entity
 */
public class QuestionDAO {
    private Connection connection;

    public QuestionDAO() {
        try {
            this.connection = DatabaseConfig.getInstance().getConnection();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Create a new question
     */
    public boolean createQuestion(Question question) {
        String sql = "INSERT INTO questions (exam_id, question_text, question_type, marks, difficulty_level, correct_answer) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, question.getExamId());
            stmt.setString(2, question.getQuestionText());
            stmt.setString(3, question.getQuestionType().name());
            stmt.setInt(4, question.getMarks());
            stmt.setString(5, question.getDifficultyLevel().name());
            stmt.setString(6, question.getCorrectAnswer());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    question.setQuestionId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating question: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Find question by ID
     */
    public Question findById(int questionId) {
        String sql = "SELECT * FROM questions WHERE question_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractQuestionFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding question by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get questions by exam
     */
    public List<Question> getQuestionsByExam(int examId) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE exam_id = ? ORDER BY question_id";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, examId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                questions.add(extractQuestionFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting questions by exam: " + e.getMessage());
            e.printStackTrace();
        }
        return questions;
    }

    /**
     * Update question
     */
    public boolean updateQuestion(Question question) {
        String sql = "UPDATE questions SET question_text = ?, question_type = ?, marks = ?, " +
                     "difficulty_level = ?, correct_answer = ? WHERE question_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, question.getQuestionText());
            stmt.setString(2, question.getQuestionType().name());
            stmt.setInt(3, question.getMarks());
            stmt.setString(4, question.getDifficultyLevel().name());
            stmt.setString(5, question.getCorrectAnswer());
            stmt.setInt(6, question.getQuestionId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating question: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Delete question
     */
    public boolean deleteQuestion(int questionId) {
        String sql = "DELETE FROM questions WHERE question_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting question: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Helper method to extract Question from ResultSet
     */
    private Question extractQuestionFromResultSet(ResultSet rs) throws SQLException {
        Question question = new Question();
        question.setQuestionId(rs.getInt("question_id"));
        question.setExamId(rs.getInt("exam_id"));
        question.setQuestionText(rs.getString("question_text"));
        question.setQuestionType(QuestionType.valueOf(rs.getString("question_type")));
        question.setMarks(rs.getInt("marks"));
        question.setDifficultyLevel(DifficultyLevel.valueOf(rs.getString("difficulty_level")));
        question.setCorrectAnswer(rs.getString("correct_answer"));
        question.setCreatedAt(rs.getTimestamp("created_at"));
        question.setUpdatedAt(rs.getTimestamp("updated_at"));
        return question;
    }
}
