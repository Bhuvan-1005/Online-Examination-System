package com.examination;

import com.examination.config.DatabaseConfig;
import com.examination.model.*;
import com.examination.model.User.UserRole;
import com.examination.model.Question.QuestionType;
import com.examination.model.Question.DifficultyLevel;
import com.examination.service.*;

import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Scanner;

/**
 * Main class for Online Examination System
 */
public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static UserService userService = new UserService();
    private static SubjectService subjectService = new SubjectService();
    private static ExamService examService = new ExamService();
    private static User currentUser = null;

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║  ONLINE EXAMINATION SYSTEM             ║");
        System.out.println("╚════════════════════════════════════════╝");

        // Test database connection
        if (!DatabaseConfig.getInstance().testConnection()) {
            System.err.println("Failed to connect to database. Please check your configuration.");
            return;
        }

        boolean running = true;
        while (running) {
            if (currentUser == null) {
                running = showLoginMenu();
            } else {
                switch (currentUser.getRole()) {
                    case STUDENT:
                        showStudentMenu();
                        break;
                    case INSTRUCTOR:
                        showInstructorMenu();
                        break;
                    case ADMIN:
                        showAdminMenu();
                        break;
                }
            }
        }

        System.out.println("\nThank you for using Online Examination System!");
        scanner.close();
    }

    /**
     * Show login/registration menu
     */
    private static boolean showLoginMenu() {
        System.out.println("\n=== Welcome ===");
        System.out.println("1. Login");
        System.out.println("2. Register as Student");
        System.out.println("3. Register as Instructor");
        System.out.println("4. Exit");
        System.out.print("Enter choice: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                register(UserRole.STUDENT);
                break;
            case 3:
                register(UserRole.INSTRUCTOR);
                break;
            case 4:
                return false;
            default:
                System.out.println("Invalid choice!");
        }
        return true;
    }

    /**
     * Login
     */
    private static void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        currentUser = userService.login(username, password);
    }

    /**
     * Register new user
     */
    private static void register(UserRole role) {
        System.out.println("\n=== Registration ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        if (userService.registerUser(username, password, email, fullName, phone, role)) {
            System.out.println("Registration successful! Please login.");
        } else {
            System.out.println("Registration failed!");
        }
    }

    /**
     * Student menu
     */
    private static void showStudentMenu() {
        System.out.println("\n=== Student Menu (" + currentUser.getFullName() + ") ===");
        System.out.println("1. View Available Subjects");
        System.out.println("2. Enroll in Subject");
        System.out.println("3. View My Enrollments");
        System.out.println("4. View Available Exams");
        System.out.println("5. Take Exam");
        System.out.println("6. View My Results");
        System.out.println("7. Logout");
        System.out.print("Enter choice: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                subjectService.displayAllSubjects();
                break;
            case 2:
                enrollInSubject();
                break;
            case 3:
                viewMyEnrollments();
                break;
            case 4:
                viewAvailableExams();
                break;
            case 5:
                takeExam();
                break;
            case 6:
                viewMyResults();
                break;
            case 7:
                currentUser = null;
                System.out.println("Logged out successfully!");
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    /**
     * Instructor menu
     */
    private static void showInstructorMenu() {
        System.out.println("\n=== Instructor Menu (" + currentUser.getFullName() + ") ===");
        System.out.println("1. View My Subjects");
        System.out.println("2. Create New Subject");
        System.out.println("3. View My Exams");
        System.out.println("4. Create New Exam");
        System.out.println("5. Add Questions to Exam");
        System.out.println("6. View Exam Results");
        System.out.println("7. View Subject Enrollments");
        System.out.println("8. Logout");
        System.out.print("Enter choice: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                viewMySubjects();
                break;
            case 2:
                createSubject();
                break;
            case 3:
                viewMyExams();
                break;
            case 4:
                createExam();
                break;
            case 5:
                addQuestionsToExam();
                break;
            case 6:
                viewExamResults();
                break;
            case 7:
                viewSubjectEnrollments();
                break;
            case 8:
                currentUser = null;
                System.out.println("Logged out successfully!");
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    /**
     * Admin menu
     */
    private static void showAdminMenu() {
        System.out.println("\n=== Admin Menu (" + currentUser.getFullName() + ") ===");
        System.out.println("1. View All Users");
        System.out.println("2. View All Subjects");
        System.out.println("3. View All Exams");
        System.out.println("4. Logout");
        System.out.print("Enter choice: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                userService.displayAllUsers();
                break;
            case 2:
                subjectService.displayAllSubjects();
                break;
            case 3:
                viewAllExams();
                break;
            case 4:
                currentUser = null;
                System.out.println("Logged out successfully!");
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    // Student functions
    private static void enrollInSubject() {
        subjectService.displayAllSubjects();
        System.out.print("\nEnter Subject ID to enroll: ");
        int subjectId = getIntInput();
        subjectService.enrollStudent(currentUser.getUserId(), subjectId);
    }

    private static void viewMyEnrollments() {
        List<Enrollment> enrollments = subjectService.getStudentEnrollments(currentUser.getUserId());
        System.out.println("\n=== My Enrollments ===");
        for (Enrollment enrollment : enrollments) {
            Subject subject = subjectService.getSubjectById(enrollment.getSubjectId());
            System.out.println("Subject: " + subject.getSubjectCode() + " - " + subject.getSubjectName() + 
                             " | Status: " + enrollment.getStatus());
        }
    }

    private static void viewAvailableExams() {
        List<Exam> exams = examService.getAllActiveExams();
        System.out.println("\n=== Available Exams ===");
        System.out.printf("%-5s %-30s %-15s %-10s %-15s%n", 
                          "ID", "Title", "Date", "Duration", "Total Marks");
        System.out.println("=".repeat(80));
        
        for (Exam exam : exams) {
            System.out.printf("%-5d %-30s %-15s %-10d %-15d%n",
                            exam.getExamId(), exam.getExamTitle(), exam.getExamDate(),
                            exam.getDurationMinutes(), exam.getTotalMarks());
        }
    }

    private static void takeExam() {
        viewAvailableExams();
        System.out.print("\nEnter Exam ID to take: ");
        int examId = getIntInput();

        ExamAttempt attempt = examService.startExamAttempt(examId, currentUser.getUserId());
        if (attempt == null) {
            return;
        }

        Exam exam = examService.getExamById(examId);
        examService.displayExamDetails(exam);

        List<Question> questions = examService.getExamQuestions(examId);
        System.out.println("\n=== Exam Questions (" + questions.size() + ") ===");

        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            System.out.println("\nQ" + (i + 1) + ". " + question.getQuestionText() + 
                             " [" + question.getMarks() + " marks]");
            System.out.println("Type: " + question.getQuestionType());

            String answerText = null;
            int selectedOptionId = 0;

            if (question.getQuestionType() == QuestionType.MCQ) {
                List<Option> options = examService.getQuestionOptions(question.getQuestionId());
                for (int j = 0; j < options.size(); j++) {
                    System.out.println((j + 1) + ". " + options.get(j).getOptionText());
                }
                System.out.print("Select option (1-" + options.size() + "): ");
                int optionChoice = getIntInput();
                if (optionChoice > 0 && optionChoice <= options.size()) {
                    selectedOptionId = options.get(optionChoice - 1).getOptionId();
                }
            } else if (question.getQuestionType() == QuestionType.TRUE_FALSE) {
                List<Option> options = examService.getQuestionOptions(question.getQuestionId());
                for (int j = 0; j < options.size(); j++) {
                    System.out.println((j + 1) + ". " + options.get(j).getOptionText());
                }
                System.out.print("Select option (1-" + options.size() + "): ");
                int optionChoice = getIntInput();
                if (optionChoice > 0 && optionChoice <= options.size()) {
                    selectedOptionId = options.get(optionChoice - 1).getOptionId();
                }
            } else if (question.getQuestionType() == QuestionType.SHORT_ANSWER) {
                System.out.print("Your answer: ");
                answerText = scanner.nextLine();
            }

            examService.submitAnswer(attempt.getAttemptId(), question.getQuestionId(), 
                                    answerText, selectedOptionId);
        }

        // Complete exam
        if (examService.completeExamAttempt(attempt.getAttemptId())) {
            System.out.println("\nExam submitted successfully! Check results.");
        }
    }

    private static void viewMyResults() {
        List<Result> results = examService.getStudentResults(currentUser.getUserId());
        System.out.println("\n=== My Results ===");
        System.out.printf("%-5s %-10s %-15s %-10s %-8s %-8s%n", 
                          "ID", "Exam ID", "Marks", "Percentage", "Grade", "Status");
        System.out.println("=".repeat(70));
        
        for (Result result : results) {
            System.out.printf("%-5d %-10d %-15s %-10s %-8s %-8s%n",
                            result.getResultId(), result.getExamId(),
                            result.getMarksObtained() + "/" + result.getTotalMarks(),
                            result.getPercentage() + "%", result.getGrade(),
                            result.getResultStatus());
        }
    }

    // Instructor functions
    private static void viewMySubjects() {
        List<Subject> subjects = subjectService.getSubjectsByInstructor(currentUser.getUserId());
        System.out.println("\n=== My Subjects ===");
        for (Subject subject : subjects) {
            System.out.println("ID: " + subject.getSubjectId() + " | " + 
                             subject.getSubjectCode() + " - " + subject.getSubjectName());
        }
    }

    private static void createSubject() {
        System.out.println("\n=== Create New Subject ===");
        System.out.print("Subject Code: ");
        String code = scanner.nextLine();
        System.out.print("Subject Name: ");
        String name = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();

        Subject subject = new Subject(code, name, description, currentUser.getUserId());
        if (subjectService.createSubject(subject)) {
            System.out.println("Subject created successfully!");
        } else {
            System.out.println("Failed to create subject!");
        }
    }

    private static void viewMyExams() {
        List<Exam> exams = examService.getExamsByInstructor(currentUser.getUserId());
        System.out.println("\n=== My Exams ===");
        for (Exam exam : exams) {
            System.out.println("ID: " + exam.getExamId() + " | " + exam.getExamTitle() + 
                             " | Date: " + exam.getExamDate());
        }
    }

    private static void createExam() {
        viewMySubjects();
        System.out.println("\n=== Create New Exam ===");
        System.out.print("Subject ID: ");
        int subjectId = getIntInput();
        System.out.print("Exam Title: ");
        String title = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();
        System.out.print("Duration (minutes): ");
        int duration = getIntInput();
        System.out.print("Total Marks: ");
        int totalMarks = getIntInput();
        System.out.print("Passing Marks: ");
        int passingMarks = getIntInput();
        System.out.print("Exam Date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine();
        System.out.print("Start Time (HH:MM:SS): ");
        String startTimeStr = scanner.nextLine();
        System.out.print("End Time (HH:MM:SS): ");
        String endTimeStr = scanner.nextLine();

        try {
            Date examDate = Date.valueOf(dateStr);
            Time startTime = Time.valueOf(startTimeStr);
            Time endTime = Time.valueOf(endTimeStr);

            Exam exam = new Exam(title, subjectId, currentUser.getUserId(), description,
                               duration, totalMarks, passingMarks, examDate, startTime, endTime);
            
            if (examService.createExam(exam)) {
                System.out.println("Exam created successfully! Exam ID: " + exam.getExamId());
            } else {
                System.out.println("Failed to create exam!");
            }
        } catch (Exception e) {
            System.out.println("Invalid date/time format! " + e.getMessage());
        }
    }

    private static void addQuestionsToExam() {
        viewMyExams();
        System.out.print("\nEnter Exam ID: ");
        int examId = getIntInput();

        System.out.print("How many questions to add? ");
        int count = getIntInput();

        for (int i = 0; i < count; i++) {
            System.out.println("\n=== Question " + (i + 1) + " ===");
            System.out.print("Question Text: ");
            String questionText = scanner.nextLine();
            System.out.println("Question Type (1=MCQ, 2=TRUE_FALSE, 3=SHORT_ANSWER): ");
            int typeChoice = getIntInput();
            
            QuestionType type;
            switch (typeChoice) {
                case 1: type = QuestionType.MCQ; break;
                case 2: type = QuestionType.TRUE_FALSE; break;
                case 3: type = QuestionType.SHORT_ANSWER; break;
                default: type = QuestionType.SHORT_ANSWER;
            }

            System.out.print("Marks: ");
            int marks = getIntInput();
            System.out.println("Difficulty (1=EASY, 2=MEDIUM, 3=HARD): ");
            int diffChoice = getIntInput();
            
            DifficultyLevel difficulty;
            switch (diffChoice) {
                case 1: difficulty = DifficultyLevel.EASY; break;
                case 2: difficulty = DifficultyLevel.MEDIUM; break;
                case 3: difficulty = DifficultyLevel.HARD; break;
                default: difficulty = DifficultyLevel.MEDIUM;
            }

            System.out.print("Correct Answer: ");
            String correctAnswer = scanner.nextLine();

            Question question = new Question(examId, questionText, type, marks, difficulty, correctAnswer);
            
            List<Option> options = new java.util.ArrayList<>();
            if (type == QuestionType.MCQ || type == QuestionType.TRUE_FALSE) {
                System.out.print("Number of options: ");
                int optionCount = getIntInput();
                
                for (int j = 0; j < optionCount; j++) {
                    System.out.print("Option " + (j + 1) + " text: ");
                    String optionText = scanner.nextLine();
                    System.out.print("Is this correct? (yes/no): ");
                    boolean isCorrect = scanner.nextLine().equalsIgnoreCase("yes");
                    
                    options.add(new Option(0, optionText, isCorrect, j + 1));
                }
            }

            if (examService.addQuestion(question, options)) {
                System.out.println("Question added successfully!");
            } else {
                System.out.println("Failed to add question!");
            }
        }
    }

    private static void viewExamResults() {
        viewMyExams();
        System.out.print("\nEnter Exam ID: ");
        int examId = getIntInput();

        List<Result> results = examService.getExamResults(examId);
        System.out.println("\n=== Exam Results ===");
        System.out.printf("%-10s %-15s %-10s %-8s %-8s%n", 
                          "Student ID", "Marks", "Percentage", "Grade", "Status");
        System.out.println("=".repeat(60));
        
        for (Result result : results) {
            System.out.printf("%-10d %-15s %-10s %-8s %-8s%n",
                            result.getStudentId(),
                            result.getMarksObtained() + "/" + result.getTotalMarks(),
                            result.getPercentage() + "%", result.getGrade(),
                            result.getResultStatus());
        }
    }

    private static void viewSubjectEnrollments() {
        viewMySubjects();
        System.out.print("\nEnter Subject ID: ");
        int subjectId = getIntInput();

        List<Enrollment> enrollments = subjectService.getSubjectEnrollments(subjectId);
        System.out.println("\n=== Subject Enrollments ===");
        for (Enrollment enrollment : enrollments) {
            User student = userService.getUserById(enrollment.getStudentId());
            System.out.println("Student: " + student.getFullName() + " | Status: " + enrollment.getStatus());
        }
    }

    // Admin functions
    private static void viewAllExams() {
        List<Exam> exams = examService.getAllActiveExams();
        System.out.println("\n=== All Exams ===");
        for (Exam exam : exams) {
            System.out.println("ID: " + exam.getExamId() + " | " + exam.getExamTitle() + 
                             " | Instructor ID: " + exam.getInstructorId());
        }
    }

    /**
     * Helper method to get integer input
     */
    private static int getIntInput() {
        while (true) {
            try {
                int value = Integer.parseInt(scanner.nextLine());
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input! Please enter a number: ");
            }
        }
    }
}
