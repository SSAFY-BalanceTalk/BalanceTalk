// 카드 등급: 같은 카드를 모은 장수로 정합니다. 높은 등급부터 확인합니다.
const RARITIES = [
  { key: 'legend', label: 'LEGEND', minCount: 5 },
  { key: 'rare', label: 'RARE', minCount: 3 },
  { key: 'normal', label: 'NORMAL', minCount: 1 },
]

export const getRarity = (count) => RARITIES.find((r) => count >= r.minCount)

// 다음 등급까지 남은 장수. 가장 높은 등급이면 null
export const getNextRarity = (count) => {
  const next = RARITIES.findLast((r) => count < r.minCount)
  return next ? { label: next.label, left: next.minCount - count } : null
}

// 같은 주제에서 같은 주장으로 이긴 카드끼리 묶습니다. 받은 순서(최신순)는 그대로 둡니다.
export const stackCards = (cards) => {
  const stacks = new Map()
  for (const card of cards) {
    const key = `${card.topicQuestion}\n${card.claim}`
    if (!stacks.has(key)) stacks.set(key, { key, cards: [] })
    stacks.get(key).cards.push(card)
  }
  return [...stacks.values()]
}
