<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import ClaimArt from './ClaimArt.vue'
import { useBattleStore } from '../stores/battle.js'
import { useLobbyStore } from '../stores/lobby.js'

const router = useRouter()
const battle = useBattleStore()
const lobby = useLobbyStore()
const {
  battleTopic, topicImages, currentRoom, isPractice, isJudgeModalOpen, judgeStatus, judgeResult, judgeErrorMessage,
} = storeToRefs(battle)

const goLobby = () => {
  if (isPractice.value) battle.closeJudgeModal()
  router.push({ name: 'lobby' })
}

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
const metrics = computed(() => METRICS.map(m => ({
  ...m,
  a: judgeResult.value.playerA.scores[m.key],
  b: judgeResult.value.playerB.scores[m.key],
})))
const percent = (item, max) => `${((item.score ?? 0) / max) * 100}%`

const players = computed(() => [
  { side: 'A', data: judgeResult.value.playerA, box: 'border-tide-200 bg-tide-50', title: 'text-tide-700' },
  { side: 'B', data: judgeResult.value.playerB, box: 'border-clay-200 bg-clay-50', title: 'text-clay-700' },
])

const keyMoment = computed(() => {
  const key = judgeResult.value?.keyMoment
  const text = key && battle.findStatement(key.messageId)
  return text ? { side: key.speaker, text } : null
})
</script>

<template>
<Transition name="modal">
<div v-if="isJudgeModalOpen" class="modal-backdrop">
    <div class="modal-panel max-h-[92vh] max-w-lg overflow-y-auto" role="dialog" aria-modal="true" aria-label="AI 판정">

        <!-- 결과 -->
        <div v-if="judgeStatus === 'done' && judgeResult">
            <div class="bg-forest-800 px-6 pb-6 pt-7 text-center text-beige-50">
                <span class="badge bg-beige-50/10 text-beige-100 ring-1 ring-inset ring-beige-50/20">🤖 AI 판정 결과</span>
                <p class="mt-3 text-4xl">🏆</p>
                <h3 class="mt-1 text-2xl font-black tracking-tight">{{ judgeResult.winnerSide }}측 승리!</h3>
                <p class="mt-1 text-sm text-beige-200/80">
                    {{ scoreGap ? `${scoreGap}점 차이로 이겼어요` : '총점은 같지만 핵심 항목에서 앞섰어요' }}
                </p>
            </div>

            <div class="space-y-4 p-6">
                <!-- 총점 -->
                <div class="grid grid-cols-[1fr_auto_1fr] items-center gap-3 text-center">
                    <div class="rounded-2xl border border-tide-200 bg-tide-50 px-2 py-3">
                        <p class="truncate text-[11px] font-bold text-tide-700">A · {{ battleTopic.sideA }}</p>
                        <p class="text-3xl font-black tabular-nums text-tide-800">{{ judgeResult.scoreA }}</p>
                    </div>
                    <span class="text-xs font-black italic text-beige-400">VS</span>
                    <div class="rounded-2xl border border-clay-200 bg-clay-50 px-2 py-3">
                        <p class="truncate text-[11px] font-bold text-clay-700">B · {{ battleTopic.sideB }}</p>
                        <p class="text-3xl font-black tabular-nums text-clay-700">{{ judgeResult.scoreB }}</p>
                    </div>
                </div>

                <!-- 총평 -->
                <div class="space-y-1 text-sm">
                    <p class="text-xs font-black text-beige-800">📋 AI 총평</p>
                    <p class="leading-relaxed text-beige-700">{{ judgeResult.reason }}</p>
                </div>

                <!-- 결정적 발언 -->
                <div v-if="keyMoment" class="rounded-2xl border border-olive-100 bg-olive-50 p-3.5 text-sm">
                    <p class="text-xs font-black text-olive-700">⚡ 결정적 발언 · {{ keyMoment.side }}측</p>
                    <p class="mt-1 leading-relaxed text-beige-900">"{{ keyMoment.text }}"</p>
                </div>

                <!-- 항목별 점수 -->
                <div class="rounded-2xl border border-beige-200 bg-white/60 p-4">
                    <p class="mb-2 text-xs font-black text-beige-800">항목별 점수 <span class="font-semibold text-beige-500">· 누르면 이유를 볼 수 있어요</span></p>
                    <details v-for="m in metrics" :key="m.key" class="group border-t border-beige-100 first-of-type:border-t-0">
                        <summary class="grid cursor-pointer list-none grid-cols-[2rem_1fr_4.5rem_1fr_2rem] items-center gap-2 py-2 text-xs font-bold [&::-webkit-details-marker]:hidden">
                            <span class="text-right tabular-nums text-tide-700">{{ m.a.score ?? '-' }}</span>
                            <span class="flex h-2 justify-end overflow-hidden rounded-full bg-beige-200"><span class="h-full rounded-full bg-tide-500" :style="{ width: percent(m.a, m.max) }"></span></span>
                            <span class="text-center text-[11px] text-beige-700">{{ m.label }} <span class="font-semibold text-beige-500">/{{ m.max }}</span></span>
                            <span class="flex h-2 overflow-hidden rounded-full bg-beige-200"><span class="h-full rounded-full bg-clay-500" :style="{ width: percent(m.b, m.max) }"></span></span>
                            <span class="tabular-nums text-clay-700">{{ m.b.score ?? '-' }}</span>
                        </summary>
                        <div class="space-y-1 pb-3 text-xs leading-relaxed text-beige-700">
                            <p><b class="text-tide-700">A</b> {{ m.a.reason }}</p>
                            <p><b class="text-clay-700">B</b> {{ m.b.reason }}</p>
                        </div>
                    </details>
                </div>

                <!-- 참가자별 피드백 -->
                <div class="grid gap-3 sm:grid-cols-2">
                    <div v-for="p in players" :key="p.side" :class="p.box" class="space-y-2 rounded-2xl border p-3.5 text-xs leading-relaxed text-beige-900">
                        <p :class="p.title" class="font-black">{{ p.side }}측 피드백</p>
                        <p><b>👍 잘한 점</b><br>{{ p.data.strength }}</p>
                        <p><b>💡 아쉬운 점</b><br>{{ p.data.improvement }}</p>
                    </div>
                </div>

                <!-- 카드 -->
                <div v-if="!isPractice && judgeResult.winnerSide === battle.mySide" class="flex items-center gap-3.5 rounded-2xl border border-olive-600/30 bg-olive-50 p-3">
                    <div class="h-14 w-14 shrink-0 overflow-hidden rounded-xl border border-olive-600/20"><ClaimArt :text="winnerClaim" :category="currentRoom?.category" :image-url="topicImages[judgeResult.winnerSide]" /></div>
                    <div class="min-w-0 flex-1">
                        <span class="badge mb-1 bg-olive-600 text-white">✨ 승자 카드 획득</span>
                        <p class="truncate text-sm font-extrabold text-beige-900">{{ winnerClaim }}</p>
                    </div>
                </div>
                <p v-else-if="isPractice" class="text-center text-xs text-beige-600">연습 판정은 저장되지 않고 카드도 주지 않아요.</p>

                <div class="flex gap-2">
                    <button v-if="isPractice" @click="battle.requestJudgment()" class="btn btn-lg btn-outline flex-1 rounded-xl">다시 판정</button>
                    <button v-if="isPractice" @click="goLobby" class="btn btn-lg btn-primary flex-1 rounded-xl">로비로 돌아가기</button>
                    <template v-else>
                        <button :disabled="lobby.busy" @click="goLobby" class="btn btn-lg btn-outline flex-1 rounded-xl">나가기</button>
                        <button :disabled="lobby.busy" @click="continueInRoom" class="btn btn-lg btn-primary flex-[2] rounded-xl">계속하기</button>
                    </template>
                </div>
            </div>
        </div>

        <!-- 실패 -->
        <div v-else-if="judgeStatus === 'error'" class="px-6 py-12 text-center" role="alert">
            <p class="text-4xl">😵</p>
            <h3 class="mt-3 text-lg font-black text-beige-900">판정하지 못했어요</h3>
            <p class="mt-1 text-sm text-beige-600">{{ judgeErrorMessage }}</p>
            <div class="mt-6 flex gap-2">
                <button @click="goLobby" class="btn btn-lg btn-outline flex-1 rounded-xl">{{ isPractice ? '로비로' : '나가기' }}</button>
                <button v-if="!isPractice" :disabled="lobby.busy" @click="continueInRoom" class="btn btn-lg btn-primary flex-[2] rounded-xl">계속하기</button>
                <button v-if="isPractice" @click="battle.requestJudgment()" class="btn btn-lg btn-primary flex-1 rounded-xl">다시 시도</button>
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
            <button v-if="!isPractice" @click="goLobby" class="btn btn-md btn-outline mt-5">나가기</button>
        </div>
    </div>
</div>
</Transition>
</template>
