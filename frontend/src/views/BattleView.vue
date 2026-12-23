<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { onBeforeRouteLeave, onBeforeRouteUpdate, useRouter } from 'vue-router'
import ArgumentForm from '../components/ArgumentForm.vue'
import ArgumentPanel from '../components/ArgumentPanel.vue'
import ChatLog from '../components/ChatLog.vue'
import ClaimBar from '../components/ClaimBar.vue'
import ClosingNotice from '../components/ClosingNotice.vue'
import ReadyRoom from '../components/ReadyRoom.vue'
import TopicReveal from '../components/TopicReveal.vue'
import { useBattleStore } from '../stores/battle.js'
import { useGameChat } from '../api/gameChat.js'
import { useRoomEvents } from '../api/roomEvents.js'
import { useLobbyStore } from '../stores/lobby.js'
import { focusWhenReady } from '../utils/focusWhenReady.js'

const props = defineProps({ id: { type: String, required: true } })

const router = useRouter()
const battle = useBattleStore()
const lobby = useLobbyStore()
const {
  currentRoom, battleTopic, phaseDurations, currentPhase, phaseTimeLeft, formattedTimer,
  phaseGuideText, phaseInputPlaceholder, openingArguments, chatInput, stage, mySide,
} = storeToRefs(battle)
const { getCategoryLabel } = lobby

const chat = useGameChat(battle)
const chatLocked = computed(() =>
  !chat.connected.value || chat.sending.value || !phaseTimeLeft.value)
const messageInput = ref(null)
focusWhenReady(messageInput, () => !phaseTimeLeft.value)

watch(() => lobby.active?.game, game => {
  if (lobby.active?.id === props.id) battle.syncGame(game)
}, { immediate: true })
useRoomEvents(`/topic/rooms/${props.id}`, async () => {
  try {
    await lobby.refresh()
    if (!lobby.active || lobby.active.id !== props.id) return router.replace({ name: 'lobby' })
    await nextTick()
    await chat.history()
  } catch {
    // 일시적인 조회 실패는 다음 주기에 재시도한다.
  }
}, 2500, chat)

onBeforeRouteUpdate(to => to.params.id === props.id)
onBeforeRouteLeave(async () => {
  if (lobby.busy) {
    await new Promise(resolve => watch(() => lobby.busy, resolve, { once: true }))
  }
  if (!lobby.active || lobby.active.id !== props.id) return true
  if (['PLAYING', 'JUDGING'].includes(lobby.active.game?.status) && !window.confirm('나가면 경기가 무효 처리됩니다. 나갈까요?')) return false
  return lobby.leave()
})
onBeforeUnmount(() => {
  battle.stop()
  if (battle.isJudgeModalOpen) battle.closeJudgeModal()
  battle.stage = 'waiting'
})

// 휴대폰에서는 채팅 옆 자리가 없어서, 입력창 위에서 내 핵심 근거를 펼쳐 봅니다.
const isRecallOpen = ref(false)

const steps = computed(() => [
  { no: 1, title: '핵심 근거', sec: phaseDurations.value.step1 },
  { no: 2, title: '자유 반박', sec: phaseDurations.value.step2 },
  { no: 3, title: '최후 변론', sec: phaseDurations.value.step3 },
])

const currentStepDuration = computed(() => steps.value[currentPhase.value - 1]?.sec || 1)
const phaseProgress = computed(() => Math.max(0, Math.min(100, (phaseTimeLeft.value / currentStepDuration.value) * 100)))
const isHurry = computed(() => phaseTimeLeft.value <= 10)

const HURRY_TEXT = {
  1: '곧 자유 반박으로 넘어가요. 핵심 근거를 제출해 주세요.',
  2: '곧 최후 변론으로 넘어가요. 하던 말을 마무리해 주세요.',
  3: '곧 토론이 끝나요. 최후 변론을 제출해 주세요.',
}
const hurryText = computed(() => {
  if (!isHurry.value || !phaseTimeLeft.value || currentRoom.value.game?.myArgument) return ''
  return HURRY_TEXT[currentPhase.value] ?? ''
})

const skipText = computed(() => {
  if (!phaseTimeLeft.value) return '다음 단계로 넘어가는 중이에요.'
  if (currentRoom.value.game?.mySkip) return '상대방의 동의를 기다리고 있어요.'
  if (currentRoom.value.game?.opponentSkip) return '상대방이 단계 건너뛰기를 요청했어요.'
  return ''
})
</script>

<template>
<main v-if="currentRoom" class="mx-auto flex w-full max-w-6xl flex-1 flex-col gap-4 px-4 py-5 sm:py-6">

    <!-- 준비 화면: 시작 전까지 주제는 가려져 있어요 -->
    <ReadyRoom v-if="stage === 'waiting'" />

    <!-- 게임 시작: A·B 카드가 부딪히며 주제를 공개해요 -->
    <Transition name="reveal">
        <TopicReveal v-if="stage === 'reveal'" />
    </Transition>

    <template v-if="stage === 'playing'">

    <!-- 방 정보 -->
    <section class="flex flex-wrap items-center justify-between gap-3">
        <div class="min-w-0">
            <div class="flex items-center gap-1.5 text-[11px] font-bold text-beige-600">
                <span class="font-mono">#{{ currentRoom.id }}</span>
                <span class="text-beige-300">·</span>
                <span>{{ getCategoryLabel(currentRoom.category) }}</span>
            </div>
            <h2 class="mt-0.5 truncate text-lg font-black tracking-tight text-beige-900 sm:text-xl">{{ currentRoom.title }}</h2>
        </div>
        <div class="flex flex-wrap items-center gap-2">
            <span v-if="currentPhase < 4" class="text-xs font-bold text-olive-700" aria-live="polite">{{ skipText }}</span>
            <div class="flex h-10 items-center gap-2 rounded-full border border-beige-300 bg-white/70 px-4">
                <span class="text-[11px] font-bold text-beige-600">전체</span>
                <span class="font-mono text-base font-black tabular-nums text-beige-900">{{ formattedTimer }}</span>
            </div>
            <button v-if="currentPhase < 4 && currentRoom.game" :disabled="lobby.busy || phaseTimeLeft === 0" @click="lobby.voteSkip()"
                    title="두 사람이 동의하면 다음 단계로 넘어가요." class="btn btn-md"
                    :class="currentRoom.game.opponentSkip && !currentRoom.game.mySkip ? 'btn-primary' : 'btn-outline'">
                {{ currentRoom.game.mySkip ? '동의 취소' : currentRoom.game.opponentSkip ? '건너뛰기 동의' : '단계 건너뛰기' }}
            </button>
            <button @click="router.push({ name: 'lobby' })" class="btn btn-md btn-outline">나가기</button>
        </div>
    </section>

    <!-- 스크롤해도 두 주장과 남은 시간은 상단에 고정돼요 -->
    <div class="sticky top-16 z-30 -mx-4 flex flex-col gap-2 bg-beige-50/95 px-4 py-2 backdrop-blur-md sm:gap-4">
    <ClaimBar />

    <!-- 단계 진행: 휴대폰에서는 지금 단계만 보여요 -->
    <section :class="currentPhase === 4 ? 'hidden sm:grid' : 'grid'" class="surface gap-1.5 p-1.5 sm:grid-cols-3">
        <div
            v-for="step in steps"
            :key="step.no"
            :class="currentPhase === step.no
                ? [isHurry ? 'bg-alert-600' : 'bg-forest-800', 'text-beige-50 shadow-card']
                : 'hidden text-beige-700 sm:block'"
            class="relative overflow-hidden rounded-xl px-4 py-2.5 transition-colors">
            <div class="flex h-6 items-center gap-2">
                <span
                    :class="currentPhase === step.no
                        ? [isHurry ? 'text-alert-600' : 'text-forest-800', 'bg-beige-50']
                        : currentPhase > step.no ? 'bg-olive-600 text-white' : 'bg-beige-200 text-beige-700'"
                    class="flex h-5 w-5 shrink-0 items-center justify-center rounded-full text-[10px] font-black">
                    <svg v-if="currentPhase > step.no" class="h-3 w-3" fill="none" stroke="currentColor" stroke-width="3.5" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7" /></svg>
                    <template v-else>{{ step.no }}</template>
                </span>
                <span class="truncate text-sm font-extrabold">{{ step.title }}</span>
                <span v-if="currentPhase === step.no" :class="isHurry ? 'text-xl' : 'text-sm'" class="ml-auto font-mono font-black tabular-nums">{{ phaseTimeLeft }}s</span>
                <span v-else class="ml-auto text-xs font-semibold">{{ step.sec }}초</span>
            </div>
            <!-- 남은 시간 막대 -->
            <div v-if="currentPhase === step.no" class="absolute inset-x-0 bottom-0 h-1 bg-black/30">
                <div
                    :class="isHurry ? 'bg-white' : 'bg-olive-500'"
                    class="h-full transition-[width] duration-1000 ease-linear"
                    :style="{ width: phaseProgress + '%' }"></div>
            </div>
        </div>
    </section>
    </div>

    <!-- 메인 스테이지: 상대는 왼쪽, 나는 오른쪽 -->
    <div class="grid grid-cols-2 items-start gap-3 sm:gap-4 lg:grid-cols-12">
        <ArgumentPanel class="order-2 lg:order-1 lg:col-span-3" />

        <section class="surface order-1 col-span-2 overflow-hidden lg:order-2 lg:col-span-6">
            <p class="flex justify-center px-4 py-3" aria-live="polite">
                <span :class="hurryText ? 'border-alert-600 text-alert-700' : 'border-beige-200 text-beige-800'"
                      class="rounded-full border bg-beige-50 px-3.5 py-1.5 text-center text-xs font-bold">{{ hurryText || phaseGuideText }}</span>
            </p>

            <div v-if="currentPhase === 1" class="flex min-h-[180px] flex-col items-center justify-center gap-1 px-4 pb-6 text-center">
                <p class="text-sm font-bold text-beige-700">당신이 맡은 입장은</p>
                <p :class="battleTopic['side' + mySide].length > 8 ? 'text-2xl' : 'text-4xl'"
                   class="text-balance font-black leading-snug text-tide-800 [overflow-wrap:anywhere]">{{ battleTopic['side' + mySide] }}</p>
            </div>
            <ChatLog v-else />

            <div class="border-t border-beige-300 bg-white p-4 sm:px-5">
                <p v-if="currentPhase === 4" class="py-2 text-center text-sm font-bold text-beige-700">판정 결과를 확인해 주세요.</p>
                <ArgumentForm v-else-if="currentPhase !== 2" />
                <form v-else @submit.prevent="chat.send()" class="space-y-2">
                    <div v-if="isRecallOpen" id="my-opening" class="max-h-40 overflow-y-auto whitespace-pre-wrap rounded-xl bg-tide-800 p-3 text-sm leading-relaxed text-white [overflow-wrap:anywhere] lg:hidden">{{ openingArguments['side' + mySide] || '제출한 핵심 근거가 없어요.' }}</div>
                    <div class="flex gap-2">
                        <input
                            ref="messageInput"
                            v-model="chatInput"
                            type="text"
                            aria-label="메시지"
                            :disabled="!phaseTimeLeft"
                            :readonly="chat.sending.value"
                            maxlength="300"
                            :placeholder="phaseInputPlaceholder"
                            class="field min-w-0 flex-1 bg-white placeholder:text-beige-600">
                        <button type="submit" :disabled="chatLocked || !chatInput.trim()" class="btn btn-primary shrink-0 rounded-xl px-5 text-sm">전송</button>
                    </div>
                    <div class="flex min-h-8 items-center justify-between text-xs text-beige-700">
                        <span class="tabular-nums">{{ !chat.connected.value ? '채팅 연결 중…' : chat.sending.value ? '전송 중…' : chatInput.length + ' / 300' }}</span>
                        <button type="button" @click="isRecallOpen = !isRecallOpen" :aria-expanded="isRecallOpen" aria-controls="my-opening"
                                class="btn btn-sm btn-outline lg:hidden">{{ isRecallOpen ? '내 근거 접기' : '내 근거 보기' }}</button>
                    </div>
                </form>
            </div>
        </section>

        <ArgumentPanel mine class="order-3 lg:col-span-3" />
    </div>
    <ClosingNotice />
    </template>
</main>
</template>
