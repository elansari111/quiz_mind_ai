import api from './axios'
import { claimTabSession, createTabSessionId, storeTabSession } from '../utils/quizTabLock'

/** Quiz disponibles pour l'étudiant (module eval). */
export async function getAvailableQuizzes() {
  const { data } = await api.get('/student/quizzes')
  return data
}

/** Démarre une tentative et retourne { tentativeId, tabSessionId }. */
export async function startQuiz(quizId) {
  const tabSessionId = createTabSessionId()
  const { data } = await api.post(`/student/quiz/${quizId}/start`, null, {
    headers: { 'X-Quiz-Tab-Session': tabSessionId },
  })
  const sessionId = data.tabSessionId || tabSessionId
  storeTabSession(data.tentativeId, sessionId)
  claimTabSession(data.tentativeId, sessionId)
  return { ...data, tabSessionId: sessionId }
}

/** Questions + métadonnées timer pour une tentative. */
export async function getQuizQuestions(tentativeId) {
  const { data } = await api.get(`/student/tentative/${tentativeId}/questions`)
  return data
}

/** Soumet les réponses : [{ questionId, reponse }, ...]. */
export async function submitQuiz(tentativeId, answers) {
  const tabSessionId = sessionStorage.getItem(`eval-tab-session-${tentativeId}`)
  const { data } = await api.post(`/student/tentative/${tentativeId}/submit`, answers, {
    headers: tabSessionId ? { 'X-Quiz-Tab-Session': tabSessionId } : {},
  })
  return data
}

/** Résultat d'une tentative terminée ou expirée. */
export async function getQuizResult(tentativeId) {
  const { data } = await api.get(`/student/tentative/${tentativeId}/result`)
  return data
}

/** Signale la progression (réponses saisies) au professeur en temps réel. */
export async function reportQuizProgress(tentativeId, answeredCount, totalQuestions) {
  await api.post(`/student/tentative/${tentativeId}/progress`, { answeredCount, totalQuestions })
}
