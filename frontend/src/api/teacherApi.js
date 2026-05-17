import api from './axios'

export async function getTeacherQuizzes() {
  const { data } = await api.get('/teacher/quizzes')
  return data
}

export async function getTeacherQuizBoard() {
  const { data } = await api.get('/teacher/quizzes/board')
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
