import http from './http.js'
import { toTopic } from './topic.js'

const toSuggestion = (s) => ({
  ...toTopic(s),
  nickname: s.nickname,
  status: s.status, // PENDING / APPROVED / REJECTED
  rejectReason: s.rejectReason,
  createdAt: s.createdAt.slice(0, 10).replaceAll('-', '.'),
})

// TopicForm이 넘긴 값 → multipart. 비어 있는 값은 보내지 않습니다.
const toFormData = (form) => {
  const data = new FormData()
  for (const [key, value] of Object.entries(form)) {
    if (value === null || value === '' || value === false) continue
    if (value instanceof Blob) data.append(key, value, `${key}.jpg`)
    else data.append(key, value)
  }
  return data
}

export const suggestTopic = (form) => http.post('/api/topic-suggestions', toFormData(form))
export const fetchMySuggestions = () => http.get('/api/topic-suggestions/me').then((res) => res.data.map(toSuggestion))

// 관리자 전용
export const createTopic = (form) => http.post('/api/admin/topics', toFormData(form))
export const updateTopic = (id, form) => http.put(`/api/admin/topics/${id}`, toFormData(form))
export const deleteTopic = (id) => http.delete(`/api/admin/topics/${id}`)
export const fetchPendingSuggestions = () =>
  http.get('/api/admin/topic-suggestions').then((res) => res.data.map(toSuggestion))
export const approveSuggestion = (id, form) => http.post(`/api/admin/topic-suggestions/${id}/approve`, toFormData(form))
export const rejectSuggestion = (id, reason) => http.post(`/api/admin/topic-suggestions/${id}/reject`, { reason })

export const topicError = (error) => {
  if (error.response?.status === 403) return '관리자 권한을 확인하지 못했어요. 로그아웃한 뒤 다시 로그인해 주세요.'
  return error.response?.data?.message || '처리하지 못했어요. 잠시 후 다시 시도해 주세요.'
}
