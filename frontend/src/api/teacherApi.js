import api from './axios'

export async function getTeacherQuizzes() {
  const { data } = await api.get('/teacher/quizzes')
  return data
}

export async function getTeacherQuizBoard() {
  const { data } = await api.get('/teacher/quizzes/board')
  return data
}

/** Crée un quiz eval (visible par les étudiants + suivi live). */
export async function createEvalQuiz(payload) {
  const { data } = await api.post('/teacher/quizzes', payload)
  return data
}

export async function getQuizAttempts(quizId) {
  const { data } = await api.get(`/teacher/quiz/${quizId}/attempts`)
  return data
}

export async function getTentativeDetail(tentativeId) {
  const { data } = await api.get(`/teacher/tentative/${tentativeId}/detail`)
  return data
}

export async function getQuizLeaderboard(quizId) {
  const { data } = await api.get(`/teacher/quiz/${quizId}/leaderboard`)
  return data
}

export async function getQuizStatistics(quizId) {
  const { data } = await api.get(`/teacher/quiz/${quizId}/statistics`)
  return data
}
