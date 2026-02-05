package com.examination.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * StudentAnswer entity class for tracking student answers
 */
public class StudentAnswer {
    private int answerId;
    private int attemptId;
    private int questionId;
    private String answerText;
    private int selectedOptionId;
    private boolean isCorrect;
    private BigDecimal marksAwarded;
    private Timestamp answeredAt;

    // Constructors
    public StudentAnswer() {}

    public StudentAnswer(int attemptId, int questionId, String answerText) {
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.answerText = answerText;
        this.marksAwarded = BigDecimal.ZERO;
    }

    public StudentAnswer(int attemptId, int questionId, int selectedOptionId) {
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.selectedOptionId = selectedOptionId;
        this.marksAwarded = BigDecimal.ZERO;
    }

    // Getters and Setters
    public int getAnswerId() {
        return answerId;
    }

    public void setAnswerId(int answerId) {
        this.answerId = answerId;
    }

    public int getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(int attemptId) {
        this.attemptId = attemptId;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }

    public int getSelectedOptionId() {
        return selectedOptionId;
    }

    public void setSelectedOptionId(int selectedOptionId) {
        this.selectedOptionId = selectedOptionId;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setCorrect(boolean correct) {
        isCorrect = correct;
    }

    public BigDecimal getMarksAwarded() {
        return marksAwarded;
    }

    public void setMarksAwarded(BigDecimal marksAwarded) {
        this.marksAwarded = marksAwarded;
    }

    public Timestamp getAnsweredAt() {
        return answeredAt;
    }

    public void setAnsweredAt(Timestamp answeredAt) {
        this.answeredAt = answeredAt;
    }

    @Override
    public String toString() {
        return "StudentAnswer{" +
                "answerId=" + answerId +
                ", attemptId=" + attemptId +
                ", questionId=" + questionId +
                ", selectedOptionId=" + selectedOptionId +
                ", isCorrect=" + isCorrect +
                ", marksAwarded=" + marksAwarded +
                '}';
    }
}
