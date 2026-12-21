// DB 카테고리 이름 → 화면에서 쓰는 키와 이모지.
// 방·카드 목업과 카드 아트(claimArt.js)가 'love' 같은 문자열 키를 쓰기 때문에 키는 그대로 둡니다.
export const CATEGORY_META = {
  '연애': { key: 'love', emoji: '💙' },
  '일상': { key: 'daily', emoji: '📘' },
  'if': { key: 'if', emoji: '🏠' },
  '직장/학교': { key: 'work', emoji: '🎓' },
  '음식': { key: 'food', emoji: '🍲' },
  '매운맛': { key: 'spicy', emoji: '🔥' },
}

// 표에 없는 이름이면 이름을 그대로 키로 씁니다.
export const toCategoryKey = (name) => CATEGORY_META[name]?.key ?? name
