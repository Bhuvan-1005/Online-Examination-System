package com.examination.api;

import com.examination.service.UserService;
import com.examination.service.ExamService;
import com.examination.service.SubjectService;
import com.examination.dao.EnrollmentDAO;
import com.examination.model.User;
import com.examination.model.Subject;
import com.examination.model.Exam;
import com.examination.model.Question;
import com.examination.model.Question.DifficultyLevel;
import com.examination.model.Option;
import com.examination.model.ExamAttempt;
import com.examination.model.Result;
import com.examination.model.StudentAnswer;
import com.examination.model.Enrollment;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public class ApiServer {
    private static final int PORT = 8080;
    private static final Gson gson = new Gson();
    private static final UserService userService = new UserService();
    private static final ExamService examService = new ExamService();
    private static final SubjectService subjectService = new SubjectService();

    public static void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // API endpoints
        server.createContext("/api/auth/login", new LoginHandler());
        server.createContext("/api/auth/register", new RegisterHandler());
        server.createContext("/api/users", new UsersHandler());
        
        // Exam endpoints
        server.createContext("/api/exams", new ExamsHandler());
        server.createContext("/api/exams/instructor", new InstructorExamsHandler());
        server.createContext("/api/exams/start", new StartExamHandler());
        server.createContext("/api/exams/submit", new SubmitExamHandler());
        server.createContext("/api/results", new ResultsHandler());
        // New endpoints
        server.createContext("/api/exams/questions", new AddQuestionHandler());
        server.createContext("/api/results/details", new ResultDetailsHandler());
        server.createContext("/api/results/instructor", new InstructorResultsHandler());
        
        // Subject endpoints
        server.createContext("/api/subjects", new SubjectsHandler());
        server.createContext("/api/subjects/enroll", new EnrollHandler());
        server.createContext("/api/enrollments", new EnrollmentsHandler());
        
        server.setExecutor(null); // creates a default executor
        server.start();
        
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║  API Server started on port " + PORT + "      ║");
        System.out.println("║  Backend ready for connections         ║");
        System.out.println("╚════════════════════════════════════════╝");
    }

    // Add CORS headers to response
    private static void addCorsHeaders(HttpExchange exchange) {
        var headers = exchange.getResponseHeaders();
        if (!headers.containsKey("Access-Control-Allow-Origin")) {
            headers.set("Access-Control-Allow-Origin", "*");
        }
        if (!headers.containsKey("Access-Control-Allow-Methods")) {
            headers.set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        }
        if (!headers.containsKey("Access-Control-Allow-Headers")) {
            headers.set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        }
        if (!headers.containsKey("Content-Type")) {
            headers.set("Content-Type", "application/json");
        }
    }

    // Send JSON response
    private static void sendJsonResponse(HttpExchange exchange, int statusCode, Object data) throws IOException {
        addCorsHeaders(exchange);
        String response = gson.toJson(data);
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // Login Handler
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                JsonObject request = gson.fromJson(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                    JsonObject.class
                );

                String username = request.get("username").getAsString();
                String password = request.get("password").getAsString();
                String role = request.has("role") ? request.get("role").getAsString() : null;

                User user = userService.login(username, password);

                if (user != null) {
                    // Check if role matches if provided
                    if (role != null && !user.getRole().toString().equals(role)) {
                        sendJsonResponse(exchange, 401, Map.of("error", "Invalid role for this user"));
                        return;
                    }

                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("user", Map.of(
                        "userId", user.getUserId(),
                        "username", user.getUsername(),
                        "fullName", user.getFullName(),
                        "email", user.getEmail(),
                        "role", user.getRole().toString()
                    ));
                    response.put("token", "mock-jwt-token-" + user.getUserId());
                    
                    sendJsonResponse(exchange, 200, response);
                } else {
                    sendJsonResponse(exchange, 401, Map.of("error", "Invalid username or password"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Register Handler
    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                JsonObject request = gson.fromJson(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                    JsonObject.class
                );

                String username = request.get("username").getAsString();
                String password = request.get("password").getAsString();
                String email = request.get("email").getAsString();
                String fullName = request.get("fullName").getAsString();
                String phone = request.has("phone") ? request.get("phone").getAsString() : null;
                String roleStr = request.has("role") ? request.get("role").getAsString() : "STUDENT";

                User.UserRole role = User.UserRole.valueOf(roleStr);

                boolean success = userService.registerUser(username, password, email, fullName, phone, role);

                if (success) {
                    sendJsonResponse(exchange, 201, Map.of("success", true, "message", "Registration successful"));
                } else {
                    sendJsonResponse(exchange, 400, Map.of("error", "Registration failed. Username or email may already exist."));
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Users Handler
    static class UsersHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                // This is a simple implementation - in production, add authentication/authorization
                sendJsonResponse(exchange, 200, Map.of("message", "Users endpoint - implement as needed"));
            } catch (Exception e) {
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Instructor Exams Handler - Get exams by instructor
    static class InstructorExamsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                // Parse URL to get instructor ID
                String query = exchange.getRequestURI().getQuery();
                
                if (query != null && query.startsWith("instructorId=")) {
                    int instructorId = Integer.parseInt(query.substring(13));
                    
                    List<Exam> exams = examService.getExamsByInstructor(instructorId);
                    List<Map<String, Object>> examList = new ArrayList<>();
                    
                    for (Exam exam : exams) {
                        Map<String, Object> examData = new HashMap<>();
                        examData.put("examId", exam.getExamId());
                        examData.put("examTitle", exam.getExamTitle());
                        examData.put("description", exam.getDescription());
                        examData.put("durationMinutes", exam.getDurationMinutes());
                        examData.put("totalMarks", exam.getTotalMarks());
                        examData.put("passingMarks", exam.getPassingMarks());
                        examData.put("examDate", exam.getExamDate() != null ? exam.getExamDate().toString() : null);
                        examData.put("subjectId", exam.getSubjectId());
                        examList.add(examData);
                    }
                    
                    sendJsonResponse(exchange, 200, Map.of("exams", examList));
                } else {
                    sendJsonResponse(exchange, 400, Map.of("error", "instructorId parameter required"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Exams Handler - Get all exams
    static class ExamsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String path = exchange.getRequestURI().getPath();
            
            // Handle DELETE - delete exam by ID
            if ("DELETE".equals(exchange.getRequestMethod()) && path.matches("/api/exams/\\d+")) {
                try {
                    String[] pathParts = path.split("/");
                    int examId = Integer.parseInt(pathParts[pathParts.length - 1]);
                    
                    boolean success = examService.deleteExam(examId);
                    
                    if (success) {
                        sendJsonResponse(exchange, 200, Map.of(
                            "success", true,
                            "message", "Exam deleted successfully"
                        ));
                    } else {
                        sendJsonResponse(exchange, 404, Map.of("error", "Exam not found or could not be deleted"));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
                }
                return;
            }

            // Handle PUT - update exam by ID
            if ("PUT".equals(exchange.getRequestMethod()) && path.matches("/api/exams/\\d+")) {
                try {
                    String[] pathParts = path.split("/");
                    int examId = Integer.parseInt(pathParts[pathParts.length - 1]);
                    
                    JsonObject request = gson.fromJson(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                        JsonObject.class
                    );

                    Exam exam = examService.getExamById(examId);
                    if (exam == null) {
                        sendJsonResponse(exchange, 404, Map.of("error", "Exam not found"));
                        return;
                    }

                    // Update exam fields
                    exam.setExamTitle(request.get("examTitle").getAsString());
                    exam.setSubjectId(request.get("subjectId").getAsInt());
                    exam.setInstructorId(request.get("instructorId").getAsInt());
                    exam.setDescription(request.has("description") ? request.get("description").getAsString() : "");
                    exam.setDurationMinutes(request.get("durationMinutes").getAsInt());
                    exam.setTotalMarks(request.get("totalMarks").getAsInt());
                    exam.setPassingMarks(request.get("passingMarks").getAsInt());
                    
                    // Parse date and time
                    if (request.has("examDate") && !request.get("examDate").isJsonNull()) {
                        exam.setExamDate(java.sql.Date.valueOf(request.get("examDate").getAsString()));
                    }
                    if (request.has("startTime") && !request.get("startTime").isJsonNull()) {
                        exam.setStartTime(java.sql.Time.valueOf(request.get("startTime").getAsString() + ":00"));
                    }
                    if (request.has("endTime") && !request.get("endTime").isJsonNull()) {
                        exam.setEndTime(java.sql.Time.valueOf(request.get("endTime").getAsString() + ":00"));
                    }

                    boolean success = examService.updateExam(exam);
                    
                    if (success) {
                        sendJsonResponse(exchange, 200, Map.of(
                            "success", true,
                            "message", "Exam updated successfully",
                            "examId", exam.getExamId()
                        ));
                    } else {
                        sendJsonResponse(exchange, 500, Map.of("error", "Failed to update exam"));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
                }
                return;
            }

            // Handle GET - get all exams
            if ("GET".equals(exchange.getRequestMethod())) {
                try {
                    List<Exam> exams = examService.getAllActiveExams();
                    List<Map<String, Object>> examList = new ArrayList<>();
                    
                    for (Exam exam : exams) {
                        Map<String, Object> examData = new HashMap<>();
                        examData.put("examId", exam.getExamId());
                        examData.put("examTitle", exam.getExamTitle());
                        examData.put("description", exam.getDescription());
                        examData.put("durationMinutes", exam.getDurationMinutes());
                        examData.put("totalMarks", exam.getTotalMarks());
                        examData.put("passingMarks", exam.getPassingMarks());
                        examData.put("examDate", exam.getExamDate() != null ? exam.getExamDate().toString() : null);
                        examData.put("subjectId", exam.getSubjectId());
                        // Add subject name if available
                        try {
                            Subject subj = subjectService.getSubjectById(exam.getSubjectId());
                            examData.put("subjectName", subj != null ? subj.getSubjectName() : null);
                        } catch (Exception ex) {
                            examData.put("subjectName", null);
                        }
                        examList.add(examData);
                    }
                    
                    sendJsonResponse(exchange, 200, Map.of("exams", examList));
                } catch (Exception e) {
                    e.printStackTrace();
                    sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
                }
                return;
            }

            // Handle POST - create new exam
            if ("POST".equals(exchange.getRequestMethod())) {
                try {
                    JsonObject request = gson.fromJson(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                        JsonObject.class
                    );

                    Exam exam = new Exam();
                    exam.setExamTitle(request.get("examTitle").getAsString());
                    exam.setSubjectId(request.get("subjectId").getAsInt());
                    exam.setInstructorId(request.get("instructorId").getAsInt());
                    exam.setDescription(request.has("description") ? request.get("description").getAsString() : "");
                    exam.setDurationMinutes(request.get("durationMinutes").getAsInt());
                    exam.setTotalMarks(request.get("totalMarks").getAsInt());
                    exam.setPassingMarks(request.get("passingMarks").getAsInt());
                    
                    // Parse date and time
                    if (request.has("examDate") && !request.get("examDate").isJsonNull()) {
                        exam.setExamDate(java.sql.Date.valueOf(request.get("examDate").getAsString()));
                    }
                    if (request.has("startTime") && !request.get("startTime").isJsonNull()) {
                        exam.setStartTime(java.sql.Time.valueOf(request.get("startTime").getAsString() + ":00"));
                    }
                    if (request.has("endTime") && !request.get("endTime").isJsonNull()) {
                        exam.setEndTime(java.sql.Time.valueOf(request.get("endTime").getAsString() + ":00"));
                    }

                    boolean success = examService.createExam(exam);
                    
                    if (success) {
                        sendJsonResponse(exchange, 201, Map.of(
                            "success", true, 
                            "message", "Exam created successfully",
                            "examId", exam.getExamId()
                        ));
                    } else {
                        sendJsonResponse(exchange, 500, Map.of("error", "Failed to create exam"));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
                }
                return;
            }

            sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
        }
    }

    // Start Exam Handler
    static class StartExamHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                JsonObject request = gson.fromJson(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                    JsonObject.class
                );

                int examId = request.get("examId").getAsInt();
                int studentId = request.get("studentId").getAsInt();

                System.out.println("Starting exam - ExamID: " + examId + ", StudentID: " + studentId);

                // Verify exam exists
                Exam exam = examService.getExamById(examId);
                if (exam == null) {
                    System.out.println("ERROR: Exam not found - ID: " + examId);
                    sendJsonResponse(exchange, 400, Map.of("error", "Exam not found"));
                    return;
                }
                
                System.out.println("Exam found: " + exam.getExamTitle() + ", SubjectID: " + exam.getSubjectId());

                // Create exam attempt
                ExamAttempt attempt = examService.startExamAttempt(examId, studentId);
                
                if (attempt != null) {
                    System.out.println("Exam attempt created successfully - AttemptID: " + attempt.getAttemptId());
                    // Get questions for this exam
                    List<Question> questions = examService.getExamQuestions(examId);
                    List<Map<String, Object>> questionList = new ArrayList<>();
                    
                    for (Question q : questions) {
                        Map<String, Object> qData = new HashMap<>();
                        qData.put("questionId", q.getQuestionId());
                        qData.put("questionText", q.getQuestionText());
                        qData.put("questionType", q.getQuestionType().toString());
                        qData.put("marks", q.getMarks());
                        
                        // Get options for MCQ and TRUE_FALSE questions
                        if (q.getQuestionType() == Question.QuestionType.MCQ || 
                            q.getQuestionType() == Question.QuestionType.TRUE_FALSE) {
                            List<Option> options = examService.getQuestionOptions(q.getQuestionId());
                            List<Map<String, Object>> optionList = new ArrayList<>();
                            
                            for (Option opt : options) {
                                Map<String, Object> optData = new HashMap<>();
                                optData.put("optionId", opt.getOptionId());
                                optData.put("optionText", opt.getOptionText());
                                optData.put("optionOrder", opt.getOptionOrder());
                                // Don't send isCorrect to student!
                                optionList.add(optData);
                            }
                            qData.put("options", optionList);
                        }
                        
                        questionList.add(qData);
                    }
                    
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("attemptId", attempt.getAttemptId());
                    response.put("examTitle", exam.getExamTitle());
                    response.put("durationMinutes", exam.getDurationMinutes());
                    response.put("questions", questionList);
                    
                    sendJsonResponse(exchange, 200, response);
                } else {
                    System.out.println("ERROR: Failed to create exam attempt - may not be enrolled");
                    sendJsonResponse(exchange, 400, Map.of(
                        "error", "Failed to start exam. You may not be enrolled in this subject."
                    ));
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Submit Exam Handler
    static class SubmitExamHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                JsonObject request = gson.fromJson(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                    JsonObject.class
                );

                int attemptId = request.get("attemptId").getAsInt();
                JsonArray answersArray = request.getAsJsonArray("answers");
                
                // Process each answer
                for (JsonElement answerElement : answersArray) {
                    JsonObject answer = answerElement.getAsJsonObject();
                    int questionId = answer.get("questionId").getAsInt();
                    Integer selectedOptionId = answer.has("selectedOptionId") && !answer.get("selectedOptionId").isJsonNull() 
                        ? answer.get("selectedOptionId").getAsInt() 
                        : 0;
                    String answerText = answer.has("answerText") && !answer.get("answerText").isJsonNull()
                        ? answer.get("answerText").getAsString()
                        : "";
                    
                    // Save answer (parameters: attemptId, questionId, answerText, selectedOptionId)
                    examService.submitAnswer(attemptId, questionId, answerText, selectedOptionId);
                }
                
                // Complete exam attempt and calculate result
                examService.completeExamAttempt(attemptId);
                
                // Get the result - fetch the most recent result for this attempt
                ExamAttempt attempt = examService.getAttemptById(attemptId);
                if (attempt == null) {
                    sendJsonResponse(exchange, 500, Map.of("error", "Exam attempt not found"));
                    return;
                }
                
                List<Result> results = examService.getStudentResults(attempt.getStudentId());
                Result result = null;
                // Find the result for this specific attempt
                for (Result r : results) {
                    if (r.getAttemptId() == attemptId) {
                        result = r;
                        break;
                    }
                }
                
                if (result != null) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("attemptId", attemptId);
                    response.put("resultId", result.getResultId());
                    response.put("marksObtained", result.getMarksObtained());
                    response.put("totalMarks", result.getTotalMarks());
                    response.put("percentage", result.getPercentage());
                    response.put("grade", result.getGrade());
                    response.put("resultStatus", result.getResultStatus().toString());
                    
                    sendJsonResponse(exchange, 200, response);
                } else {
                    sendJsonResponse(exchange, 500, Map.of("error", "Failed to calculate result"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Results Handler - Get student results
    static class ResultsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                // Parse URL to get student ID
                String query = exchange.getRequestURI().getQuery();
                
                if (query != null && query.startsWith("studentId=")) {
                    int studentId = Integer.parseInt(query.substring(10));
                    
                    List<Result> results = examService.getStudentResults(studentId);
                    List<Map<String, Object>> resultList = new ArrayList<>();
                    
                    for (Result r : results) {
                        Map<String, Object> resultData = new HashMap<>();
                        resultData.put("resultId", r.getResultId());
                        resultData.put("attemptId", r.getAttemptId());
                        resultData.put("examId", r.getExamId());
                        resultData.put("totalMarks", r.getTotalMarks());
                        resultData.put("marksObtained", r.getMarksObtained());
                        resultData.put("percentage", r.getPercentage());
                        resultData.put("grade", r.getGrade());
                        resultData.put("resultStatus", r.getResultStatus().toString());
                        resultData.put("evaluatedAt", r.getEvaluatedAt() != null ? r.getEvaluatedAt().toString() : null);
                        
                        // Get exam details
                        Exam exam = examService.getExamById(r.getExamId());
                        if (exam != null) {
                            resultData.put("examTitle", exam.getExamTitle());
                        }
                        
                        resultList.add(resultData);
                    }
                    
                    sendJsonResponse(exchange, 200, Map.of("results", resultList));
                } else {
                    sendJsonResponse(exchange, 400, Map.of("error", "studentId parameter required"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Subjects Handler - Get all subjects
    static class SubjectsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                List<Subject> subjects = subjectService.getAllActiveSubjects();
                List<Map<String, Object>> subjectList = new ArrayList<>();
                
                for (Subject subject : subjects) {
                    Map<String, Object> subjectData = new HashMap<>();
                    subjectData.put("id", subject.getSubjectId());
                    subjectData.put("subjectId", subject.getSubjectId());
                    subjectData.put("name", subject.getSubjectName());
                    subjectData.put("subjectName", subject.getSubjectName());
                    subjectData.put("code", subject.getSubjectCode());
                    subjectData.put("subjectCode", subject.getSubjectCode());
                    subjectData.put("description", subject.getDescription());
                    subjectData.put("instructorId", subject.getInstructorId());
                    
                    // Get instructor name
                    try {
                        User instructor = userService.getUserById(subject.getInstructorId());
                        if (instructor != null) {
                            subjectData.put("instructorName", instructor.getFullName());
                        }
                    } catch (Exception e) {
                        subjectData.put("instructorName", "Unknown");
                    }
                    
                    subjectList.add(subjectData);
                }
                
                sendJsonResponse(exchange, 200, Map.of("subjects", subjectList));
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Enroll Handler - Enroll student in subject
    static class EnrollHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                JsonObject request = gson.fromJson(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                    JsonObject.class
                );

                int studentId = request.get("studentId").getAsInt();
                int subjectId = request.get("subjectId").getAsInt();

                boolean success = subjectService.enrollStudent(studentId, subjectId);
                
                if (success) {
                    sendJsonResponse(exchange, 200, Map.of("success", true, "message", "Enrolled successfully"));
                } else {
                    sendJsonResponse(exchange, 400, Map.of("error", "Enrollment failed. You may already be enrolled in this subject."));
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Enrollments Handler - Get student enrollments
    static class EnrollmentsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                // Parse query parameters
                String query = exchange.getRequestURI().getQuery();
                
                if (query == null || !query.startsWith("studentId=")) {
                    sendJsonResponse(exchange, 400, Map.of("error", "studentId parameter is required"));
                    return;
                }
                
                int studentId = Integer.parseInt(query.substring(10));
                
                // Get enrollments
                EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
                List<Enrollment> enrollments = enrollmentDAO.getEnrollmentsByStudent(studentId);
                
                // Fetch subject details for each enrollment
                List<Map<String, Object>> enrollmentList = new ArrayList<>();
                for (Enrollment enrollment : enrollments) {
                    Map<String, Object> enrollmentData = new HashMap<>();
                    enrollmentData.put("enrollmentId", enrollment.getEnrollmentId());
                    enrollmentData.put("subjectId", enrollment.getSubjectId());
                    enrollmentData.put("enrollmentDate", enrollment.getEnrollmentDate().toString());
                    enrollmentData.put("status", enrollment.getStatus().toString());
                    
                    // Get subject details
                    Subject subject = subjectService.getSubjectById(enrollment.getSubjectId());
                    if (subject != null) {
                        enrollmentData.put("id", subject.getSubjectId());
                        enrollmentData.put("name", subject.getSubjectName());
                        enrollmentData.put("subjectName", subject.getSubjectName());
                        enrollmentData.put("code", subject.getSubjectCode());
                        enrollmentData.put("subjectCode", subject.getSubjectCode());
                        enrollmentData.put("description", subject.getDescription());
                        
                        // Get instructor name
                        try {
                            User instructor = userService.getUserById(subject.getInstructorId());
                            if (instructor != null) {
                                enrollmentData.put("instructorName", instructor.getFullName());
                            }
                        } catch (Exception e) {
                            enrollmentData.put("instructorName", "Unknown");
                        }
                    }
                    
                    enrollmentList.add(enrollmentData);
                }
                
                sendJsonResponse(exchange, 200, Map.of("enrollments", enrollmentList));
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Detailed Result Handler - Get attempt details with correct answers
    static class DetailedResultHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                String query = exchange.getRequestURI().getQuery();
                
                if (query != null && query.startsWith("attemptId=")) {
                    int attemptId = Integer.parseInt(query.substring(10));
                    
                    // Get attempt details
                    ExamAttempt attempt = examService.getAttemptById(attemptId);
                    if (attempt == null) {
                        sendJsonResponse(exchange, 404, Map.of("error", "Attempt not found"));
                        return;
                    }

                    // Get exam details
                    Exam exam = examService.getExamById(attempt.getExamId());
                    
                    // Get all questions for this exam
                    List<Question> questions = examService.getExamQuestions(attempt.getExamId());
                    List<Map<String, Object>> questionDetails = new ArrayList<>();
                    
                    for (Question q : questions) {
                        Map<String, Object> qData = new HashMap<>();
                        qData.put("questionId", q.getQuestionId());
                        qData.put("questionText", q.getQuestionText());
                        qData.put("questionType", q.getQuestionType().toString());
                        qData.put("marks", q.getMarks());
                        
                        // Get options with correct answer marked
                        if (q.getQuestionType() == Question.QuestionType.MCQ || 
                            q.getQuestionType() == Question.QuestionType.TRUE_FALSE) {
                            List<Option> options = examService.getQuestionOptions(q.getQuestionId());
                            List<Map<String, Object>> optionList = new ArrayList<>();
                            
                            for (Option opt : options) {
                                Map<String, Object> optData = new HashMap<>();
                                optData.put("optionId", opt.getOptionId());
                                optData.put("optionText", opt.getOptionText());
                                optData.put("isCorrect", opt.isCorrect());
                                optionList.add(optData);
                            }
                            qData.put("options", optionList);
                        }
                        
                        // Get student's answer
                        // Note: You'll need to add a method in ExamService to get student answer by attemptId and questionId
                        qData.put("studentAnswer", null); // Placeholder
                        
                        questionDetails.add(qData);
                    }
                    
                    Map<String, Object> response = new HashMap<>();
                    response.put("examTitle", exam.getExamTitle());
                    response.put("totalMarks", exam.getTotalMarks());
                    response.put("obtainedMarks", attempt.getTotalScore());
                    response.put("percentage", attempt.getPercentage());
                    response.put("result", attempt.getResult().toString());
                    response.put("questions", questionDetails);
                    
                    sendJsonResponse(exchange, 200, response);
                } else {
                    sendJsonResponse(exchange, 400, Map.of("error", "attemptId parameter required"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Add Question Handler - Add questions to exam
    static class LegacyAddQuestionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                JsonObject request = gson.fromJson(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                    JsonObject.class
                );

                int examId = request.get("examId").getAsInt();
                String questionText = request.get("questionText").getAsString();
                String questionType = request.get("questionType").getAsString();
                int marks = request.get("marks").getAsInt();
                String difficulty = request.has("difficulty") ? request.get("difficulty").getAsString() : "MEDIUM";

                Question.QuestionType qType = Question.QuestionType.valueOf(questionType);
                Question.DifficultyLevel diffLevel = Question.DifficultyLevel.valueOf(difficulty);
                String correctAnswer = request.has("correctAnswer") ? request.get("correctAnswer").getAsString() : null;

                Question question = new Question(examId, questionText, qType, marks, diffLevel, correctAnswer);
                boolean success = examService.addQuestion(question);

                if (success && request.has("options")) {
                    JsonArray optionsArray = request.getAsJsonArray("options");
                    int questionId = question.getQuestionId();

                    for (JsonElement optElement : optionsArray) {
                        JsonObject opt = optElement.getAsJsonObject();
                        String optionText = opt.get("optionText").getAsString();
                        boolean isCorrect = opt.get("isCorrect").getAsBoolean();
                        int order = opt.has("order") ? opt.get("order").getAsInt() : 1;

                        Option option = new Option(questionId, optionText, isCorrect, order);
                        examService.addOption(option);
                    }
                }

                if (success) {
                    sendJsonResponse(exchange, 201, Map.of("success", true, "message", "Question added successfully"));
                } else {
                    sendJsonResponse(exchange, 400, Map.of("error", "Failed to add question"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Add Question Handler - Create question with options
    static class AddQuestionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                JsonObject request = gson.fromJson(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                    JsonObject.class
                );

                int examId = request.get("examId").getAsInt();
                String questionText = request.get("questionText").getAsString();
                String questionTypeStr = request.get("questionType").getAsString();
                int marks = request.get("marks").getAsInt();
                String difficultyStr = request.has("difficulty") ? request.get("difficulty").getAsString() : "MEDIUM";
                String correctAnswer = request.has("correctAnswer") && !request.get("correctAnswer").isJsonNull()
                    ? request.get("correctAnswer").getAsString()
                    : null;

                // Validate exam exists
                Exam exam = examService.getExamById(examId);
                if (exam == null) {
                    sendJsonResponse(exchange, 400, Map.of("error", "Exam not found"));
                    return;
                }

                Question.QuestionType qType = Question.QuestionType.valueOf(questionTypeStr);
                DifficultyLevel difficulty = DifficultyLevel.valueOf(difficultyStr);
                Question question = new Question(examId, questionText, qType, marks, difficulty, correctAnswer);

                List<Option> options = new ArrayList<>();
                if (qType == Question.QuestionType.MCQ || qType == Question.QuestionType.TRUE_FALSE) {
                    if (request.has("options")) {
                        JsonArray opts = request.getAsJsonArray("options");
                        int order = 1;
                        for (JsonElement el : opts) {
                            JsonObject o = el.getAsJsonObject();
                            String optionText = o.get("optionText").getAsString();
                            boolean isCorrect = o.has("isCorrect") && o.get("isCorrect").getAsBoolean();
                            int optionOrder = o.has("optionOrder") ? o.get("optionOrder").getAsInt() : order;
                            options.add(new Option(0, optionText, isCorrect, optionOrder));
                            order++;
                        }
                    }
                }

                boolean created = options.isEmpty() ? examService.addQuestion(question) : examService.addQuestion(question, options);
                if (created) {
                    sendJsonResponse(exchange, 201, Map.of("success", true, "message", "Question created"));
                } else {
                    sendJsonResponse(exchange, 500, Map.of("error", "Failed to create question"));
                }
            } catch (IllegalArgumentException iae) {
                sendJsonResponse(exchange, 400, Map.of("error", "Invalid enum value: " + iae.getMessage()));
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Result Details Handler - Show per-question correctness and correct answers
    static class ResultDetailsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                String query = exchange.getRequestURI().getQuery();
                if (query == null || !query.startsWith("attemptId=")) {
                    sendJsonResponse(exchange, 400, Map.of("error", "attemptId parameter required"));
                    return;
                }
                int attemptId = Integer.parseInt(query.substring("attemptId=".length()));

                // Fetch attempt and answers
                ExamAttempt attempt = examService.getAttemptById(attemptId);
                if (attempt == null) {
                    sendJsonResponse(exchange, 404, Map.of("error", "Attempt not found"));
                    return;
                }

                List<StudentAnswer> answers = examService.getAnswersByAttempt(attemptId);
                List<Map<String, Object>> details = new ArrayList<>();

                for (StudentAnswer sa : answers) {
                    Question q = examService.findQuestionById(sa.getQuestionId());
                    Map<String, Object> item = new HashMap<>();
                    item.put("questionId", q.getQuestionId());
                    item.put("questionText", q.getQuestionText());
                    item.put("questionType", q.getQuestionType().toString());
                    item.put("marks", q.getMarks());
                    item.put("isCorrect", sa.isCorrect());

                    // Determine correct answer text for MCQ/TRUE_FALSE
                    if (q.getQuestionType() == Question.QuestionType.MCQ || q.getQuestionType() == Question.QuestionType.TRUE_FALSE) {
                        List<Option> opts = examService.getQuestionOptions(q.getQuestionId());
                        String correctText = null;
                        String selectedText = null;
                        for (Option opt : opts) {
                            if (opt.isCorrect()) correctText = opt.getOptionText();
                            if (sa.getSelectedOptionId() != 0 && opt.getOptionId() == sa.getSelectedOptionId()) {
                                selectedText = opt.getOptionText();
                            }
                        }
                        item.put("correctAnswer", correctText);
                        item.put("selectedAnswer", selectedText);
                    } else {
                        item.put("correctAnswer", q.getCorrectAnswer());
                        item.put("submittedAnswer", sa.getAnswerText());
                    }

                    details.add(item);
                }

                sendJsonResponse(exchange, 200, Map.of(
                    "attemptId", attemptId,
                    "examId", attempt.getExamId(),
                    "studentId", attempt.getStudentId(),
                    "details", details
                ));
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }

    // Instructor Results Handler - Get all exam attempts for instructor's exams
    static class InstructorResultsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                String query = exchange.getRequestURI().getQuery();
                
                if (query != null && query.startsWith("instructorId=")) {
                    int instructorId = Integer.parseInt(query.substring(13));
                    
                    // Get all exams created by this instructor
                    List<Exam> instructorExams = examService.getExamsByInstructor(instructorId);
                    List<Map<String, Object>> allResults = new ArrayList<>();
                    
                    // For each exam, get all attempts and results
                    for (Exam exam : instructorExams) {
                        List<Result> examResults = examService.getExamResults(exam.getExamId());
                        
                        for (Result result : examResults) {
                            Map<String, Object> resultData = new HashMap<>();
                            resultData.put("resultId", result.getResultId());
                            resultData.put("attemptId", result.getAttemptId());
                            resultData.put("examId", result.getExamId());
                            resultData.put("examTitle", exam.getExamTitle());
                            resultData.put("studentId", result.getStudentId());
                            
                            // Get student name
                            User student = userService.getUserById(result.getStudentId());
                            if (student != null) {
                                resultData.put("studentName", student.getFullName());
                            }
                            
                            resultData.put("totalMarks", result.getTotalMarks());
                            resultData.put("marksObtained", result.getMarksObtained());
                            resultData.put("percentage", result.getPercentage());
                            resultData.put("grade", result.getGrade());
                            resultData.put("resultStatus", result.getResultStatus().toString());
                            resultData.put("evaluatedAt", result.getEvaluatedAt() != null ? result.getEvaluatedAt().toString() : null);
                            
                            allResults.add(resultData);
                        }
                    }
                    
                    sendJsonResponse(exchange, 200, Map.of("results", allResults));
                } else {
                    sendJsonResponse(exchange, 400, Map.of("error", "instructorId parameter required"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }
    }
}
