/** Répare un JSON tronqué en fermant guillemets / crochets / accolades ouverts. */
function repairTruncatedJson(str) {
  let s = str.trim()
  const start = s.indexOf('{')
  if (start < 0) return null
  s = s.slice(start)

  let openBraces = 0
  let openBrackets = 0
  let inString = false
  let escaped = false

  for (let i = 0; i < s.length; i++) {
    const c = s[i]
    if (escaped) {
      escaped = false
      continue
    }
    if (c === '\\' && inString) {
      escaped = true
      continue
    }
    if (c === '"') {
      inString = !inString
      continue
    }
    if (inString) continue
    if (c === '{') openBraces++
    else if (c === '}') openBraces = Math.max(0, openBraces - 1)
    else if (c === '[') openBrackets++
    else if (c === ']') openBrackets = Math.max(0, openBrackets - 1)
  }

  let suffix = ''
  if (inString) suffix += '"'
  suffix += ']'.repeat(openBrackets) + '}'.repeat(openBraces)

  try {
    const parsed = JSON.parse(s + suffix)
    if (Array.isArray(parsed?.questions) && parsed.questions.length > 0) {
      return parsed
    }
  } catch {
    /* ignore */
  }
  return null
}

function tryParseJson(str) {
  try {
    const parsed = JSON.parse(str)
    if (Array.isArray(parsed?.questions)) return parsed
    return parsed
  } catch {
    return repairTruncatedJson(str)
  }
}

/** Normalise la réponse API / IA en objet { questions: [...] } ou { error }. */
export function parseAiResponse(data) {
  if (data == null) return { error: 'Réponse vide' }

  if (typeof data === 'object' && !Array.isArray(data)) {
    if (data.error) return data
    if (Array.isArray(data.questions)) return data
    if (typeof data.raw === 'string') {
      const inner = tryParseJson(data.raw)
      if (inner) return inner
      return { error: 'JSON tronqué — essayez 3 questions ou relancez', raw: data.raw }
    }
  }

  if (typeof data === 'string') {
    const parsed = tryParseJson(data)
    if (parsed) return parsed
    return { error: 'JSON invalide ou tronqué', raw: data }
  }

  return data
}
