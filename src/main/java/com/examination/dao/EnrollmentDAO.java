package com.examination.dao;

import com.examination.config.DatabaseConfig;
import com.examination.model.Enrollment;
import com.examination.model.Enrollment.EnrollmentStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class for Enrollment entity
 */
public class EnrollmentDAO {
    private Connection connection;

    public EnrollmentDAO() {
        try {
            this.connection = DatabaseConfig.getInstance().getConnection();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Create a new enrollment
     */
    public boolean createEnrollment(Enrollment enrollment) {
        String sql = "INSERT INTO enrollments (student_id, subject_id, status) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, enrollment.getStudentId());
            stmt.setInt(2, enrollment.getSubjectId());
            stmt.setString(3, enrollment.getStatus().name());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    enrollment.setEnrollmentId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating enrollment: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Find enrollment by ID
     */
    public Enrollment findById(int enrollmentId) {
        String sql = "SELECT * FROM enrollments WHERE enrollment_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractEnrollmentFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding enrollment by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get enrollments by student
     */
    public List<Enrollment> getEnrollmentsByStudent(int studentId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT * FROM enrollments WHERE student_id = ? ORDER BY enrollment_date DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                enrollments.add(extractEnrollmentFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting enrollments by student: " + e.getMessage());
            e.printStackTrace();
        }
        return enrollments;
    }

    /**
     * Get enrollments by subject
     */
    public List<Enrollment> getEnrollmentsBySubject(int subjectId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT * FROM enrollments WHERE subject_id = ? ORDER BY enrollment_date DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                enrollments.add(extractEnrollmentFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting enrollments by subject: " + e.getMessage());
            e.printStackTrace();
        }
        return enrollments;
    }

    /**
     * Check if student is enrolled in subject
     */
    public boolean isStudentEnrolled(int studentId, int subjectId) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND subject_id = ? AND status = 'ACTIVE'";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, subjectId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking enrollment: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Update enrollment status
     */
    public boolean updateEnrollmentStatus(int enrollmentId, EnrollmentStatus status) {
        String sql = "UPDATE enrollments SET status = ? WHERE enrollment_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            stmt.setInt(2, enrollmentId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating enrollment status: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Helper method to extract Enrollment from ResultSet
     */
    private Enrollment extractEnrollmentFromResultSet(ResultSet rs) throws SQLException {
        Enrollment enrollment = new Enrollment();
        enrollment.setEnrollmentId(rs.getInt("enrollment_id"));
        enrollment.setStudentId(rs.getInt("student_id"));
        enrollment.setSubjectId(rs.getInt("subject_id"));
        enrollment.setEnrollmentDate(rs.getTimestamp("enrollment_date"));
        enrollment.setStatus(EnrollmentStatus.valueOf(rs.getString("status")));
        return enrollment;
    }
}
