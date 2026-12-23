import http from './http.js'
import { toImageUrl } from './image.js'
import { toCategoryKey } from '../utils/category.js'

// '2026-12-21T17:30:00' → '2026.12.21'
const toDateLabel = (iso) => (iso ? iso.slice(0, 10).replaceAll('-', '.') : '')

// 카드 API 응답을 카드도감 화면에서 쓰던 필드 이름으로 바꿉니다.
const toCard = (c) => ({
  id: c.id,
  category: toCategoryKey(c.categoryName),
  topicQuestion: c.topicQuestion,
  claim: c.myClaim,
  opponentClaim: c.opponentClaim,
  opponentNickname: c.opponentNickname, // 상대 닉네임을 저장하기 전에 받은 카드는 null일 수 있습니다
  imageUrl: toImageUrl(c.myClaimImageUrl), // 없으면 null → ClaimArt 그림으로 대신 보여 줍니다
  score: c.score,
  acquiredAt: toDateLabel(c.acquiredAt),
  step1Argument: c.openingArgument,
  step2AiSummary: c.aiSummary,
  step3Closing: c.closingArgument,
})

// 내 승리 카드 목록 (최신순)
export const fetchMyCards = () => http.get('/api/cards/me').then((res) => res.data.map(toCard))
