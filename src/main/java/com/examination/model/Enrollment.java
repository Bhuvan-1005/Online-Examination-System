package com.examination.model;

import java.sql.Timestamp;

/**
 * Enrollment entity class for student-subject enrollment
 */
public class Enrollment {
    private int enrollmentId;
    private int studentId;
    private int subjectId;
    private Timestamp enrollmentDate;
    private EnrollmentStatus status;
    private Timestamp completionDate;

    public enum EnrollmentStatus {
        ACTIVE, COMPLETED, DROPPED
    }

    // Constructors
    public Enrollment() {}

    public Enrollment(int studentId, int subjectId) {
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.status = EnrollmentStatus.ACTIVE;
    }

    // Getters and Setters
    public int getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(int enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public Timestamp getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(Timestamp enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    public Timestamp getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(Timestamp completionDate) {
        this.completionDate = completionDate;
    }

    @Override
    public String toString() {
        return "Enrollment{" +
                "enrollmentId=" + enrollmentId +
                ", studentId=" + studentId +
                ", subjectId=" + subjectId +
                ", status=" + status +
                ", enrollmentDate=" + enrollmentDate +
                '}';
    }
}
