// AI 심판은 닉네임을 모른 채 채점하고 두 참가자를 "A 님", "B 님"으로 적습니다. 화면에 보일 때만 닉네임으로 바꿉니다.
// 지침을 어기고 "A는", "B측이"처럼 적은 글도 바꾸되, "B급"이나 "비타민 B" 같은 다른 말은 건드리지 않습니다.
const PARTICLE_AFTER_NIM = { 는: '은', 가: '이', 를: '을', 와: '과', 로: '으로', 와는: '과는', 와의: '과의', 와도: '과도' }
const PARTICLES = '에게서|에게는|에게|보다는|보다|처럼|까지|와는|와의|와도|는|은|가|이|를|을|와|과|로|의|도|만'
const PLAYER = new RegExp(
  `(?:참가자\\s*)?(?<![A-Za-z0-9])([AB])(?:\\s*(?:님|측(?![면정]))|(?:\\s*참가자)?(${PARTICLES})(?![가-힣]))`, 'g')

export const withNicknames = (text, names) =>
  (text ?? '').replace(PLAYER, (_, side, particle = '') =>
    `${names[side]} 님${PARTICLE_AFTER_NIM[particle] ?? particle}`)
