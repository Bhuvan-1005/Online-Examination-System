-- Sample Data for Online Examination System

USE online_examination_db;

-- Insert Sample Users (Admin, Instructors, Students)
INSERT INTO users (username, password, email, full_name, phone, role) VALUES
('admin', 'admin123', 'admin@examportal.com', 'System Administrator', '9876543210', 'ADMIN'),
('prof_smith', 'prof123', 'smith@university.edu', 'Dr. John Smith', '9876543211', 'INSTRUCTOR'),
('prof_jones', 'prof123', 'jones@university.edu', 'Dr. Sarah Jones', '9876543212', 'INSTRUCTOR'),
('student001', 'stud123', 'alice@student.edu', 'Alice Johnson', '9876543213', 'STUDENT'),
('student002', 'stud123', 'bob@student.edu', 'Bob Williams', '9876543214', 'STUDENT'),
('student003', 'stud123', 'carol@student.edu', 'Carol Brown', '9876543215', 'STUDENT'),
('student004', 'stud123', 'david@student.edu', 'David Miller', '9876543216', 'STUDENT');

-- Insert Sample Subjects
INSERT INTO subjects (subject_code, subject_name, description, instructor_id) VALUES
('CS101', 'Introduction to Programming', 'Basic programming concepts using Python', 2),
('CS201', 'Data Structures and Algorithms', 'Core data structures and algorithm design', 2),
('CS301', 'Database Management Systems', 'Relational databases, SQL, and DBMS concepts', 3),
('MATH101', 'Calculus I', 'Differential and integral calculus', 3),
('ENG101', 'Technical Writing', 'Writing technical documentation and reports', 2);

-- Insert Sample Exams
INSERT INTO exams (exam_title, subject_id, instructor_id, description, duration_minutes, total_marks, passing_marks, exam_date, start_time, end_time) VALUES
('Midterm Exam - Programming Basics', 1, 2, 'Covers variables, loops, and functions', 60, 50, 25, '2025-12-18', '10:00:00', '23:59:00'),
('Final Exam - Programming', 1, 2, 'Comprehensive programming exam', 90, 100, 50, '2025-12-19', '10:00:00', '23:59:00'),
('Quiz 1 - Data Structures', 2, 2, 'Arrays, linked lists, and stacks', 30, 20, 10, '2025-12-18', '09:00:00', '23:59:00'),
('Midterm - DBMS Concepts', 3, 3, 'SQL queries and normalization', 75, 75, 38, '2025-12-19', '11:00:00', '23:59:00'),
('Final - Database Systems', 3, 3, 'Complete DBMS coverage', 120, 100, 50, '2025-12-20', '10:00:00', '23:59:00');

-- Insert Sample Questions for Exam 1 (Programming Basics)
INSERT INTO questions (exam_id, question_text, question_type, marks, difficulty_level, correct_answer) VALUES
(1, 'What is the output of print(5 + 3 * 2)?', 'MCQ', 5, 'EASY', NULL),
(1, 'Which keyword is used to define a function in Python?', 'MCQ', 5, 'EASY', NULL),
(1, 'A variable name can start with a number. True or False?', 'TRUE_FALSE', 5, 'EASY', 'FALSE'),
(1, 'What does the "break" statement do in a loop?', 'MCQ', 5, 'MEDIUM', NULL),
(1, 'Write a function to calculate the factorial of a number.', 'SHORT_ANSWER', 10, 'MEDIUM', 'def factorial(n): return 1 if n <= 1 else n * factorial(n-1)'),
(1, 'Lists in Python are mutable. True or False?', 'TRUE_FALSE', 5, 'EASY', 'TRUE'),
(1, 'What is the time complexity of binary search?', 'MCQ', 5, 'MEDIUM', NULL),
(1, 'Explain the difference between "==" and "is" in Python.', 'SHORT_ANSWER', 10, 'HARD', '== compares values, is compares object identity');

-- Insert Options for MCQ Questions
-- Question 1 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(1, '11', TRUE, 1),
(1, '16', FALSE, 2),
(1, '13', FALSE, 3),
(1, '10', FALSE, 4);

-- Question 2 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(2, 'function', FALSE, 1),
(2, 'def', TRUE, 2),
(2, 'func', FALSE, 3),
(2, 'define', FALSE, 4);

-- Question 3 options (TRUE_FALSE)
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(3, 'True', FALSE, 1),
(3, 'False', TRUE, 2);

-- Question 4 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(4, 'Continues to the next iteration', FALSE, 1),
(4, 'Exits the loop', TRUE, 2),
(4, 'Pauses the loop', FALSE, 3),
(4, 'Restarts the loop', FALSE, 4);

-- Question 6 options (TRUE_FALSE)
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(6, 'True', TRUE, 1),
(6, 'False', FALSE, 2);

-- Question 7 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(7, 'O(n)', FALSE, 1),
(7, 'O(log n)', TRUE, 2),
(7, 'O(n^2)', FALSE, 3),
(7, 'O(1)', FALSE, 4);

-- Insert Sample Questions for Exam 3 (Data Structures Quiz)
INSERT INTO questions (exam_id, question_text, question_type, marks, difficulty_level, correct_answer) VALUES
(3, 'What is the time complexity of inserting an element at the end of an array?', 'MCQ', 5, 'MEDIUM', NULL),
(3, 'A stack follows LIFO principle. True or False?', 'TRUE_FALSE', 5, 'EASY', 'TRUE'),
(3, 'Which data structure uses two pointers (front and rear)?', 'MCQ', 5, 'EASY', NULL),
(3, 'Explain the difference between stack and queue.', 'SHORT_ANSWER', 5, 'MEDIUM', 'Stack: LIFO, Queue: FIFO');

-- Options for Question 9
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(9, 'O(1)', TRUE, 1),
(9, 'O(n)', FALSE, 2),
(9, 'O(log n)', FALSE, 3),
(9, 'O(n^2)', FALSE, 4);

-- Question 10 options (TRUE_FALSE)
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(10, 'True', TRUE, 1),
(10, 'False', FALSE, 2);

-- Options for Question 11
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(11, 'Stack', FALSE, 1),
(11, 'Queue', TRUE, 2),
(11, 'Tree', FALSE, 3),
(11, 'Graph', FALSE, 4);

-- Insert Sample Questions for Exam 2 (Final Exam - Programming)
INSERT INTO questions (exam_id, question_text, question_type, marks, difficulty_level, correct_answer) VALUES
(2, 'What is object-oriented programming?', 'MCQ', 10, 'MEDIUM', NULL),
(2, 'Python supports multiple inheritance. True or False?', 'TRUE_FALSE', 10, 'EASY', 'TRUE'),
(2, 'Which method is called when an object is created in Python?', 'MCQ', 10, 'MEDIUM', NULL),
(2, 'What is the difference between a list and a tuple?', 'SHORT_ANSWER', 15, 'MEDIUM', 'Lists are mutable, tuples are immutable'),
(2, 'What does the "lambda" keyword do in Python?', 'MCQ', 10, 'MEDIUM', NULL),
(2, 'Explain exception handling in Python.', 'SHORT_ANSWER', 15, 'HARD', 'Using try-except blocks to handle runtime errors'),
(2, 'The "self" keyword refers to the class itself. True or False?', 'TRUE_FALSE', 10, 'EASY', 'FALSE'),
(2, 'What is list comprehension in Python?', 'MCQ', 10, 'MEDIUM', NULL),
(2, 'Name three built-in data types in Python.', 'SHORT_ANSWER', 10, 'EASY', 'int, str, list (or any three valid types)');

-- Options for Exam 2 Questions
-- Question 13 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(13, 'A paradigm based on objects and classes', TRUE, 1),
(13, 'A way to write functional code', FALSE, 2),
(13, 'A procedural programming style', FALSE, 3),
(13, 'A database design pattern', FALSE, 4);

-- Question 14 options (TRUE_FALSE)
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(14, 'True', TRUE, 1),
(14, 'False', FALSE, 2);

-- Question 15 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(15, '__start__()', FALSE, 1),
(15, '__init__()', TRUE, 2),
(15, '__new__()', FALSE, 3),
(15, '__create__()', FALSE, 4);

-- Question 17 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(17, 'Creates a named function', FALSE, 1),
(17, 'Creates an anonymous function', TRUE, 2),
(17, 'Imports a module', FALSE, 3),
(17, 'Defines a class', FALSE, 4);

-- Question 19 options (TRUE_FALSE)
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(19, 'True', FALSE, 1),
(19, 'False', TRUE, 2);

-- Question 20 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(20, 'A way to filter lists', FALSE, 1),
(20, 'A concise way to create lists', TRUE, 2),
(20, 'A sorting algorithm', FALSE, 3),
(20, 'A type of loop', FALSE, 4);

-- Insert Sample Questions for Exam 4 (Midterm - DBMS Concepts)
INSERT INTO questions (exam_id, question_text, question_type, marks, difficulty_level, correct_answer) VALUES
(4, 'What does SQL stand for?', 'MCQ', 5, 'EASY', NULL),
(4, 'A primary key can have NULL values. True or False?', 'TRUE_FALSE', 5, 'EASY', 'FALSE'),
(4, 'Which SQL command is used to retrieve data?', 'MCQ', 5, 'EASY', NULL),
(4, 'What is normalization in databases?', 'SHORT_ANSWER', 10, 'MEDIUM', 'Process of organizing data to reduce redundancy'),
(4, 'Which normal form eliminates transitive dependencies?', 'MCQ', 10, 'HARD', NULL),
(4, 'Explain the difference between DELETE and TRUNCATE.', 'SHORT_ANSWER', 10, 'MEDIUM', 'DELETE removes rows one by one and can be rolled back, TRUNCATE removes all rows quickly and cannot be rolled back'),
(4, 'Foreign keys enforce referential integrity. True or False?', 'TRUE_FALSE', 5, 'EASY', 'TRUE'),
(4, 'What is an index in a database?', 'MCQ', 10, 'MEDIUM', NULL),
(4, 'A relation in DBMS is also known as what?', 'MCQ', 5, 'EASY', NULL),
(4, 'What is ACID in database transactions?', 'SHORT_ANSWER', 10, 'HARD', 'Atomicity, Consistency, Isolation, Durability');

-- Options for Exam 4 Questions
-- Question 22 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(22, 'Simple Query Language', FALSE, 1),
(22, 'Structured Query Language', TRUE, 2),
(22, 'Standard Question Language', FALSE, 3),
(22, 'System Query Logic', FALSE, 4);

-- Question 23 options (TRUE_FALSE)
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(23, 'True', FALSE, 1),
(23, 'False', TRUE, 2);

-- Question 24 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(24, 'INSERT', FALSE, 1),
(24, 'SELECT', TRUE, 2),
(24, 'UPDATE', FALSE, 3),
(24, 'DELETE', FALSE, 4);

-- Question 26 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(26, '1NF', FALSE, 1),
(26, '2NF', FALSE, 2),
(26, '3NF', TRUE, 3),
(26, 'BCNF', FALSE, 4);

-- Question 28 options (TRUE_FALSE)
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(28, 'True', TRUE, 1),
(28, 'False', FALSE, 2);

-- Question 29 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(29, 'A type of join', FALSE, 1),
(29, 'A data structure for fast retrieval', TRUE, 2),
(29, 'A backup mechanism', FALSE, 3),
(29, 'A security feature', FALSE, 4);

-- Question 30 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(30, 'Column', FALSE, 1),
(30, 'Table', TRUE, 2),
(30, 'Row', FALSE, 3),
(30, 'Field', FALSE, 4);

-- Insert Sample Questions for Exam 5 (Final - Database Systems)
INSERT INTO questions (exam_id, question_text, question_type, marks, difficulty_level, correct_answer) VALUES
(5, 'What is a database transaction?', 'MCQ', 10, 'MEDIUM', NULL),
(5, 'Denormalization improves query performance. True or False?', 'TRUE_FALSE', 10, 'MEDIUM', 'TRUE'),
(5, 'Which join returns all records when there is a match in either table?', 'MCQ', 10, 'MEDIUM', NULL),
(5, 'Explain the difference between clustered and non-clustered indexes.', 'SHORT_ANSWER', 15, 'HARD', 'Clustered index determines physical order of data, non-clustered creates separate structure'),
(5, 'What is a stored procedure?', 'MCQ', 10, 'MEDIUM', NULL),
(5, 'NoSQL databases do not support ACID properties. True or False?', 'TRUE_FALSE', 10, 'MEDIUM', 'FALSE'),
(5, 'What is database sharding?', 'SHORT_ANSWER', 15, 'HARD', 'Horizontal partitioning of data across multiple servers'),
(5, 'Which SQL clause is used to filter groups?', 'MCQ', 10, 'EASY', NULL),
(5, 'Explain CAP theorem.', 'SHORT_ANSWER', 10, 'HARD', 'Consistency, Availability, Partition tolerance - only 2 can be guaranteed');

-- Options for Exam 5 Questions
-- Question 32 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(32, 'A single database operation', FALSE, 1),
(32, 'A sequence of operations treated as a single unit', TRUE, 2),
(32, 'A backup process', FALSE, 3),
(32, 'A security protocol', FALSE, 4);

-- Question 33 options (TRUE_FALSE)
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(33, 'True', TRUE, 1),
(33, 'False', FALSE, 2);

-- Question 34 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(34, 'INNER JOIN', FALSE, 1),
(34, 'FULL OUTER JOIN', TRUE, 2),
(34, 'LEFT JOIN', FALSE, 3),
(34, 'CROSS JOIN', FALSE, 4);

-- Question 36 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(36, 'A function in SQL', FALSE, 1),
(36, 'A precompiled SQL code that can be executed', TRUE, 2),
(36, 'A type of index', FALSE, 3),
(36, 'A backup method', FALSE, 4);

-- Question 37 options (TRUE_FALSE)
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(37, 'True', FALSE, 1),
(37, 'False', TRUE, 2);

-- Question 39 options
INSERT INTO options (question_id, option_text, is_correct, option_order) VALUES
(39, 'WHERE', FALSE, 1),
(39, 'HAVING', TRUE, 2),
(39, 'GROUP BY', FALSE, 3),
(39, 'ORDER BY', FALSE, 4);

-- Insert Sample Enrollments
INSERT INTO enrollments (student_id, subject_id, status) VALUES
(4, 1, 'ACTIVE'),
(4, 2, 'ACTIVE'),
(4, 3, 'ACTIVE'),  -- Added Database Systems for student 4
(5, 1, 'ACTIVE'),
(5, 3, 'ACTIVE'),
(6, 1, 'ACTIVE'),
(6, 2, 'ACTIVE'),
(6, 3, 'ACTIVE'),  -- Added Database Systems for student 6
(7, 3, 'ACTIVE');

-- Insert Sample Exam Attempts
INSERT INTO exam_attempts (exam_id, student_id, start_time, end_time, status, total_score, percentage, result) VALUES
(1, 4, '2025-12-20 10:00:00', '2025-12-20 10:55:00', 'EVALUATED', 42.00, 84.00, 'PASS'),
(1, 5, '2025-12-20 10:00:00', '2025-12-20 10:58:00', 'EVALUATED', 35.00, 70.00, 'PASS'),
(3, 6, '2025-12-18 09:00:00', '2025-12-18 09:28:00', 'EVALUATED', 18.00, 90.00, 'PASS');

-- Insert Sample Student Answers
INSERT INTO student_answers (attempt_id, question_id, selected_option_id, marks_obtained, is_correct) VALUES
(1, 1, 1, 5.00, TRUE),
(1, 2, 6, 5.00, TRUE),
(1, 3, NULL, 5.00, TRUE),
(1, 4, 10, 5.00, TRUE);

-- Insert Sample Results
INSERT INTO results (attempt_id, student_id, exam_id, total_marks, marks_obtained, percentage, grade, result_status, remarks, evaluated_by) VALUES
(1, 4, 1, 50, 42.00, 84.00, 'A', 'PASS', 'Excellent performance', 2),
(2, 5, 1, 50, 35.00, 70.00, 'B', 'PASS', 'Good work', 2),
(3, 6, 3, 20, 18.00, 90.00, 'A+', 'PASS', 'Outstanding', 2);
