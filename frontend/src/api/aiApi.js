import api from './axios'

/**
 * Generate questions from plain text.
 * @param {{ text: string, nbQuestions: number, type: string, difficulty: string }} config
 */
export const generateFromText = (config) =>
  api.post('/ai/generate/from-text', config).then(r => r.data)

/**
 * Generate questions from an uploaded PDF file.
 * @param {File} file
 * @param {{ nbQuestions: number, type: string, difficulty: string }} config
 */
export const generateFromPdf = (file, config) => {
  const fd = new FormData()
  fd.append('file', file)
  fd.append('nbQuestions', config.nbQuestions)
  fd.append('type', config.type)
  fd.append('difficulty', config.difficulty)
  return api
    .post('/ai/generate/from-pdf', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
    .then(r => r.data)
}
