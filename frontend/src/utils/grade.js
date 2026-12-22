// 토론가 등급: 승리 수만으로 정합니다. 높은 등급부터 확인합니다.
const GRADES = [
  { minWins: 20, label: '💎 다이아 토론가' },
  { minWins: 10, label: '🥇 골드 토론가' },
  { minWins: 3, label: '🥈 실버 토론가' },
  { minWins: 0, label: '🥉 브론즈 토론가' },
]

export const getGrade = (wins) => GRADES.find((g) => wins >= g.minWins).label
