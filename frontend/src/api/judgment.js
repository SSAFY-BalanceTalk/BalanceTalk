import http from './http.js'

export const gameReview = id => http.get(`/api/games/${id}/review`).then(res => res.data)

// AI가 답할 때까지 기다리는 최대 시간. 보통 수십 초 안에 끝납니다.
const AI_TIMEOUT = 120_000

const post = (path, body) =>
  http.post(`/api/judgments/practice${path}`, body, { timeout: AI_TIMEOUT }).then((res) => res.data)

// 연습용 AI 요약·판정: 서버에 저장되지 않고 카드도 생기지 않습니다.
// body: { topicId, openingA, openingB, closingA, closingB, messages: [{ messageId, side, content }] }
export const summarizePractice = (body) => post('/summary', body) // { summaryA, summaryB }
export const judgePractice = (body) => post('', body) // { winnerSide, scoreA, scoreB, reason, playerA, playerB, keyMoment }

export function judgmentError(error) {
  if (error.code === 'ECONNABORTED') return 'AI 응답이 너무 오래 걸려요. 잠시 후 다시 시도해 주세요.'
  return ({
    400: '토론 내용을 확인해 주세요. 변론은 500자, 채팅은 300자까지 쓸 수 있어요.',
    401: '로그인이 필요해요.',
    404: '주제를 찾을 수 없거나 AI 판정 연습이 꺼져 있어요.',
    502: 'AI가 답을 만들지 못했어요. 다시 시도해 주세요.',
  })[error.response?.status] ?? '서버에 연결하지 못했어요. 잠시 후 다시 시도해 주세요.'
}
