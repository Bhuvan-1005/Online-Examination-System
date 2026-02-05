package com.examination.dao;

import com.examination.config.DatabaseConfig;
import com.examination.model.Subject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class for Subject entity
 */
public class SubjectDAO {
    private Connection connection;

    public SubjectDAO() {
        try {
            this.connection = DatabaseConfig.getInstance().getConnection();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Create a new subject
     */
    public boolean createSubject(Subject subject) {
        String sql = "INSERT INTO subjects (subject_code, subject_name, description, instructor_id, is_active) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, subject.getSubjectCode());
            stmt.setString(2, subject.getSubjectName());
            stmt.setString(3, subject.getDescription());
            stmt.setInt(4, subject.getInstructorId());
            stmt.setBoolean(5, subject.isActive());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    subject.setSubjectId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating subject: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Find subject by ID
     */
    public Subject findById(int subjectId) {
        String sql = "SELECT * FROM subjects WHERE subject_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractSubjectFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding subject by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get all active subjects
     */
    public List<Subject> getAllActiveSubjects() {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM subjects WHERE is_active = true ORDER BY subject_code";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                subjects.add(extractSubjectFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all active subjects: " + e.getMessage());
            e.printStackTrace();
        }
        return subjects;
    }

    /**
     * Get subjects by instructor
     */
    public List<Subject> getSubjectsByInstructor(int instructorId) {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM subjects WHERE instructor_id = ? AND is_active = true ORDER BY subject_code";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, instructorId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                subjects.add(extractSubjectFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting subjects by instructor: " + e.getMessage());
            e.printStackTrace();
        }
        return subjects;
    }

    /**
     * Update subject
     */
    public boolean updateSubject(Subject subject) {
        String sql = "UPDATE subjects SET subject_name = ?, description = ?, instructor_id = ?, is_active = ? WHERE subject_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, subject.getSubjectName());
            stmt.setString(2, subject.getDescription());
            stmt.setInt(3, subject.getInstructorId());
            stmt.setBoolean(4, subject.isActive());
            stmt.setInt(5, subject.getSubjectId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating subject: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Helper method to extract Subject from ResultSet
     */
    private Subject extractSubjectFromResultSet(ResultSet rs) throws SQLException {
        Subject subject = new Subject();
        subject.setSubjectId(rs.getInt("subject_id"));
        subject.setSubjectCode(rs.getString("subject_code"));
        subject.setSubjectName(rs.getString("subject_name"));
        subject.setDescription(rs.getString("description"));
        subject.setInstructorId(rs.getInt("instructor_id"));
        subject.setActive(rs.getBoolean("is_active"));
        subject.setCreatedAt(rs.getTimestamp("created_at"));
        subject.setUpdatedAt(rs.getTimestamp("updated_at"));
        return subject;
    }
}
