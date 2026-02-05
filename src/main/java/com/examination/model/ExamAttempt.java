package com.examination.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * ExamAttempt entity class
 */
public class ExamAttempt {
    private int attemptId;
    private int examId;
    private int studentId;
    private Timestamp startTime;
    private Timestamp endTime;
    private AttemptStatus status;
    private BigDecimal totalScore;
    private BigDecimal percentage;
    private ResultStatus result;

    public enum AttemptStatus {
        IN_PROGRESS, SUBMITTED, EVALUATED
    }

    public enum ResultStatus {
        PASS, FAIL, PENDING
    }

    // Constructors
    public ExamAttempt() {}

    public ExamAttempt(int examId, int studentId) {
        this.examId = examId;
        this.studentId = studentId;
        this.status = AttemptStatus.IN_PROGRESS;
        this.totalScore = BigDecimal.ZERO;
        this.percentage = BigDecimal.ZERO;
        this.result = ResultStatus.PENDING;
    }

    // Getters and Setters
    public int getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(int attemptId) {
        this.attemptId = attemptId;
    }

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public Timestamp getStartTime() {
        return startTime;
    }

    public void setStartTime(Timestamp startTime) {
        this.startTime = startTime;
    }

    public Timestamp getEndTime() {
        return endTime;
    }

    public void setEndTime(Timestamp endTime) {
        this.endTime = endTime;
    }

    public AttemptStatus getStatus() {
        return status;
    }

    public void setStatus(AttemptStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public ResultStatus getResult() {
        return result;
    }

    public void setResult(ResultStatus result) {
        this.result = result;
    }

    @Override
    public String toString() {
        return "ExamAttempt{" +
                "attemptId=" + attemptId +
                ", examId=" + examId +
                ", studentId=" + studentId +
                ", status=" + status +
                ", totalScore=" + totalScore +
                ", percentage=" + percentage +
                ", result=" + result +
                '}';
    }
}
