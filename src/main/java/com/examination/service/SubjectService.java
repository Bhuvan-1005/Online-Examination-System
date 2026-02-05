package com.examination.service;

import com.examination.dao.SubjectDAO;
import com.examination.dao.EnrollmentDAO;
import com.examination.model.Subject;
import com.examination.model.Enrollment;

import java.util.List;

/**
 * Service class for Subject-related operations
 */
public class SubjectService {
    private SubjectDAO subjectDAO;
    private EnrollmentDAO enrollmentDAO;

    public SubjectService() {
        this.subjectDAO = new SubjectDAO();
        this.enrollmentDAO = new EnrollmentDAO();
    }

    /**
     * Create a new subject
     */
    public boolean createSubject(Subject subject) {
        return subjectDAO.createSubject(subject);
    }

    /**
     * Get subject by ID
     */
    public Subject getSubjectById(int subjectId) {
        return subjectDAO.findById(subjectId);
    }

    /**
     * Get all active subjects
     */
    public List<Subject> getAllActiveSubjects() {
        return subjectDAO.getAllActiveSubjects();
    }

    /**
     * Get subjects by instructor
     */
    public List<Subject> getSubjectsByInstructor(int instructorId) {
        return subjectDAO.getSubjectsByInstructor(instructorId);
    }

    /**
     * Enroll student in subject
     */
    public boolean enrollStudent(int studentId, int subjectId) {
        // Check if already enrolled
        if (enrollmentDAO.isStudentEnrolled(studentId, subjectId)) {
            System.out.println("Already enrolled in this subject!");
            return false;
        }

        Enrollment enrollment = new Enrollment(studentId, subjectId);
        if (enrollmentDAO.createEnrollment(enrollment)) {
            System.out.println("Enrollment successful!");
            return true;
        }
        return false;
    }

    /**
     * Get student enrollments
     */
    public List<Enrollment> getStudentEnrollments(int studentId) {
        return enrollmentDAO.getEnrollmentsByStudent(studentId);
    }

    /**
     * Get subject enrollments (for instructor)
     */
    public List<Enrollment> getSubjectEnrollments(int subjectId) {
        return enrollmentDAO.getEnrollmentsBySubject(subjectId);
    }

    /**
     * Update subject
     */
    public boolean updateSubject(Subject subject) {
        return subjectDAO.updateSubject(subject);
    }

    /**
     * Display all subjects
     */
    public void displayAllSubjects() {
        List<Subject> subjects = subjectDAO.getAllActiveSubjects();
        System.out.println("\n=== Available Subjects ===");
        System.out.printf("%-5s %-10s %-30s %-40s%n", 
                          "ID", "Code", "Subject Name", "Description");
        System.out.println("=".repeat(90));
        
        for (Subject subject : subjects) {
            System.out.printf("%-5d %-10s %-30s %-40s%n",
                            subject.getSubjectId(), subject.getSubjectCode(),
                            subject.getSubjectName(), 
                            subject.getDescription() != null ? subject.getDescription().substring(0, Math.min(40, subject.getDescription().length())) : "");
        }
    }
}
