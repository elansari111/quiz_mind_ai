import api from './axios'

export async function startExamSession(examId) {
  const { data } = await api.post(`/submissions/exam/${examId}/start`)
  return data
}

export async function getActiveExamSubmission(examId) {
  const { data, status } = await api.get(`/submissions/exam/${examId}/active`, {
    validateStatus: (s) => s === 200 || s === 204,
  })
  return status === 200 ? data : null
}

export async function getExamAttempts(examId) {
  const { data } = await api.get(`/exams/${examId}/attempts`)
  return data
}

export async function getExamStatistics(examId) {
  const { data } = await api.get(`/exams/${examId}/statistics`)
  return data
}

export async function getExamLeaderboard(examId) {
  const { data } = await api.get(`/exams/${examId}/leaderboard`)
  return data
}

export async function reportExamProgress(submissionId, answeredCount, totalQuestions) {
  await api.post(`/submissions/${submissionId}/progress`, { answeredCount, totalQuestions })
}
