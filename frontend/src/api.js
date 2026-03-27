export async function fetchJson(url, options = {}) {
  const response = await fetch(url, options)
  const text = await response.text()
  const data = text ? JSON.parse(text) : {}
  if (!response.ok) {
    throw new Error(typeof data === 'string' ? data : JSON.stringify(data, null, 2))
  }
  return data
}

export const getConversations = () => fetchJson('/api/conversations')

export const getConversation = (id) =>
  fetchJson(`/api/conversations/${encodeURIComponent(id)}`)

export const draftCoverLetter = (formData) =>
  fetchJson('/api/cover-letter/draft', { method: 'POST', body: formData })

export const reviewCoverLetter = (formData) =>
  fetchJson('/api/cover-letter/review', { method: 'POST', body: formData })

export const uploadDocument = (formData) =>
  fetchJson('/api/documents/upload', { method: 'POST', body: formData })
