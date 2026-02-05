import api from './api';

export const authService = {
  login: async (username, password) => {
    const response = await api.post('/auth/login', { username, password });
    return response.data;
  },

  register: async (userData) => {
    const response = await api.post('/auth/register', userData);
    return response.data;
  },

  logout: () => {
    localStorage.removeItem('user');
  },
};

export const userService = {
  getProfile: async () => {
    const response = await api.get('/users/profile');
    return response.data;
  },

  updateProfile: async (userData) => {
    const response = await api.put('/users/profile', userData);
    return response.data;
  },

  getAllUsers: async () => {
    const response = await api.get('/users');
    return response.data;
  },
};

export const examService = {
  getAllExams: async () => {
    const response = await api.get('/exams');
    return response.data;
  },

  getExamById: async (examId) => {
    const response = await api.get(`/exams/${examId}`);
    return response.data;
  },

  getExamsBySubject: async (subjectId) => {
    const response = await api.get(`/exams/subject/${subjectId}`);
    return response.data;
  },

  getAvailableExams: async (studentId) => {
    const response = await api.get(`/exams/available/${studentId}`);
    return response.data;
  },

  createExam: async (examData) => {
    const response = await api.post('/exams', examData);
    return response.data;
  },

  updateExam: async (examId, examData) => {
    const response = await api.put(`/exams/${examId}`, examData);
    return response.data;
  },

  deleteExam: async (examId) => {
    const response = await api.delete(`/exams/${examId}`);
    return response.data;
  },

  startExam: async (examId, studentId) => {
    const response = await api.post('/exam-attempts/start', { examId, studentId });
    return response.data;
  },

  submitAnswer: async (answerData) => {
    const response = await api.post('/exam-attempts/answer', answerData);
    return response.data;
  },

  submitExam: async (attemptId) => {
    const response = await api.post(`/exam-attempts/${attemptId}/submit`);
    return response.data;
  },
};

export const questionService = {
  getQuestionsByExam: async (examId) => {
    const response = await api.get(`/questions/exam/${examId}`);
    return response.data;
  },

  createQuestion: async (questionData) => {
    const response = await api.post('/questions', questionData);
    return response.data;
  },

  updateQuestion: async (questionId, questionData) => {
    const response = await api.put(`/questions/${questionId}`, questionData);
    return response.data;
  },

  deleteQuestion: async (questionId) => {
    const response = await api.delete(`/questions/${questionId}`);
    return response.data;
  },
};

export const resultService = {
  getStudentResults: async (studentId) => {
    const response = await api.get(`/results/student/${studentId}`);
    return response.data;
  },

  getResultByAttempt: async (attemptId) => {
    const response = await api.get(`/results/attempt/${attemptId}`);
    return response.data;
  },

  getResultsByExam: async (examId) => {
    const response = await api.get(`/results/exam/${examId}`);
    return response.data;
  },
};

export const subjectService = {
  getAllSubjects: async () => {
    const response = await api.get('/subjects');
    return response.data;
  },

  getSubjectById: async (subjectId) => {
    const response = await api.get(`/subjects/${subjectId}`);
    return response.data;
  },

  createSubject: async (subjectData) => {
    const response = await api.post('/subjects', subjectData);
    return response.data;
  },

  updateSubject: async (subjectId, subjectData) => {
    const response = await api.put(`/subjects/${subjectId}`, subjectData);
    return response.data;
  },

  enrollStudent: async (subjectId, studentId) => {
    const response = await api.post('/subjects/enroll', { subjectId, studentId });
    return response.data;
  },

  getEnrolledSubjects: async (studentId) => {
    const response = await api.get(`/subjects/student/${studentId}`);
    return response.data;
  },
};
