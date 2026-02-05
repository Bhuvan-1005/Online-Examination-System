package com.examination.service;

import com.examination.dao.*;
import com.examination.model.*;
import com.examination.model.Question.QuestionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.List;

/**
 * Service class for Exam-related operations
 */
public class ExamService {
    private ExamDAO examDAO;
    private QuestionDAO questionDAO;
    private OptionDAO optionDAO;
    private ExamAttemptDAO attemptDAO;
    private StudentAnswerDAO answerDAO;
    private ResultDAO resultDAO;
    private EnrollmentDAO enrollmentDAO;

    public ExamService() {
        this.examDAO = new ExamDAO();
        this.questionDAO = new QuestionDAO();
        this.optionDAO = new OptionDAO();
        this.attemptDAO = new ExamAttemptDAO();
        this.answerDAO = new StudentAnswerDAO();
        this.resultDAO = new ResultDAO();
        this.enrollmentDAO = new EnrollmentDAO();
    }

    /**
     * Create a new exam
     */
    public boolean createExam(Exam exam) {
        return examDAO.createExam(exam);
    }

    /**
     * Get exam by ID
     */
    public Exam getExamById(int examId) {
        return examDAO.findById(examId);
    }

    /**
     * Get all active exams
     */
    public List<Exam> getAllActiveExams() {
        return examDAO.getAllActiveExams();
    }

    /**
     * Get exams for a subject
     */
    public List<Exam> getExamsBySubject(int subjectId) {
        return examDAO.getExamsBySubject(subjectId);
    }

    /**
     * Get exams created by instructor
     */
    public List<Exam> getExamsByInstructor(int instructorId) {
        return examDAO.getExamsByInstructor(instructorId);
    }

    /**
     * Add question to exam
     */
    public boolean addQuestion(Question question, List<Option> options) {
        if (questionDAO.createQuestion(question)) {
            // If options provided, add them
            if (options != null && !options.isEmpty()) {
                for (Option option : options) {
                    option.setQuestionId(question.getQuestionId());
                    optionDAO.createOption(option);
                }
            }
            return true;
        }
        return false;
    }

    /**
     * Add question to exam (overload without options)
     */
    public boolean addQuestion(Question question) {
        return questionDAO.createQuestion(question);
    }

    /**
     * Add option to question
     */
    public boolean addOption(Option option) {
        return optionDAO.createOption(option);
    }

    /**
     * Get questions for exam
     */
    public List<Question> getExamQuestions(int examId) {
        return questionDAO.getQuestionsByExam(examId);
    }

    /**
     * Get options for question
     */
    public List<Option> getQuestionOptions(int questionId) {
        return optionDAO.getOptionsByQuestion(questionId);
    }

    /**
     * Start exam attempt
     */
    public ExamAttempt startExamAttempt(int examId, int studentId) {
        System.out.println("DEBUG: startExamAttempt called - examId: " + examId + ", studentId: " + studentId);
        
        // Temporarily disabled for development - allows retaking exams
        /*
        // Check if student already attempted
        if (attemptDAO.hasAttempted(studentId, examId)) {
            System.out.println("You have already attempted this exam!");
            return null;
        }
        */

        // Check if student is enrolled in the subject
        Exam exam = examDAO.findById(examId);
        if (exam == null) {
            System.out.println("ERROR: Exam not found in database - ID: " + examId);
            return null;
        }
        
        System.out.println("DEBUG: Exam found - SubjectID: " + exam.getSubjectId());
        
        boolean isEnrolled = enrollmentDAO.isStudentEnrolled(studentId, exam.getSubjectId());
        System.out.println("DEBUG: Is student enrolled? " + isEnrolled);
        
        if (!isEnrolled) {
            System.out.println("ERROR: Student not enrolled in subject - StudentID: " + studentId + ", SubjectID: " + exam.getSubjectId());
            return null;
        }

        ExamAttempt attempt = new ExamAttempt(examId, studentId);
        attempt.setStartTime(new Timestamp(System.currentTimeMillis()));
        
        if (attemptDAO.createExamAttempt(attempt)) {
            System.out.println("SUCCESS: Exam started successfully - AttemptID: " + attempt.getAttemptId());
            return attempt;
        }
        
        System.out.println("ERROR: Failed to create exam attempt in database");
        return null;
    }

    /**
     * Submit answer
     */
    public boolean submitAnswer(int attemptId, int questionId, String answerText, int selectedOptionId) {
        System.out.println("DEBUG submitAnswer: attemptId=" + attemptId + ", questionId=" + questionId + 
                          ", selectedOptionId=" + selectedOptionId + ", answerText=" + answerText);
        
        StudentAnswer answer = new StudentAnswer();
        answer.setAttemptId(attemptId);
        answer.setQuestionId(questionId);
        answer.setAnswerText(answerText);
        answer.setSelectedOptionId(selectedOptionId);
        answer.setAnsweredAt(new Timestamp(System.currentTimeMillis()));

        // Auto-evaluate MCQ and TRUE_FALSE
        Question question = questionDAO.findById(questionId);
        System.out.println("DEBUG: Question type=" + question.getQuestionType() + ", marks=" + question.getMarks());
        
        if (question.getQuestionType() == QuestionType.MCQ || 
            question.getQuestionType() == QuestionType.TRUE_FALSE) {
            
            // Find the correct option for this question
            List<Option> options = optionDAO.getOptionsByQuestion(questionId);
            Option correctOption = null;
            Option selectedOption = null;
            
            for (Option opt : options) {
                System.out.println("DEBUG: Option " + opt.getOptionId() + " - " + opt.getOptionText() + " - isCorrect=" + opt.isCorrect());
                if (opt.isCorrect()) {
                    correctOption = opt;
                }
                if (opt.getOptionId() == selectedOptionId) {
                    selectedOption = opt;
                }
            }
            
            System.out.println("DEBUG: Selected optionId=" + selectedOptionId + 
                              ", Correct optionId=" + (correctOption != null ? correctOption.getOptionId() : "null"));
            
            if (selectedOption != null && selectedOption.isCorrect()) {
                answer.setCorrect(true);
                answer.setMarksAwarded(new BigDecimal(question.getMarks()));
                System.out.println("DEBUG: Answer is CORRECT! Marks awarded: " + question.getMarks());
            } else {
                answer.setCorrect(false);
                answer.setMarksAwarded(BigDecimal.ZERO);
                System.out.println("DEBUG: Answer is WRONG! Marks awarded: 0");
            }
        } else {
            // SHORT_ANSWER - needs manual evaluation or basic comparison
            answer.setCorrect(false);
            answer.setMarksAwarded(BigDecimal.ZERO);
            System.out.println("DEBUG: SHORT_ANSWER question - needs manual evaluation");
        }

        return answerDAO.createStudentAnswer(answer);
    }

    /**
     * Complete exam attempt
     */
    public boolean completeExamAttempt(int attemptId) {
        ExamAttempt attempt = attemptDAO.findById(attemptId);
        if (attempt == null) {
            return false;
        }

        attempt.setEndTime(new Timestamp(System.currentTimeMillis()));
        attempt.setStatus(ExamAttempt.AttemptStatus.SUBMITTED);

        // Calculate total score for auto-evaluated questions
        List<StudentAnswer> answers = answerDAO.getAnswersByAttempt(attemptId);
        BigDecimal totalScore = BigDecimal.ZERO;
        
        for (StudentAnswer answer : answers) {
            if (answer.getMarksAwarded() != null) {
                totalScore = totalScore.add(answer.getMarksAwarded());
            }
        }

        attempt.setTotalScore(totalScore);

        // Calculate percentage
        Exam exam = examDAO.findById(attempt.getExamId());
        BigDecimal percentage = totalScore.multiply(new BigDecimal(100))
                                         .divide(new BigDecimal(exam.getTotalMarks()), 2, RoundingMode.HALF_UP);
        attempt.setPercentage(percentage);

        // Determine result
        if (percentage.compareTo(new BigDecimal(exam.getPassingMarks() * 100.0 / exam.getTotalMarks())) >= 0) {
            attempt.setResult(ExamAttempt.ResultStatus.PASS);
        } else {
            attempt.setResult(ExamAttempt.ResultStatus.FAIL);
        }

        // Update attempt
        attemptDAO.updateExamAttempt(attempt);

        // Create result record
        Result result = new Result();
        result.setAttemptId(attemptId);
        result.setStudentId(attempt.getStudentId());
        result.setExamId(attempt.getExamId());
        result.setTotalMarks(exam.getTotalMarks());
        result.setMarksObtained(totalScore);
        result.setPercentage(percentage);
        result.setResultStatus(attempt.getResult() == ExamAttempt.ResultStatus.PASS ? 
                                Result.ResultStatus.PASS : Result.ResultStatus.FAIL);
        result.setGrade(calculateGrade(percentage));

        return resultDAO.createResult(result);
    }

    /**
     * Get student results
     */
    public List<Result> getStudentResults(int studentId) {
        return resultDAO.getResultsByStudent(studentId);
    }

    /**
     * Get exam results (for instructor)
     */
    public List<Result> getExamResults(int examId) {
        return resultDAO.getResultsByExam(examId);
    }

    /**
     * Get answers for an attempt
     */
    public List<StudentAnswer> getAnswersByAttempt(int attemptId) {
        return answerDAO.getAnswersByAttempt(attemptId);
    }

    /**
     * Find question by id
     */
    public Question findQuestionById(int questionId) {
        return questionDAO.findById(questionId);
    }

    /**
     * Calculate grade based on percentage
     */
    private String calculateGrade(BigDecimal percentage) {
        double pct = percentage.doubleValue();
        if (pct >= 90) return "A+";
        else if (pct >= 80) return "A";
        else if (pct >= 70) return "B";
        else if (pct >= 60) return "C";
        else if (pct >= 50) return "D";
        else return "F";
    }

    /**
     * Get exam attempt by ID
     */
    public ExamAttempt getAttemptById(int attemptId) {
        return attemptDAO.findById(attemptId);
    }

    /**
     * Display exam details
     */
    public void displayExamDetails(Exam exam) {
        System.out.println("\n=== Exam Details ===");
        System.out.println("Exam Title: " + exam.getExamTitle());
        System.out.println("Description: " + exam.getDescription());
        System.out.println("Duration: " + exam.getDurationMinutes() + " minutes");
        System.out.println("Total Marks: " + exam.getTotalMarks());
        System.out.println("Passing Marks: " + exam.getPassingMarks());
        System.out.println("Date: " + exam.getExamDate());
        System.out.println("Time: " + exam.getStartTime() + " - " + exam.getEndTime());
    }

    /**
     * Delete an exam by ID
     */
    public boolean deleteExam(int examId) {
        return examDAO.deleteExam(examId);
    }

    /**
     * Update an existing exam
     */
    public boolean updateExam(Exam exam) {
        return examDAO.updateExam(exam);
    }
}
