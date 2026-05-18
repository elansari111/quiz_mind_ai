import api from './axios'

// ── Quiz CRUD ──────────────────────────────────────────
export const fetchMyQuizzes = () =>
  api.get('/quizzes/my').then(r => r.data).catch(() => [])

export const createQuiz = (payload) =>
  api.post('/quizzes', payload).then(r => r.data)

export const deleteQuiz = (id) =>
  api.delete(`/quizzes/${id}`)

// ── Quiz Questions ─────────────────────────────────────
export const fetchQuizWithQuestions = (id) =>
  api.get(`/quizzes/${id}`).then(r => r.data)

export const importQuestionsToQuiz = (quizId, questions) =>
  api.post(`/quizzes/${quizId}/questions/import`, { questions })

// ── Quiz Results ───────────────────────────────────────
export const fetchQuizSubmissions = (quizId) =>
  api.get(`/submissions/quiz/${quizId}`).then(r => r.data)

// ── Exam CRUD ──────────────────────────────────────────
export const fetchMyExams = () =>
  api.get('/exams/my').then(r => r.data).catch(() => [])

export const createExam = (payload) =>
  api.post('/exams', payload).then(r => r.data)

export const deleteExam = (id) =>
  api.delete(`/exams/${id}`)

// ── Exam Lifecycle ─────────────────────────────────────
export const openExamLobby = (id) =>
  api.post(`/exams/${id}/open-lobby`)

export const startExam = (id) =>
  api.post(`/exams/${id}/start`)

export const finishExam = (id) =>
  api.post(`/exams/${id}/finish`)

// ── Exam Questions ─────────────────────────────────────
export const fetchExamQuestions = (id) =>
  api.get(`/exams/${id}/questions`).then(r => r.data)

export const importQuestionsToExam = (examId, questions) =>
  api.post(`/exams/${examId}/questions/import`, { questions })

export const importFromQuizToExam = (examId, quizId) =>
  api.post(`/exams/${examId}/questions/import-quiz/${quizId}`)
