import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { useAuthStore } from './auth.js'
import { useCardStore } from './cards.js'
import { useLobbyStore } from './lobby.js'
import { useUiStore } from './ui.js'

// 상대·AI 응답은 아직 목업입니다. 백엔드가 붙으면 이 문장들이 서버 응답으로 바뀝니다.
const MOCK = {
  opponentOpening: '현실적으로 지속할 수 있는지와 주변 사람에게 미치는 영향을 따지면 제 입장이 더 합리적입니다.',
  myOpeningFallback: '장기적으로 감당할 수 있는 쪽이 어디인지 따져 보면 제 선택이 더 현실적입니다.',
  myClosingFallback: '일관된 근거와 구체적인 사례로 보여드렸듯, 제 선택이 더 합리적입니다.',
  opponentReply: '그건 단기적인 시각입니다. 오래 쌓이는 부담까지 생각하면 제 주장이 더 설득력 있습니다.',
  summaryA: '현실적인 제약을 구체적인 사례로 들며 실용적인 우위를 논리적으로 보여 줌.',
  summaryB: '단기적인 불편보다 장기적인 삶의 질이라는 가치를 일관되게 강조함.',
}

const today = () => {
  const d = new Date()
  return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`
}

export const useBattleStore = defineStore('battle', () => {
  const ui = useUiStore()
  const auth = useAuthStore()
  const lobby = useLobbyStore()
  const cards = useCardStore()

  const currentRoom = ref(null)
  const battleTopic = ref({ id: '', sideA: '', sideB: '' })
  const phaseDurations = ref({ total: 170, step1: 20, step2: 120, step3: 30 })
  const currentPhase = ref(1)
  const phaseTimeLeft = ref(20)
  const timeLeft = ref(170)
  let timer = null
  let replyTimer = null
  let mockTimers = []

  // 준비 화면 상태: waiting(대기) → reveal(주제 공개 연출) → playing(배틀)
  const stage = ref('waiting')
  const opponentJoined = ref(false)
  const opponentReady = ref(false)
  const meReady = ref(false)

  const hasSubmittedOpening = ref(false)
  const hasSubmittedClosing = ref(false)
  const openingArguments = ref({ sideA: '', sideB: '' })
  const closingArguments = ref({ sideA: '', sideB: '' })
  const aiMidSummary = ref(null)
  const chatInput = ref('')
  const chatMessages = ref([])
  const isJudgeModalOpen = ref(false)
  const isJudging = ref(false)

  // 내가 만든 방이면 방장이 나이므로, 상대는 아직 이름을 모르는 도전자입니다.
  const opponentName = computed(() => {
    const room = currentRoom.value
    if (!room) return ''
    return room.createdByMe || room.host === auth.currentUser.nickname ? '익명의 도전자' : room.host
  })

  const isHost = computed(() => !!currentRoom.value && (currentRoom.value.createdByMe || currentRoom.value.host === auth.currentUser.nickname))
  const canStart = computed(() => isHost.value && opponentJoined.value && opponentReady.value && stage.value === 'waiting')

  const formattedTimer = computed(() => {
    const m = String(Math.floor(timeLeft.value / 60)).padStart(2, '0')
    const s = String(timeLeft.value % 60).padStart(2, '0')
    return `${m}:${s}`
  })

  const phaseGuideText = computed(() => {
    const d = phaseDurations.value
    if (currentPhase.value === 1) return `📌 1단계 (${d.step1}초) · 핵심 근거 1회 작성`
    if (currentPhase.value === 2) return `🔥 2단계 (${d.step2}초) · 자유 반박 배틀`
    return `🏁 3단계 (${d.step3}초) · 최후 변론 1회 작성`
  })

  const isInputLocked = computed(() =>
    (currentPhase.value === 1 && hasSubmittedOpening.value) ||
    (currentPhase.value === 3 && hasSubmittedClosing.value))

  const phaseInputPlaceholder = computed(() => {
    if (currentPhase.value === 1) return hasSubmittedOpening.value ? '핵심 근거 등록 완료' : '핵심 근거 입력 (1회)...'
    if (currentPhase.value === 3) return hasSubmittedClosing.value ? '최후 변론 등록 완료' : '최후 변론 입력 (1회)...'
    return '메시지 입력...'
  })

  const submitButtonLabel = computed(() => {
    if (currentPhase.value === 2) return '전송'
    return isInputLocked.value ? '완료' : '등록'
  })

  const ensureOpening = () => {
    if (!openingArguments.value.sideA) {
      openingArguments.value.sideA = MOCK.myOpeningFallback
      hasSubmittedOpening.value = true
    }
  }

  const ensureMidSummary = () => {
    if (!aiMidSummary.value) aiMidSummary.value = { sideASummary: MOCK.summaryA, sideBSummary: MOCK.summaryB }
  }

  const setPhase = (phase) => {
    const d = phaseDurations.value
    currentPhase.value = phase
    if (phase === 1) {
      phaseTimeLeft.value = d.step1
      timeLeft.value = d.total
    } else if (phase === 2) {
      ensureOpening()
      phaseTimeLeft.value = d.step2
      timeLeft.value = d.step2 + d.step3
    } else {
      ensureOpening()
      ensureMidSummary()
      phaseTimeLeft.value = d.step3
      timeLeft.value = d.step3
    }
  }

  const later = (fn, ms) => { mockTimers.push(setTimeout(fn, ms)) }

  const stop = () => {
    clearInterval(timer)
    clearTimeout(replyTimer)
    mockTimers.forEach(clearTimeout)
    mockTimers = []
    timer = null
  }

  const tick = () => {
    if (timeLeft.value <= 0) return finishBattleAndJudge()
    timeLeft.value--
    if (phaseTimeLeft.value > 0) phaseTimeLeft.value--
    if (phaseTimeLeft.value > 0) return
    if (currentPhase.value === 1) {
      setPhase(2)
      ui.showToast('📌 2단계 시작! 핵심 근거가 공개되었습니다.')
    } else if (currentPhase.value === 2) {
      setPhase(3)
      ui.showToast('🤖 3단계 시작! AI 요약이 추가되었습니다.')
    } else {
      finishBattleAndJudge()
    }
  }

  const start = (room) => {
    stop()
    const cfg = room.phaseConfig || { step1: 20, step2: 120, step3: 30 }
    currentRoom.value = room
    phaseDurations.value = { total: cfg.step1 + cfg.step2 + cfg.step3, ...cfg }
    const topic = lobby.resolveRoomTopic(room)
    battleTopic.value = { id: topic.id, sideA: topic.sideA, sideB: topic.sideB }
    hasSubmittedOpening.value = false
    hasSubmittedClosing.value = false
    openingArguments.value = { sideA: '', sideB: MOCK.opponentOpening }
    closingArguments.value = { sideA: '', sideB: '' }
    aiMidSummary.value = null
    chatInput.value = ''
    chatMessages.value = [{ id: 1, sender: 'opponent', text: '반갑습니다! 1단계 핵심 근거부터 작성하죠.', time: '방금 전' }]
    isJudgeModalOpen.value = false
    isJudging.value = false
    setPhase(1)

    // 준비 화면부터 시작합니다. (상대 입장·준비는 목업으로 흉내 냅니다)
    stage.value = 'waiting'
    meReady.value = false
    if (isHost.value) {
      opponentJoined.value = false
      opponentReady.value = false
      later(() => { opponentJoined.value = true }, 1800)
      later(() => { opponentReady.value = true }, 3200)
    } else {
      opponentJoined.value = true
      opponentReady.value = true
    }
  }

  // 시작: 주제 카드를 뒤집어 공개한 뒤 1단계를 시작합니다.
  const beginGame = () => {
    if (stage.value !== 'waiting') return
    stage.value = 'reveal'
    later(() => {
      stage.value = 'playing'
      setPhase(1)
      timer = setInterval(tick, 1000)
    }, 2600)
  }

  // 방장이 아닐 때: 준비 완료를 누르면 방장이 시작합니다.
  const toggleReady = () => {
    meReady.value = !meReady.value
    if (meReady.value && !isHost.value) later(() => { if (meReady.value) beginGame() }, 1500)
  }

  const leave = () => {
    stop()
    currentRoom.value = null
  }

  const sendChatMessage = () => {
    const text = chatInput.value.trim()
    if (!text || isInputLocked.value) return

    if (currentPhase.value === 1) {
      openingArguments.value.sideA = text
      hasSubmittedOpening.value = true
      chatInput.value = ''
      ui.showToast('핵심 근거 등록 완료')
      return
    }

    if (currentPhase.value === 3) {
      closingArguments.value.sideA = text
      hasSubmittedClosing.value = true
      chatMessages.value.push({ id: Date.now(), sender: 'me', text: `[최후 변론] ${text}`, time: '방금 전' })
      chatInput.value = ''
      ui.showToast('최후 변론 등록 완료')
      return
    }

    chatMessages.value.push({ id: Date.now(), sender: 'me', text, time: '방금 전' })
    chatInput.value = ''
    clearTimeout(replyTimer)
    replyTimer = setTimeout(() => {
      if (!currentRoom.value || isJudgeModalOpen.value) return
      chatMessages.value.push({ id: Date.now() + 1, sender: 'opponent', text: MOCK.opponentReply, time: '방금 전' })
    }, 1200)
  }

  const finishBattleAndJudge = () => {
    stop()
    ensureOpening()
    ensureMidSummary()
    if (!closingArguments.value.sideA) closingArguments.value.sideA = MOCK.myClosingFallback
    isJudgeModalOpen.value = true
    isJudging.value = true
    setTimeout(() => { isJudging.value = false }, 1600)
  }

  // 판정 모달을 닫을 때: 로그인했다면 승리 카드를 도감에 넣습니다.
  const collectRewardAndClose = () => {
    if (auth.isLoggedIn) {
      cards.addCard({
        category: currentRoom.value?.category || 'spicy',
        claim: battleTopic.value.sideA,
        opponentClaim: battleTopic.value.sideB,
        score: 88,
        acquiredAt: today(),
        step1Argument: openingArguments.value.sideA,
        step2AiSummary: aiMidSummary.value?.sideASummary || '핵심 반박 포인트를 논리적으로 전개함.',
        step3Closing: closingArguments.value.sideA,
      })
      ui.showToast('🎉 승리 카드가 도감에 추가되었습니다!')
    } else {
      ui.showToast('로그인 시 승리 카드를 수집할 수 있습니다.')
    }
    isJudgeModalOpen.value = false
  }

  return {
    currentRoom, battleTopic, phaseDurations, currentPhase, phaseTimeLeft, timeLeft,
    hasSubmittedOpening, hasSubmittedClosing, openingArguments, closingArguments, aiMidSummary,
    chatInput, chatMessages, isJudgeModalOpen, isJudging,
    stage, opponentJoined, opponentReady, meReady, isHost, canStart,
    opponentName, formattedTimer, phaseGuideText, isInputLocked, phaseInputPlaceholder, submitButtonLabel,
    start, beginGame, toggleReady, leave, stop, setPhase, sendChatMessage, finishBattleAndJudge, collectRewardAndClose,
  }
})
