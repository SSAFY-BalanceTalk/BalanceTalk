import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { useAuthStore } from './auth.js'
import { useCardStore } from './cards.js'
import { useLobbyStore } from './lobby.js'
import { useUiStore } from './ui.js'

// 주제 공개 연출 시간. 서버가 1단계 종료 시각을 이만큼 늦춰 주므로 GameServiceImpl의 REVEAL_SECONDS와 같아야 합니다.
const REVEAL_MS = 4000

const emptySides = () => ({ sideA: '', sideB: '' })

export const useBattleStore = defineStore('battle', () => {
  const ui = useUiStore()
  const auth = useAuthStore()
  const lobby = useLobbyStore()
  const cards = useCardStore()

  const currentRoom = computed(() => lobby.active)
  const battleTopic = ref({ id: '', sideA: '', sideB: '' })
  // 입장별 카드 이미지. 미리 받아 둔 주제 목록에서 찾고, 없으면 ClaimArt가 자동 그림을 보여 줍니다.
  const topicImages = computed(() => {
    const topic = Object.values(lobby.topics).flat().find(t => t.id === battleTopic.value.id)
    return { A: topic?.sideAImageUrl, B: topic?.sideBImageUrl }
  })
  const phaseDurations = computed(() => {
    const cfg = currentRoom.value?.phaseConfig ?? { step1: 60, step2: 180, step3: 60 }
    return { ...cfg, total: cfg.step1 + cfg.step2 + cfg.step3 }
  })
  const currentPhase = ref(1)
  const phaseTimeLeft = ref(20)
  const timeLeft = ref(170)
  let timer = null
  let revealTimer = null
  const revealElapsed = ref(0) // 연출이 시작된 뒤 지난 시간(ms). 새로고침하면 이 지점부터 이어서 보여 줍니다.

  // 준비 화면 상태: waiting(대기) → reveal(주제 공개 연출) → playing(배틀)
  const stage = ref('waiting')
  const me = computed(() => currentRoom.value?.members?.find(m => m.userId === auth.currentUser.id))
  const opponent = computed(() => me.value && currentRoom.value?.members.find(m => m.userId !== auth.currentUser.id))
  const opponentJoined = computed(() => !!opponent.value)
  const opponentReady = computed(() => !!opponent.value?.ready)
  const meReady = computed(() => !!me.value?.ready)
  const opponentName = computed(() => opponent.value?.nickname ?? '')
  const isHost = computed(() => !!me.value?.host)

  const mySide = ref('A')
  const opponentSide = computed(() => mySide.value === 'A' ? 'B' : 'A')
  // 경기 상대의 닉네임. 결과를 보는 동안 상대가 나가거나 다른 사람이 들어와도 바뀌지 않게 경기 중에 적어 둡니다.
  const rivalName = ref('')
  // 입장별 닉네임. 닉네임은 중복될 수 있어서 둘이 같으면 (나)·(상대)를 붙입니다.
  const playerNames = computed(() => {
    const mine = auth.currentUser.nickname
    const rival = rivalName.value || '상대'
    const same = mine === rival
    return {
      [mySide.value]: same ? `${mine}(나)` : mine,
      [opponentSide.value]: same ? `${rival}(상대)` : rival,
    }
  })
  const openingArguments = ref(emptySides())
  const closingArguments = ref(emptySides())
  const chatInput = ref('')
  const chatMessages = ref([]) // { id, side, text, time }

  const aiMidSummary = ref(null) // 서버가 만든 자유토론 요약
  // 판정 상태: idle(판정 전) → loading(기다리는 중) → done(완료) | error(실패)
  const judgeStatus = ref('idle')
  const judgeResult = ref(null)
  const judgeErrorMessage = ref('')
  const isJudgeModalOpen = ref(false)

  const formattedTimer = computed(() => {
    const m = String(Math.floor(timeLeft.value / 60)).padStart(2, '0')
    const s = String(timeLeft.value % 60).padStart(2, '0')
    return `${m}:${s}`
  })

  const phaseGuideText = computed(() => {
    if (currentPhase.value === 1) return '1단계 · 핵심 근거 1회 작성'
    if (currentPhase.value === 2) return '2단계 · 자유 반박 배틀'
    return '자유토론 기록 · 읽기 전용'
  })

  const phaseInputPlaceholder = computed(() => {
    if (currentPhase.value === 1) return '나의 입장을 뒷받침할 핵심 근거를 작성하세요.'
    if (currentPhase.value === 3) return '나의 입장을 최종적으로 정리하세요.'
    return '상대방의 주장에 반박해 보세요.'
  })

  const stop = () => {
    clearInterval(timer)
    clearTimeout(revealTimer)
    timer = null
    revealTimer = null
  }

  const reset = () => {
    stop()
    mySide.value = 'A'
    openingArguments.value = emptySides()
    closingArguments.value = emptySides()
    chatInput.value = ''
    chatMessages.value = []
    aiMidSummary.value = null
    judgeStatus.value = 'idle'
    judgeResult.value = null
    isJudgeModalOpen.value = false
  }

  const syncGame = game => {
    if (!game) {
      if (stage.value !== 'waiting') {
        stage.value = 'waiting'
        ui.showToast('상대방이 나가서 경기가 무효 처리됐어요.')
      }
      reset()
      return
    }
    if (stage.value === 'waiting') reset()
    if (battleTopic.value.stage !== game.stage || game.myArgument || game.status !== 'PLAYING') {
      chatInput.value = ''
    }
    openingArguments.value = { sideA: game.openingA, sideB: game.openingB }
    closingArguments.value = { sideA: game.closingA, sideB: game.closingB }
    // 경기가 끝나면 바로 대기방으로 돌아가고, 결과 창은 그 위에 띄웁니다.
    const finished = ['FINISHED', 'JUDGMENT_FAILED'].includes(game.status)
    battleTopic.value = { ...game, id: game.topicId }
    mySide.value = game.mySide
    if (!finished) rivalName.value = opponentName.value || rivalName.value
    const { summary, result } = game.review ?? {}
    if (summary) {
      aiMidSummary.value = { sideASummary: summary.summaryA, sideBSummary: summary.summaryB }
    }
    if (game.status !== 'PLAYING') {
      isJudgeModalOpen.value = true
      if (game.status === 'JUDGMENT_FAILED') {
        judgeStatus.value = 'error'
        judgeErrorMessage.value = '판정에 실패해 승자와 카드가 결정되지 않았어요.'
      } else if (result) {
        judgeResult.value = result
        judgeStatus.value = 'done'
      } else {
        judgeStatus.value = 'loading'
      }
    }
    currentPhase.value = game.status !== 'PLAYING' ? 4 : ['OPENING', 'FREE_DEBATE', 'CLOSING'].indexOf(game.stage) + 1
    if (finished) {
      stage.value = 'waiting'
      return stop()
    }
    // 서버 시각과 종료 시각의 차이로 표시만 갱신한다.
    const end = Date.now() + Date.parse(game.endsAt) - Date.parse(game.serverTime)
    // 1단계의 남은 시간이 설정값보다 길면 그 초과분이 주제 공개 연출 시간이다.
    const isOpening = game.status === 'PLAYING' && game.stage === 'OPENING'
    const revealEnd = isOpening ? end - phaseDurations.value.step1 * 1000 : 0
    const update = () => {
      const now = Date.now()
      const revealLeft = revealEnd - now
      if (revealLeft > 0) {
        revealElapsed.value = Math.max(0, REVEAL_MS - revealLeft)
        stage.value = 'reveal'
        clearTimeout(revealTimer)
        revealTimer = setTimeout(update, revealLeft)
      } else {
        stage.value = 'playing'
      }
      phaseTimeLeft.value = Math.max(0, Math.ceil((end - Math.max(now, revealEnd)) / 1000))
      timeLeft.value = phaseTimeLeft.value
        + (currentPhase.value < 2 ? phaseDurations.value.step2 : 0)
        + (currentPhase.value < 3 ? phaseDurations.value.step3 : 0)
      if (!phaseTimeLeft.value) stop()
    }
    stop()
    timer = setInterval(update, 1000)
    update()
  }

  const toggleReady = () => lobby.ready(!meReady.value)

  const closeJudgeModal = () => {
    isJudgeModalOpen.value = false
    // 서버가 만든 승리 카드를 도감에 반영합니다.
    if (auth.isLoggedIn) cards.loadMyCards()
  }

  // 메시지 ID('3', 'A-OPENING')로 발언 내용을 찾습니다. 판정 결과의 결정적 발언을 보여 줄 때 씁니다.
  const findStatement = (messageId) => {
    const argument = /^([AB])-(OPENING|CLOSING)$/.exec(messageId ?? '')
    if (argument) {
      const source = argument[2] === 'OPENING' ? openingArguments : closingArguments
      return source.value[`side${argument[1]}`]
    }
    return chatMessages.value.find(m => String(m.id) === messageId)?.text ?? ''
  }

  return {
    currentRoom, battleTopic, topicImages, phaseDurations, currentPhase, phaseTimeLeft, timeLeft,
    mySide, opponentSide, playerNames, openingArguments, closingArguments,
    aiMidSummary, judgeStatus, judgeResult, judgeErrorMessage,
    chatInput, chatMessages, isJudgeModalOpen,
    stage, revealElapsed, opponentJoined, opponentReady, meReady, isHost,
    opponentName, formattedTimer, phaseGuideText, phaseInputPlaceholder,
    syncGame, toggleReady, stop, closeJudgeModal, findStatement,
  }
})
