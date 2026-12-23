<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import ClaimArt from './ClaimArt.vue'
import TrophyDoodle from './decor/TrophyDoodle.vue'
import { useBattleStore } from '../stores/battle.js'
import { useLobbyStore } from '../stores/lobby.js'
import { withNicknames } from '../utils/playerName.js'

const router = useRouter()
const battle = useBattleStore()
const lobby = useLobbyStore()
const {
  battleTopic, topicImages, currentRoom, mySide, opponentSide, playerNames, isJudgeModalOpen, judgeStatus, judgeResult, judgeErrorMessage,
} = storeToRefs(battle)

const goLobby = () => router.push({ name: 'lobby' })

// 방은 이미 대기 상태라서 결과 창만 닫으면 대기방에서 다시 준비할 수 있습니다.
const continueInRoom = () => {
  battle.closeJudgeModal()
  lobby.closeResult()
}

// 기다리는 동안 몇 초가 지났는지와 안내 문구를 보여 줍니다. 실제 AI 진행 상황은 알 수 없습니다.
const waitedSeconds = ref(0)
let waitTimer = null
const stopWaiting = () => clearInterval(waitTimer)
watch(judgeStatus, (status) => {
  stopWaiting()
  if (status !== 'loading') return
  waitedSeconds.value = 0
  waitTimer = setInterval(() => { waitedSeconds.value++ }, 1000)
}, { immediate: true })
onBeforeUnmount(stopWaiting)

const waitingText = computed(() => {
  if (waitedSeconds.value < 5) return '토론 내용을 읽고 있어요'
  if (waitedSeconds.value < 12) return '양측의 근거와 반박을 비교하고 있어요'
  if (waitedSeconds.value < 30) return '항목별 점수를 매기고 있어요'
  return '조금 오래 걸리고 있어요. 잠시만 더 기다려 주세요'
})

const isWinner = computed(() => judgeResult.value?.winnerSide === mySide.value)
const winnerClaim = computed(() => battleTopic.value[`side${judgeResult.value?.winnerSide}`] ?? '')
const scoreGap = computed(() => Math.abs((judgeResult.value?.scoreA ?? 0) - (judgeResult.value?.scoreB ?? 0)))

// 배점은 백엔드 ScoreCriterion과 같아야 합니다.
const METRICS = [
  { key: 'logic', label: '논리성', max: 20 },
  { key: 'evidence', label: '근거', max: 15 },
  { key: 'rebuttal', label: '반박', max: 20 },
  { key: 'defense', label: '방어', max: 15 },
  { key: 'consistency', label: '일관성', max: 10 },
  { key: 'persuasion', label: '설득력', max: 10 },
  { key: 'creativity', label: '창의성', max: 5 },
  { key: 'attitude', label: '태도', max: 5 },
]
// A/B 배정과 관계없이 상대는 왼쪽, 나는 오른쪽에 둡니다.
const named = (text) => withNicknames(text, playerNames.value)
const players = computed(() => [
  { side: opponentSide.value, mine: false },
  { side: mySide.value, mine: true },
].map(p => ({
  ...p,
  name: playerNames.value[p.side],
  claim: battleTopic.value[`side${p.side}`],
  score: judgeResult.value[`score${p.side}`],
  data: judgeResult.value[`player${p.side}`],
  box: p.mine ? 'border-tide-800 bg-tide-800 text-white' : 'border-beige-300 bg-beige-100 text-beige-900',
  sub: p.mine ? 'text-tide-100' : 'text-beige-700',
})))
const metrics = computed(() => METRICS.map((m) => {
  const [opponent, mine] = players.value.map(p => p.data.scores[m.key])
  return { ...m, opponent, mine }
}))
const percent = (item, max) => `${((item.score ?? 0) / max) * 100}%`

const keyMoment = computed(() => {
  const key = judgeResult.value?.keyMoment
  const text = key && battle.findStatement(key.messageId)
  return text ? { owner: playerNames.value[key.speaker], text } : null
})
</script>

<template>
<Transition name="modal">
<div v-if="isJudgeModalOpen" class="modal-backdrop">
    <div class="modal-panel max-h-[92vh] max-w-lg overflow-y-auto" role="dialog" aria-modal="true" aria-label="AI 판정">

        <!-- 결과 -->
        <div v-if="judgeStatus === 'done' && judgeResult">
            <div class="note-torn bg-forest-800 px-6 pb-6 pt-7 text-center text-beige-50">
                <span class="badge bg-beige-50/10 text-beige-100 ring-1 ring-inset ring-beige-50/20">🤖 AI 판정 결과</span>
                <TrophyDoodle class="mt-3" />
                <h3 class="mt-1 text-2xl font-black tracking-tight">{{ playerNames[judgeResult.winnerSide] }} 님 승리!</h3>
                <p class="mt-1 text-sm text-beige-200/80">
                    {{ scoreGap ? `${scoreGap}점 차이로 승패가 갈렸어요` : '총점은 같지만 핵심 항목에서 승패가 갈렸어요' }}
                </p>
            </div>

            <div class="space-y-4 p-6">
                <!-- 총점 -->
                <div class="grid grid-cols-[1fr_auto_1fr] items-center gap-3 text-center">
                    <template v-for="p in players" :key="p.side">
                        <span v-if="p.mine" class="note-vs text-xs font-black italic text-beige-600">VS</span>
                        <div :class="p.box" class="min-w-0 rounded-2xl border px-2 py-3">
                            <p class="truncate text-xs font-black">{{ p.name }}</p>
                            <p :class="p.sub" class="truncate text-[11px] font-bold">{{ p.claim }}</p>
                            <p class="text-3xl font-black tabular-nums">{{ p.score }}</p>
                        </div>
                    </template>
                </div>

                <!-- 총평 -->
                <div class="space-y-1 text-sm">
                    <p class="text-xs font-black text-beige-800">📋 AI 총평</p>
                    <p class="leading-relaxed text-beige-700">{{ named(judgeResult.reason) }}</p>
                </div>

                <!-- 결정적 발언 -->
                <div v-if="keyMoment" class="rounded-2xl border border-olive-100 bg-olive-50 p-3.5 text-sm">
                    <p class="text-xs font-black text-olive-700">⚡ 결정적 발언 · {{ keyMoment.owner }}</p>
                    <p class="mt-1 leading-relaxed text-beige-900">"{{ keyMoment.text }}"</p>
                </div>

                <!-- 항목별 점수 -->
                <div class="rounded-2xl border border-beige-200 bg-white/60 p-4">
                    <p class="mb-2 text-xs font-black text-beige-800">항목별 점수 <span class="font-semibold text-beige-500">· 누르면 이유를 볼 수 있어요</span></p>
                    <details v-for="m in metrics" :key="m.key" class="group border-t border-beige-100 first-of-type:border-t-0">
                        <summary class="grid cursor-pointer list-none grid-cols-[2rem_1fr_4.5rem_1fr_2rem] items-center gap-2 py-2 text-xs font-bold [&::-webkit-details-marker]:hidden">
                            <span class="text-right tabular-nums text-beige-700">{{ m.opponent.score ?? '-' }}</span>
                            <span class="flex h-2 justify-end overflow-hidden rounded-full bg-beige-200"><span class="h-full rounded-full bg-beige-500" :style="{ width: percent(m.opponent, m.max) }"></span></span>
                            <span class="text-center text-[11px] text-beige-700">{{ m.label }} <span class="font-semibold text-beige-500">/{{ m.max }}</span></span>
                            <span class="flex h-2 overflow-hidden rounded-full bg-beige-200"><span class="h-full rounded-full bg-tide-800" :style="{ width: percent(m.mine, m.max) }"></span></span>
                            <span class="tabular-nums text-tide-800">{{ m.mine.score ?? '-' }}</span>
                        </summary>
                        <div class="space-y-1 pb-3 text-xs leading-relaxed text-beige-700">
                            <p><b class="text-beige-900">{{ players[0].name }}</b> {{ named(m.opponent.reason) }}</p>
                            <p><b class="text-tide-800">{{ players[1].name }}</b> {{ named(m.mine.reason) }}</p>
                        </div>
                    </details>
                </div>

                <!-- 참가자별 피드백 -->
                <div class="grid gap-3 sm:grid-cols-2">
                    <div v-for="p in players" :key="p.side" :class="p.box" class="space-y-2 rounded-2xl border p-3.5 text-xs leading-relaxed">
                        <p class="font-black">{{ p.name }} 님 피드백</p>
                        <p><b>👍 잘한 점</b><br>{{ named(p.data.strength) }}</p>
                        <p><b>💡 아쉬운 점</b><br>{{ named(p.data.improvement) }}</p>
                    </div>
                </div>

                <!-- 카드 -->
                <div v-if="isWinner" class="flex items-center gap-3.5 rounded-2xl border border-olive-600/30 bg-olive-50 p-3">
                    <div class="h-16 w-[46px] shrink-0 overflow-hidden rounded-md border-[3px] border-[#E3C15A] bg-beige-200 shadow-card"><ClaimArt :text="winnerClaim" :category="currentRoom?.category" :image-url="topicImages[judgeResult.winnerSide]" /></div>
                    <div class="min-w-0 flex-1">
                        <span class="badge mb-1 bg-olive-600 text-white">✨ 승자 카드 획득</span>
                        <p class="truncate text-sm font-extrabold text-beige-900">{{ winnerClaim }}</p>
                    </div>
                </div>

                <div class="flex gap-2">
                    <button :disabled="lobby.busy" @click="goLobby" class="btn btn-lg btn-outline flex-1 rounded-xl">나가기</button>
                    <button :disabled="lobby.busy" @click="continueInRoom" class="btn btn-lg btn-primary flex-[2] rounded-xl">계속하기</button>
                </div>
            </div>
        </div>

        <!-- 실패 -->
        <div v-else-if="judgeStatus === 'error'" class="px-6 py-12 text-center" role="alert">
            <p class="text-4xl">😵</p>
            <h3 class="mt-3 text-lg font-black text-beige-900">판정하지 못했어요</h3>
            <p class="mt-1 text-sm text-beige-600">{{ judgeErrorMessage }}</p>
            <div class="mt-6 flex gap-2">
                <button @click="goLobby" class="btn btn-lg btn-outline flex-1 rounded-xl">나가기</button>
                <button :disabled="lobby.busy" @click="continueInRoom" class="btn btn-lg btn-primary flex-[2] rounded-xl">계속하기</button>
            </div>
        </div>

        <!-- 판정 중 -->
        <div v-else class="px-6 py-16 text-center">
            <div class="relative mx-auto h-14 w-14">
                <div class="absolute inset-0 rounded-full border-4 border-beige-200"></div>
                <div class="absolute inset-0 animate-spin rounded-full border-4 border-olive-600 border-t-transparent"></div>
                <span class="absolute inset-0 flex items-center justify-center text-lg">🤖</span>
            </div>
            <h3 class="mt-5 text-lg font-black text-beige-900">AI 심판이 판정하고 있어요</h3>
            <p class="mt-1 text-sm text-beige-600" aria-live="polite">{{ waitingText }}</p>
            <p class="mt-3 text-xs font-bold tabular-nums text-beige-500">{{ waitedSeconds }}초</p>
            <button @click="goLobby" class="btn btn-md btn-outline mt-5">나가기</button>
        </div>
    </div>
</div>
</Transition>
</template>
