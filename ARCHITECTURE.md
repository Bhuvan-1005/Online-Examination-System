# 🏗️ System Architecture Overview

## 📊 Three-Tier Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                        │
│                  (React.js Frontend)                         │
│                   Port: 3000                                 │
│                                                              │
│  ┌─────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │   Login     │  │  Dashboard   │  │    Exams     │      │
│  │ (w/ Role    │  │   Pages      │  │    Pages     │      │
│  │  Dropdown)  │  │              │  │              │      │
│  └─────────────┘  └──────────────┘  └──────────────┘      │
│                                                              │
│  Components: Navbar, PrivateRoute, etc.                     │
│  Context: AuthContext for authentication                    │
│  Services: API calls via fetch()                            │
└──────────────────────┬───────────────────────────────────────┘
                       │
                  HTTP/JSON
                (CORS Enabled)
                       │
┌──────────────────────▼───────────────────────────────────────┐
│                   APPLICATION LAYER                          │
│                  (Java Backend API)                          │
│                   Port: 8080                                 │
│                                                              │
│  ┌──────────────────────────────────────────────────┐      │
│  │           ServerMain.java                         │      │
│  │              ↓                                    │      │
│  │         ApiServer.java (HTTP Server)              │      │
│  │              ↓                                    │      │
│  │    ┌─────────────────────────────────┐           │      │
│  │    │  Handlers (API Endpoints)       │           │      │
│  │    ├─────────────────────────────────┤           │      │
│  │    │ - LoginHandler                  │           │      │
│  │    │ - RegisterHandler                │           │      │
│  │    │ - UsersHandler                   │           │      │
│  │    └───────────┬─────────────────────┘           │      │
│  │                ↓                                  │      │
│  │    ┌─────────────────────────────────┐           │      │
│  │    │  Services (Business Logic)      │           │      │
│  │    ├─────────────────────────────────┤           │      │
│  │    │ - UserService                   │           │      │
│  │    │ - SubjectService                │           │      │
│  │    │ - ExamService                   │           │      │
│  │    └───────────┬─────────────────────┘           │      │
│  │                ↓                                  │      │
│  │    ┌─────────────────────────────────┐           │      │
│  │    │  DAO (Data Access Objects)      │           │      │
│  │    ├─────────────────────────────────┤           │      │
│  │    │ - UserDAO                       │           │      │
│  │    │ - SubjectDAO                    │           │      │
│  │    │ - ExamDAO                       │           │      │
│  │    │ - QuestionDAO                   │           │      │
│  │    │ - OptionDAO                     │           │      │
│  │    │ - EnrollmentDAO                 │           │      │
│  │    │ - ExamAttemptDAO                │           │      │
│  │    │ - StudentAnswerDAO              │           │      │
│  │    │ - ResultDAO                     │           │      │
│  │    └───────────┬─────────────────────┘           │      │
│  └────────────────┼────────────────────────────────────────┘│
│                   ↓                                          │
│         DatabaseConfig (Connection Pool)                     │
└──────────────────────┬───────────────────────────────────────┘
                       │
                   JDBC/SQL
                       │
┌──────────────────────▼───────────────────────────────────────┐
│                    DATA LAYER                                │
│                 (MySQL Database)                             │
│            Database: online_examination_db                   │
│                                                              │
│  ┌──────────────────────────────────────────────────┐      │
│  │ TABLES:                                           │      │
│  │                                                   │      │
│  │  Core Tables:                                     │      │
│  │  ├─ users (role: STUDENT|INSTRUCTOR|ADMIN)       │      │
│  │  ├─ subjects                                      │      │
│  │  ├─ exams                                         │      │
│  │  ├─ questions (type: MCQ|TRUE_FALSE|SHORT)       │      │
│  │  └─ options                                       │      │
│  │                                                   │      │
│  │  Student Portal Tables:                           │      │
│  │  ├─ enrollments                                   │      │
│  │  ├─ exam_attempts                                 │      │
│  │  ├─ student_answers                               │      │
│  │  └─ results                                       │      │
│  │                                                   │      │
│  │  Relationships:                                   │      │
│  │  • users → subjects (instructor_id)               │      │
│  │  • subjects → exams (subject_id)                  │      │
│  │  • exams → questions (exam_id)                    │      │
│  │  • questions → options (question_id)              │      │
│  │  • students → enrollments → subjects              │      │
│  │  • students → exam_attempts → exams               │      │
│  │  • exam_attempts → student_answers → questions    │      │
│  │  • exam_attempts → results                        │      │
│  └──────────────────────────────────────────────────┘      │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔄 Data Flow Example: Student Login

```
1. User enters credentials and selects role
   [Frontend: Login.js]
   │
   ↓
2. POST /api/auth/login
   {username, password, role}
   │
   ↓
3. HTTP Request to Backend
   [ApiServer.java → LoginHandler]
   │
   ↓
4. UserService.login(username, password)
   [UserService.java]
   │
   ↓
5. UserDAO.validateUser(username, password)
   [UserDAO.java]
   │
   ↓
6. SQL Query: SELECT * FROM users WHERE username=?
   [MySQL Database]
   │
   ↓
7. Return User object
   [Database → DAO → Service]
   │
   ↓
8. Verify role matches
   [LoginHandler]
   │
   ↓
9. Generate token & send response
   {success: true, user: {...}, token: "..."}
   │
   ↓
10. Store token, update context, redirect
    [Frontend: AuthContext → Dashboard]
```

---

## 📡 API Endpoints

### Authentication
```
POST /api/auth/login
  Request: {username, password, role}
  Response: {success, user{}, token}

POST /api/auth/register
  Request: {username, password, email, fullName, phone, role}
  Response: {success, message}
```

### Future Endpoints (To be implemented)
```
GET  /api/exams
GET  /api/exams/:id
POST /api/exams (Instructor only)
GET  /api/subjects
POST /api/subjects/enroll (Student only)
GET  /api/results/student/:id
POST /api/exam-attempts/start
POST /api/exam-attempts/submit
```

---

## 🎯 Role-Based Access

```
┌─────────────┬────────────────┬──────────────┬──────────────┐
│   Feature   │    Student     │  Instructor  │    Admin     │
├─────────────┼────────────────┼──────────────┼──────────────┤
│ Take Exams  │       ✅       │      ❌      │      ❌      │
│ View Results│       ✅       │      ✅      │      ✅      │
│ Create Exam │       ❌       │      ✅      │      ❌      │
│ Manage Users│       ❌       │      ❌      │      ✅      │
│ View Reports│       ✅       │      ✅      │      ✅      │
│ Enrollments │       ✅       │      ❌      │      ✅      │
└─────────────┴────────────────┴──────────────┴──────────────┘
```

---

## 🔐 Security Features

### Implemented
- ✅ Role-based authentication
- ✅ Password validation
- ✅ CORS configuration
- ✅ Role verification on login

### To Implement
- ⏳ Password hashing (BCrypt)
- ⏳ JWT token validation
- ⏳ Session management
- ⏳ Input sanitization
- ⏳ SQL injection prevention
- ⏳ Rate limiting

---

## 📦 Technology Stack

### Frontend
```
React 18.2          - UI Library
React Router 6      - Navigation
CSS3               - Styling
Fetch API          - HTTP Requests
Context API        - State Management
```

### Backend
```
Java 11+           - Programming Language
HTTP Server        - Built-in Java HTTP Server
Gson 2.10          - JSON Processing
JDBC              - Database Connectivity
MySQL Connector    - MySQL Driver
```

### Database
```
MySQL 8.0          - Relational Database
InnoDB            - Storage Engine
UTF-8             - Character Set
```

---

## 📊 Database Statistics

```
Tables: 9
Sample Users: 7
  - 1 Admin
  - 2 Instructors
  - 4 Students

Sample Subjects: 5
Sample Exams: 5
Sample Questions: 30+
Sample Options: 100+
```

---

## 🚀 Deployment Architecture (Future)

```
                    ┌─────────────┐
                    │   Users     │
                    └──────┬──────┘
                           │
                    ┌──────▼──────┐
                    │   Nginx     │ (Reverse Proxy)
                    │   Port 80   │
                    └──────┬──────┘
                           │
            ┌──────────────┴───────────────┐
            │                              │
     ┌──────▼──────┐              ┌───────▼────────┐
     │   React     │              │   Java API     │
     │  Frontend   │              │   Server       │
     │  (Static)   │              │  (Tomcat/      │
     └─────────────┘              │   Standalone)  │
                                  └───────┬────────┘
                                          │
                                  ┌───────▼────────┐
                                  │  MySQL RDS     │
                                  │  (Cloud DB)    │
                                  └────────────────┘
```

---

This architecture provides:
- ✅ Separation of concerns
- ✅ Scalability
- ✅ Maintainability
- ✅ Security
- ✅ Performance
