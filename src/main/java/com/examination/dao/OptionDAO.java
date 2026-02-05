package com.examination.dao;

import com.examination.config.DatabaseConfig;
import com.examination.model.Option;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class for Option entity
 */
public class OptionDAO {
    private Connection connection;

    public OptionDAO() {
        try {
            this.connection = DatabaseConfig.getInstance().getConnection();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Create a new option
     */
    public boolean createOption(Option option) {
        String sql = "INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, option.getQuestionId());
            stmt.setString(2, option.getOptionText());
            stmt.setBoolean(3, option.isCorrect());
            stmt.setInt(4, option.getOptionOrder());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    option.setOptionId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating option: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Get options by question
     */
    public List<Option> getOptionsByQuestion(int questionId) {
        List<Option> options = new ArrayList<>();
        String sql = "SELECT * FROM options WHERE question_id = ? ORDER BY option_order";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                options.add(extractOptionFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting options by question: " + e.getMessage());
            e.printStackTrace();
        }
        return options;
    }

    /**
     * Find option by ID
     */
    public Option findById(int optionId) {
        String sql = "SELECT * FROM options WHERE option_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, optionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractOptionFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding option by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Update option
     */
    public boolean updateOption(Option option) {
        String sql = "UPDATE options SET option_text = ?, is_correct = ?, option_order = ? WHERE option_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, option.getOptionText());
            stmt.setBoolean(2, option.isCorrect());
            stmt.setInt(3, option.getOptionOrder());
            stmt.setInt(4, option.getOptionId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating option: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Delete option
     */
    public boolean deleteOption(int optionId) {
        String sql = "DELETE FROM options WHERE option_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, optionId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting option: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Helper method to extract Option from ResultSet
     */
    private Option extractOptionFromResultSet(ResultSet rs) throws SQLException {
        Option option = new Option();
        option.setOptionId(rs.getInt("option_id"));
        option.setQuestionId(rs.getInt("question_id"));
        option.setOptionText(rs.getString("option_text"));
        option.setCorrect(rs.getBoolean("is_correct"));
        option.setOptionOrder(rs.getInt("option_order"));
        return option;
    }
}
