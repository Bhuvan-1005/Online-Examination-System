package com.examination.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Result entity class
 */
public class Result {
    private int resultId;
    private int attemptId;
    private int studentId;
    private int examId;
    private int totalMarks;
    private BigDecimal marksObtained;
    private BigDecimal percentage;
    private String grade;
    private ResultStatus resultStatus;
    private String remarks;
    private int evaluatedBy;
    private Timestamp evaluatedAt;

    public enum ResultStatus {
        PASS, FAIL
    }

    // Constructors
    public Result() {}

    public Result(int attemptId, int studentId, int examId, int totalMarks,
                  BigDecimal marksObtained, BigDecimal percentage, ResultStatus resultStatus) {
        this.attemptId = attemptId;
        this.studentId = studentId;
        this.examId = examId;
        this.totalMarks = totalMarks;
        this.marksObtained = marksObtained;
        this.percentage = percentage;
        this.resultStatus = resultStatus;
    }

    // Getters and Setters
    public int getResultId() {
        return resultId;
    }

    public void setResultId(int resultId) {
        this.resultId = resultId;
    }

    public int getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(int attemptId) {
        this.attemptId = attemptId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public int getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(int totalMarks) {
        this.totalMarks = totalMarks;
    }

    public BigDecimal getMarksObtained() {
        return marksObtained;
    }

    public void setMarksObtained(BigDecimal marksObtained) {
        this.marksObtained = marksObtained;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public ResultStatus getResultStatus() {
        return resultStatus;
    }

    public void setResultStatus(ResultStatus resultStatus) {
        this.resultStatus = resultStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public int getEvaluatedBy() {
        return evaluatedBy;
    }

    public void setEvaluatedBy(int evaluatedBy) {
        this.evaluatedBy = evaluatedBy;
    }

    public Timestamp getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(Timestamp evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }

    @Override
    public String toString() {
        return "Result{" +
                "resultId=" + resultId +
                ", attemptId=" + attemptId +
                ", studentId=" + studentId +
                ", examId=" + examId +
                ", marksObtained=" + marksObtained +
                ", percentage=" + percentage +
                ", grade='" + grade + '\'' +
                ", resultStatus=" + resultStatus +
                '}';
    }
}
