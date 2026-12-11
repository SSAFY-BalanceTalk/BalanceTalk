// 주장 텍스트로 카드 아트(색, 무늬, 모티프)를 결정합니다.
// 같은 문장이면 언제나 같은 그림이 나오고, 문장이 다르면 그림도 달라집니다.

const MOTIFS = [
  // 한 주제의 두 주장이 같은 그림이 되지 않도록 구체적인 표현을 먼저 봅니다.
  [/하루 종일 연락/, '📞'],
  [/한 번만 연락/, '📩'],
  [/나를 더 좋아/, '🥰'],
  [/내가 더 좋아/, '😍'],
  [/주 4일/, '🏖️'],
  [/주 5일/, '🗓️'],
  [/싫어하는 일/, '💸'],
  [/좋아하는 일/, '🎨'],
  [/부먹/, '🫗'],
  [/찍먹/, '🥢'],
  [/남의 생각/, '👂'],
  [/내 생각/, '📢'],
  [/카레맛 똥/, '💩'],
  [/똥맛 카레/, '🍛'],
  [/술/, '🍻'],
  [/더 좋아하는/, '💗'],
  [/차분히/, '🍵'],
  [/고릴라/, '🦍'],
  [/성인 ?100명|100명/, '👥'],
  [/스마트폰/, '📱'],
  [/무인도/, '🏝️'],
  [/세종대왕/, '📜'],
  [/다빈치/, '🎨'],
  [/동물/, '🦁'],
  [/언어/, '🌐'],
  [/카레/, '🍛'],
  [/삼겹살/, '🥓'],
  [/물냉면/, '🧊'],
  [/비빔냉면/, '🌶️'],
  [/밥/, '🍚'],
  [/면 없이/, '🍝'],
  [/단 음식/, '🍰'],
  [/매운/, '🌶️'],
  [/검색/, '🔍'],
  [/카톡|단톡/, '💬'],
  [/유튜브|영상/, '🎬'],
  [/랩/, '🎤'],
  [/와이파이/, '📶'],
  [/반팔/, '👕'],
  [/회식/, '🍻'],
  [/대기업/, '🏢'],
  [/스타트업/, '🚀'],
  [/레거시/, '🦖'],
  [/요구사항/, '📋'],
  [/코드/, '💻'],
  [/기념일/, '🎂'],
  [/반반/, '⚖️'],
  [/번갈아/, '🔁'],
  [/데이트/, '💑'],
  [/싸우/, '⚡'],
  [/배달/, '🛵'],
  [/포장|걸어서/, '🚶'],
  [/무계획/, '🎲'],
  [/계획/, '🗺️'],
  [/난방/, '🔥'],
  [/에어컨/, '❄️'],
  [/쉬는 주말/, '🛋️'],
  [/노는 주말/, '🎡'],
  [/10억|현금/, '💰'],
  [/10년 전/, '⏳'],
  [/주 ?[45]일/, '📅'],
  [/아서왕|기사|원탁/, '⚔️'],
  [/칭기즈칸|몽골|기마/, '🏹'],
  [/역세권|지하철/, '🚇'],
  [/자취방|신축|원룸/, '🏠'],
  [/투명/, '👻'],
  [/하늘|날기/, '🕊️'],
  [/재택/, '🏡'],
  [/좋은 상사/, '😇'],
  [/나쁜 상사/, '😈'],
  [/부먹|찍먹|탕수육/, '🥢'],
  [/아침/, '🌅'],
  [/저녁/, '🌆'],
  [/생각/, '💭'],
  [/첫눈/, '💘'],
  [/친구/, '🤝'],
  [/연락/, '📱'],
  [/샤워|목욕|씻/, '🚿'],
  [/양치|칫솔|치약/, '🪥'],
  [/탄산|콜라|사이다|음료/, '🥤'],
  [/라면/, '🍜'],
  [/치킨/, '🍗'],
  [/피자/, '🍕'],
  [/커피/, '☕'],
  [/술|맥주|소주/, '🍻'],
  [/야근|출근|회사|직장/, '💼'],
  [/백수|자유|쉬/, '🛋️'],
  [/돈|월 ?\d|연봉|복권/, '💰'],
  [/과거|돌아가/, '⏳'],
  [/미래/, '🔭'],
  [/여름|더위/, '☀️'],
  [/겨울|추위/, '❄️'],
  [/잠|수면|밤새/, '🌙'],
  [/폰|스마트폰|인터넷|SNS/i, '📱'],
  [/여행|비행/, '✈️'],
  [/바다|수영/, '🌊'],
  [/고양이/, '🐱'],
  [/강아지|개/, '🐶'],
  [/애인|연애|사랑|남사친|여사친/, '💞'],
  [/게임/, '🎮'],
  [/음악|노래/, '🎧'],
]

const CATEGORY_MOTIFS = {
  love: '💞',
  daily: '🗓️',
  if: '🔮',
  work: '💼',
  food: '🍽️',
  spicy: '🌶️',
}

const FALLBACK_MOTIFS = ['⚖️', '💡', '🎯', '🧠', '🔥', '⭐']

// 앱 톤(베이지·올리브·포레스트)에 어울리는 팔레트
export const PALETTES = [
  { name: 'olive',   bg: ['#E6E8D2', '#B9BE8C'], ink: '#41442A', accent: '#6B7042' },
  { name: 'forest',  bg: ['#C9DAD2', '#6E9486'], ink: '#152925', accent: '#1E3A34' },
  { name: 'clay',    bg: ['#F2DFD6', '#D59B82'], ink: '#5E3327', accent: '#9D5741' },
  { name: 'tide',    bg: ['#DDE8EF', '#8EAEC5'], ink: '#273F54', accent: '#43698A' },
  { name: 'mustard', bg: ['#F3E6C4', '#D4B46A'], ink: '#4D3B12', accent: '#9A7420' },
  { name: 'plum',    bg: ['#E9DCE2', '#B68C9E'], ink: '#43263A', accent: '#7D4A65' },
]

export const PATTERNS = ['rays', 'rings', 'dots', 'stripes', 'waves', 'grid']

export function hashString(text) {
  let h = 2166136261
  for (let i = 0; i < text.length; i++) {
    h ^= text.charCodeAt(i)
    h = Math.imul(h, 16777619)
  }
  return h >>> 0
}

// 시드 기반 난수 (mulberry32)
export function seededRandom(seed) {
  let a = seed
  return () => {
    a |= 0
    a = (a + 0x6d2b79f5) | 0
    let t = Math.imul(a ^ (a >>> 15), 1 | a)
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296
  }
}

export function isNegation(text) {
  return /안\s?[가-힣]*기|금지|없이|없는|불가|NEVER|^NO\b/i.test(text)
}

export function pickMotif(text, category) {
  const found = MOTIFS.find(([re]) => re.test(text))
  if (found) return found[1]
  if (category && CATEGORY_MOTIFS[category]) return CATEGORY_MOTIFS[category]
  return FALLBACK_MOTIFS[hashString(text) % FALLBACK_MOTIFS.length]
}

export function getRarity(score) {
  if (score >= 90) return { key: 'legend', label: 'LEGEND' }
  if (score >= 85) return { key: 'rare', label: 'RARE' }
  return { key: 'normal', label: 'NORMAL' }
}

export function buildClaimArt(text, category, side) {
  const seed = hashString(`${text}|${category || ''}`)
  const rand = seededRandom(seed)
  let palette = PALETTES[seed % PALETTES.length]
  // 배틀 화면에서는 진영 색을 우선합니다.
  if (side === 'A') palette = PALETTES.find((p) => p.name === 'tide')
  if (side === 'B') palette = PALETTES.find((p) => p.name === 'clay')

  return {
    seed,
    palette,
    pattern: PATTERNS[Math.floor(rand() * PATTERNS.length)],
    motif: pickMotif(text, category),
    negated: isNegation(text),
    angle: Math.round(rand() * 360),
    tilt: Math.round((rand() - 0.5) * 16),
    sparkles: Array.from({ length: 5 }, () => ({
      x: 20 + rand() * 260,
      y: 20 + rand() * 260,
      r: 3 + rand() * 6,
    })),
  }
}
