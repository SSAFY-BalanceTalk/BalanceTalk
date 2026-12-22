import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { judgePractice, judgmentError, summarizePractice } from '../api/judgment.js'
import { useAuthStore } from './auth.js'
import { useCardStore } from './cards.js'
import { useLobbyStore } from './lobby.js'
import { useUiStore } from './ui.js'

// 연습은 혼자 A·B를 모두 쓰므로 시간을 넉넉하게 줍니다.
const PRACTICE_PHASES = { step1: 180, step2: 300, step3: 180 }

// 주제 공개 연출 시간. 서버가 1단계 종료 시각을 이만큼 늦춰 주므로 GameServiceImpl의 REVEAL_SECONDS와 같아야 합니다.
const REVEAL_MS = 4000

const emptySides = () => ({ sideA: '', sideB: '' })

export const useBattleStore = defineStore('battle', () => {
  const ui = useUiStore()
  const auth = useAuthStore()
  const lobby = useLobbyStore()
  const cards = useCardStore()

  // 연습 중이면 가짜 방, 아니면 실제로 들어간 방
  const practiceRoom = ref(null)
  const isPractice = computed(() => !!practiceRoom.value)
  const currentRoom = computed(() => practiceRoom.value ?? lobby.active)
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

  const mySide = ref('A') // 지금 글을 쓰는 쪽. 연습에서는 직접 바꿀 수 있습니다.
  const sideKey = computed(() => `side${mySide.value}`)
  const openingArguments = ref(emptySides())
  const closingArguments = ref(emptySides())
  const hasSubmittedOpening = computed(() => !!openingArguments.value[sideKey.value])
  const hasSubmittedClosing = computed(() => !!closingArguments.value[sideKey.value])
  const chatInput = ref('')
  const chatMessages = ref([]) // { id, side, text, time }

  // AI 요청 상태: idle(요청 전) → loading(기다리는 중) → done(완료) | error(실패)
  const aiMidSummary = ref(null)
  const summaryStatus = ref('idle')
  const judgeStatus = ref('idle')
  const judgeResult = ref(null)
  const judgeErrorMessage = ref('')
  const isJudgeModalOpen = ref(false)

  // 요청을 보낸 뒤 토론을 나가거나 내용이 바뀌면 번호가 달라져서, 늦게 온 응답을 버릴 수 있습니다.
  let summaryRequestNo = 0
  let judgeRequestNo = 0
  let summarizedCount = -1 // 몇 개의 채팅으로 요약했는지. 채팅이 늘면 다시 요약합니다.

  const formattedTimer = computed(() => {
    const m = String(Math.floor(timeLeft.value / 60)).padStart(2, '0')
    const s = String(timeLeft.value % 60).padStart(2, '0')
    return `${m}:${s}`
  })

  const phaseGuideText = computed(() => {
    const d = phaseDurations.value
    if (currentPhase.value === 4) return '판정 대기 중'
    if (currentPhase.value === 1) return `📌 1단계 (${d.step1}초) · 핵심 근거 1회 작성`
    if (currentPhase.value === 2) return `🔥 2단계 (${d.step2}초) · 자유 반박 배틀`
    return `🏁 3단계 (${d.step3}초) · 최후 변론 1회 작성`
  })

  const isInputLocked = computed(() =>
    (currentPhase.value === 1 && hasSubmittedOpening.value) ||
    (currentPhase.value === 3 && hasSubmittedClosing.value))

  const inputMaxLength = computed(() => (currentPhase.value === 2 ? 300 : 500))

  const phaseInputPlaceholder = computed(() => {
    const who = isPractice.value ? `${mySide.value}측 ` : ''
    if (currentPhase.value === 1) return hasSubmittedOpening.value ? `${who}핵심 근거 등록 완료` : `${who}핵심 근거 입력 (1회)...`
    if (currentPhase.value === 3) return hasSubmittedClosing.value ? `${who}최후 변론 등록 완료` : `${who}최후 변론 입력 (1회)...`
    return `${who}메시지 입력...`
  })

  const submitButtonLabel = computed(() => {
    if (currentPhase.value === 2) return '전송'
    return isInputLocked.value ? '완료' : '등록'
  })

  const hasAnyStatement = computed(() =>
    chatMessages.value.length > 0 ||
    [openingArguments.value, closingArguments.value].some(a => a.sideA || a.sideB))

  // AI에 보낼 토론 내용. 쓰지 않은 변론은 null로 보내면 서버가 (미제출)로 처리합니다.
  const debateBody = () => ({
    topicId: battleTopic.value.id,
    openingA: openingArguments.value.sideA || null,
    openingB: openingArguments.value.sideB || null,
    closingA: closingArguments.value.sideA || null,
    closingB: closingArguments.value.sideB || null,
    messages: chatMessages.value.map(m => ({ messageId: m.id, side: m.side, content: m.text })),
  })

  // 2단계가 끝나면 자유토론을 요약합니다. 기다리는 동안에도 3단계는 그대로 진행됩니다.
  const requestSummary = async () => {
    if (!isPractice.value) return // 실제 경기의 요약은 서버가 만들어 보내 줍니다
    const count = chatMessages.value.length
    if (count === summarizedCount && summaryStatus.value !== 'error') return
    summarizedCount = count
    const requestNo = ++summaryRequestNo
    summaryStatus.value = 'loading'
    try {
      const { summaryA, summaryB } = await summarizePractice(debateBody())
      if (requestNo !== summaryRequestNo) return
      aiMidSummary.value = { sideASummary: summaryA, sideBSummary: summaryB }
      summaryStatus.value = 'done'
    } catch (error) {
      if (requestNo !== summaryRequestNo) return
      console.error('AI 요약에 실패했습니다.', error)
      summaryStatus.value = 'error'
    }
  }

  const requestJudgment = async () => {
    if (!isPractice.value || judgeStatus.value === 'loading') return // 실제 경기의 판정은 서버가 시작합니다
    const requestNo = ++judgeRequestNo
    judgeStatus.value = 'loading'
    judgeResult.value = null
    try {
      const result = await judgePractice(debateBody())
      if (requestNo !== judgeRequestNo) return
      judgeResult.value = result
      judgeStatus.value = 'done'
    } catch (error) {
      if (requestNo !== judgeRequestNo) return
      console.error('AI 판정에 실패했습니다.', error)
      judgeErrorMessage.value = judgmentError(error)
      judgeStatus.value = 'error'
    }
  }

  const setPhase = (phase) => {
    const d = phaseDurations.value
    currentPhase.value = phase
    if (phase === 1) {
      phaseTimeLeft.value = d.step1
      timeLeft.value = d.total
    } else if (phase === 2) {
      phaseTimeLeft.value = d.step2
      timeLeft.value = d.step2 + d.step3
    } else {
      phaseTimeLeft.value = d.step3
      timeLeft.value = d.step3
      requestSummary()
    }
  }

  const stop = () => {
    clearInterval(timer)
    clearTimeout(revealTimer)
    timer = null
    revealTimer = null
  }

  const tick = () => {
    if (timeLeft.value > 0) timeLeft.value--
    if (phaseTimeLeft.value > 0) phaseTimeLeft.value--
    if (phaseTimeLeft.value > 0) return
    if (currentPhase.value === 1) {
      setPhase(2)
      ui.showToast('📌 2단계 시작! 핵심 근거가 공개되었습니다.')
    } else if (currentPhase.value === 2) {
      setPhase(3)
      ui.showToast('🤖 3단계 시작! AI가 자유토론을 요약하고 있어요.')
    } else {
      finishBattleAndJudge()
    }
  }

  const start = () => {
    stop()
    timer = setInterval(tick, 1000)
  }

  const reset = () => {
    stop()
    summaryRequestNo++
    judgeRequestNo++
    summarizedCount = -1
    mySide.value = 'A'
    openingArguments.value = emptySides()
    closingArguments.value = emptySides()
    chatInput.value = ''
    chatMessages.value = []
    aiMidSummary.value = null
    summaryStatus.value = 'idle'
    judgeStatus.value = 'idle'
    judgeResult.value = null
    isJudgeModalOpen.value = false
  }

  // 연습 시작: 무작위 주제로 혼자 A·B를 모두 써 보고 AI 판정을 받습니다.
  const startPractice = () => {
    const all = Object.entries(lobby.topics).flatMap(([category, list]) => list.map(topic => ({ category, topic })))
    if (!all.length) return false
    const others = all.filter(({ topic }) => topic.id !== battleTopic.value.id)
    const pool = others.length ? others : all
    const { category, topic } = pool[Math.floor(Math.random() * pool.length)]
    reset()
    practiceRoom.value = { id: '연습', title: topic.question, category, phaseConfig: PRACTICE_PHASES }
    battleTopic.value = topic
    stage.value = 'playing'
    setPhase(1)
    start()
    return true
  }

  const endPractice = () => {
    reset()
    practiceRoom.value = null
    stage.value = 'waiting'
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
    const { summary, result } = game.review ?? {}
    if (summary) {
      aiMidSummary.value = { sideASummary: summary.summaryA, sideBSummary: summary.summaryB }
      summaryStatus.value = 'done'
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
    // 서버 시각과 종료 시각의 차이로 표시만 갱신한다. 연습용 자동 전환은 실행하지 않는다.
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

  const sendChatMessage = () => {
    if (!isPractice.value) return
    const text = chatInput.value.trim()
    if (!text || isInputLocked.value) return

    if (currentPhase.value === 1) {
      openingArguments.value[sideKey.value] = text
      ui.showToast('핵심 근거 등록 완료')
    } else if (currentPhase.value === 3) {
      closingArguments.value[sideKey.value] = text
      ui.showToast('최후 변론 등록 완료')
    } else {
      chatMessages.value.push({ id: chatMessages.value.length + 1, side: mySide.value, text, time: '방금 전' })
    }
    chatInput.value = ''
  }

  const finishBattleAndJudge = () => {
    if (!hasAnyStatement.value) {
      stop()
      ui.showToast('작성한 내용이 없어서 판정할 수 없어요.')
      return
    }
    stop()
    isJudgeModalOpen.value = true
    requestJudgment()
  }

  const closeJudgeModal = () => {
    isJudgeModalOpen.value = false
    // 실제 경기라면 서버가 만든 승리 카드를 도감에 반영합니다.
    if (!isPractice.value && auth.isLoggedIn) cards.loadMyCards()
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
    currentRoom, isPractice, battleTopic, topicImages, phaseDurations, currentPhase, phaseTimeLeft, timeLeft,
    mySide, hasSubmittedOpening, hasSubmittedClosing, openingArguments, closingArguments,
    aiMidSummary, summaryStatus, judgeStatus, judgeResult, judgeErrorMessage,
    chatInput, chatMessages, isJudgeModalOpen,
    stage, revealElapsed, opponentJoined, opponentReady, meReady, isHost,
    opponentName, formattedTimer, phaseGuideText, isInputLocked, inputMaxLength, phaseInputPlaceholder, submitButtonLabel,
    syncGame, toggleReady, stop, setPhase, sendChatMessage, finishBattleAndJudge, closeJudgeModal,
    requestSummary, requestJudgment, startPractice, endPractice, findStatement,
  }
})
