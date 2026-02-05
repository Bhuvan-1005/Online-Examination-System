# 🎓 Online Examination System

A comprehensive, modern web-based examination system with a beautiful React.js frontend and robust Java backend.

[![Java](https://img.shields.io/badge/Java-11+-orange.svg)](https://www.java.com/)
[![React](https://img.shields.io/badge/React-18.2-blue.svg)](https://reactjs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

## ✨ Features

### 👨‍🎓 For Students
- 📝 **Interactive Exam Interface** - Take exams with live timer and question navigation
- 📊 **Performance Analytics** - View detailed results with grades and statistics
- 📚 **Subject Management** - Browse and enroll in courses
- 🎯 **Personalized Dashboard** - Track progress and upcoming exams

### 👨‍🏫 For Instructors
- ➕ **Exam Creation** - Design comprehensive examinations with multiple question types
- 📋 **Exam Management** - Edit, monitor, and manage all exams
- 📈 **Student Analytics** - Track student performance and progress
- 🎓 **Grade Management** - Automated grading with manual override options

### 👨‍💼 For Administrators
- 👥 **User Management** - Manage students, instructors, and administrators
- 📊 **System Analytics** - Comprehensive reporting and insights
- ⚙️ **System Configuration** - Configure system-wide settings
- 🔐 **Security Management** - Role-based access control

## 🚀 Quick Start

### Prerequisites
- ☕ JDK 11 or higher
- 🗄️ MySQL 8.0 or higher
- 📦 Maven 3.6 or higher
- 📱 Node.js 14+ and npm

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd "Mini Project"
   ```

2. **Set up the database**
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/sample_data.sql
   ```

3. **Configure database connection**
   Edit `config.properties`:
   ```properties
   db.url=jdbc:mysql://localhost:3306/examination_system
   db.username=root
   db.password=your_password
   ```

4. **Build backend**
   ```bash
   mvn clean install
   ```

5. **Install frontend dependencies**
   ```bash
   cd frontend
   npm install
   ```

### Running the Application

#### Option 1: Using the Quick Start Script (Windows)
```bash
START_FRONTEND.bat
```

#### Option 2: Manual Start

**Backend:**
```bash
mvn exec:java -Dexec.mainClass="com.examination.Main"
```

**Frontend:**
```bash
cd frontend
npm start
```

Access the application at: **http://localhost:3000**

## 🔐 Demo Credentials

| Role | Username | Password |
|------|----------|----------|
| Student | `student` | `password` |
| Instructor | `instructor` | `password` |
| Admin | `admin` | `password` |

## 🏗️ Architecture

### Technology Stack

#### Frontend
- ⚛️ **React 18** - Modern UI library
- 🎯 **React Router v6** - Client-side routing
- 🔌 **Axios** - HTTP client
- 🎨 **Custom CSS** - Beautiful, responsive design
- 🌐 **Context API** - State management

#### Backend
- ☕ **Java 11+** - Core application
- 🗄️ **MySQL** - Relational database
- 🔧 **JDBC** - Database connectivity
- 📦 **Maven** - Build automation

### Project Structure

```
Mini Project/
├── frontend/               # React application
│   ├── src/
│   │   ├── components/    # Reusable components
│   │   ├── pages/         # Page components
│   │   ├── services/      # API services
│   │   ├── context/       # React context
│   │   └── App.js         # Main app
│   ├── public/
│   └── package.json
├── src/main/java/
│   └── com/examination/
│       ├── config/        # Configuration
│       ├── dao/           # Data access layer
│       ├── model/         # Domain models
│       ├── service/       # Business logic
│       └── Main.java      # Entry point
├── database/
│   ├── schema.sql         # Database schema
│   └── sample_data.sql    # Sample data
├── pom.xml                # Maven configuration
└── config.properties      # App configuration
```

## 📚 Documentation

- 📖 [Project Summary](PROJECT_SUMMARY.md) - Complete overview
- 🚀 [Frontend Setup Guide](frontend/SETUP.md) - Detailed setup instructions
- 🎨 [UI Preview](UI_PREVIEW.md) - Visual design guide
- 📋 [Quick Start](QUICKSTART.md) - Fast setup guide

---

## Source: PROJECT_SUMMARY.md

# 🎓 Online Examination System - Project Summary

## ✅ Completed Tasks

### 1. ✨ Removed Food Order System
- Deleted all `foodorder` package files from `src/main/java/com/foodorder`
- Removed compiled classes from target directory
- Cleaned up project to focus only on examination system

### 2. 🎨 Created Beautiful React.js Frontend
A complete, modern, responsive frontend with:

#### 🔐 Authentication
- Login page with role-based routing
- Registration page for new users
- Protected routes for different user roles
- Mock authentication (ready for backend integration)

#### 👨‍🎓 Student Features
- **Dashboard** - Stats, upcoming exams, recent results
- **Exam List** - Browse and filter available exams
- **Take Exam** - Interactive exam interface with:
  - Live timer with warnings
  - Question navigation
  - Answer selection
  - Progress tracking
  - Submit confirmation
- **Results** - Detailed performance analytics with grades
- **Subjects** - Browse enrolled subjects

---
