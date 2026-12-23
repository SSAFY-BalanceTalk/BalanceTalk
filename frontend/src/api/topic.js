import http from './http.js'
import { toImageUrl } from './image.js'

// 주제 API 응답의 sideALabel/sideBLabel을 화면에서 쓰는 sideA/sideB 이름으로 바꿉니다.
export const toTopic = (t) => ({
  id: t.id,
  categoryId: t.categoryId,
  question: t.question,
  assumptions: t.assumptions,
  sideA: t.sideALabel,
  sideB: t.sideBLabel,
  sideAImageUrl: toImageUrl(t.sideAImageUrl), // 입장별 카드 이미지 (없으면 null)
  sideBImageUrl: toImageUrl(t.sideBImageUrl),
})

// 카테고리 목록: [{ id, name }]
export const fetchCategories = () => http.get('/api/categories').then((res) => res.data)

// 카테고리별 주제 목록 (ACTIVE만)
export const fetchTopicsByCategory = (categoryId) =>
  http.get(`/api/categories/${categoryId}/topics`).then((res) => res.data.map(toTopic))

// 주제 하나
export const fetchTopic = (topicId) => http.get(`/api/topics/${topicId}`).then((res) => toTopic(res.data))
