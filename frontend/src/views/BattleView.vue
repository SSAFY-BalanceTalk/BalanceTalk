<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { onBeforeRouteLeave, onBeforeRouteUpdate, useRouter } from 'vue-router'
import AiSummary from '../components/AiSummary.vue'
import ClaimArt from '../components/ClaimArt.vue'
import ReadyRoom from '../components/ReadyRoom.vue'
import TopicReveal from '../components/TopicReveal.vue'
import { useAuthStore } from '../stores/auth.js'
import { useBattleStore } from '../stores/battle.js'
import { useGameChat } from '../api/gameChat.js'
import { useRoomEvents } from '../api/roomEvents.js'
import { useLobbyStore } from '../stores/lobby.js'

const props = defineProps({ id: { type: String, default: null } }) // 연습(/practice)이면 null

const router = useRouter()
const battle = useBattleStore()
const lobby = useLobbyStore()
const { currentUser } = storeToRefs(useAuthStore())
const {
  currentRoom, battleTopic, topicImages, phaseDurations, currentPhase, phaseTimeLeft, formattedTimer,
  phaseGuideText, phaseInputPlaceholder, submitButtonLabel, isInputLocked,
  openingArguments, closingArguments, aiMidSummary, summaryStatus, chatInput, chatMessages, opponentName, stage,
  isPractice, mySide, inputMaxLength,
} = storeToRefs(battle)
const { setPhase, sendChatMessage, finishBattleAndJudge, requestSummary, startPractice } = battle
const { getCategoryLabel } = lobby

const chat = useGameChat(battle)
const chatLocked = computed(() => !isPractice.value &&
  (!chat.connected.value || chat.sending.value || !phaseTimeLeft.value))

if (props.id) {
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
}

onBeforeRouteUpdate(to => to.params.id === props.id)
onBeforeRouteLeave(async () => {
  if (!props.id) return true // 연습은 나갈 방이 없습니다
  if (lobby.busy) {
    await new Promise(resolve => watch(() => lobby.busy, resolve, { once: true }))
  }
  if (!lobby.active || lobby.active.id !== props.id) return true
  if (['PLAYING', 'JUDGING'].includes(lobby.active.game?.status) && !window.confirm('나가면 경기가 무효 처리됩니다. 나갈까요?')) return false
  return lobby.leave()
})
onBeforeUnmount(() => {
  if (props.id) {
    battle.stop()
    if (battle.isJudgeModalOpen) battle.closeJudgeModal()
    battle.stage = 'waiting'
  }
  else battle.endPractice()
})

// 새 메시지가 오면 채팅창을 맨 아래로 내립니다.
const chatContainer = ref(null)
watch(() => chatMessages.value.length, async () => {
  await nextTick()
  if (chatContainer.value) chatContainer.value.scrollTop = chatContainer.value.scrollHeight
})

const steps = computed(() => [
  { no: 1, title: '핵심 근거', sec: phaseDurations.value.step1 },
  { no: 2, title: '자유 반박', sec: phaseDurations.value.step2 },
  { no: 3, title: '최후 변론', sec: phaseDurations.value.step3 },
])

const currentStepDuration = computed(() => steps.value[currentPhase.value - 1]?.sec || 1)
const phaseProgress = computed(() => Math.max(0, Math.min(100, (phaseTimeLeft.value / currentStepDuration.value) * 100)))
const isHurry = computed(() => phaseTimeLeft.value <= 10)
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

    <section v-if="!isPractice" class="surface p-4 text-center">
        <h2 class="text-lg font-black">{{ battleTopic.question }}</h2>
        <p v-if="battleTopic.assumptions" class="text-sm">{{ battleTopic.assumptions }}</p>
        <p class="font-bold text-olive-700">내 역할은 {{ mySide }}측 · {{ battleTopic['side' + mySide] }}</p>
    </section>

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
        <div class="flex items-center gap-2">
            <div class="flex h-10 items-center gap-2 rounded-full border border-beige-300 bg-white/70 px-4">
                <span class="text-[11px] font-bold text-beige-600">전체</span>
                <span class="font-mono text-base font-black tabular-nums text-beige-900">{{ formattedTimer }}</span>
            </div>
            <button v-if="isPractice" @click="startPractice" class="btn btn-md btn-outline">다른 주제</button>
            <button v-if="isPractice" @click="finishBattleAndJudge" class="btn btn-md btn-dark">종료 & 판정</button>
            <button v-else @click="router.push({ name: 'lobby' })" class="btn btn-md btn-outline">나가기</button>
        </div>
    </section>

    <!-- 단계 진행 -->
    <section v-if="!isPractice" class="surface flex flex-wrap items-center justify-center gap-3 px-4 py-3">
        <p v-if="currentPhase === 4" class="font-bold">모든 토론 단계를 마쳤어요.</p>
        <template v-else-if="currentRoom.game">
            <span class="text-sm font-bold" aria-live="polite">
                {{ phaseTimeLeft === 0 ? '다음 단계로 넘어가는 중이에요.'
                    : currentRoom.game.mySkip ? '상대방의 동의를 기다리고 있어요.'
                    : currentRoom.game.opponentSkip ? '상대방이 단계 건너뛰기를 요청했어요.'
                    : '두 사람이 동의하면 다음 단계로 넘어가요.' }}
            </span>
            <button :disabled="lobby.busy || phaseTimeLeft === 0" @click="lobby.voteSkip()" class="btn btn-md"
                    :class="currentRoom.game.mySkip ? 'btn-outline' : 'btn-primary'">
                {{ currentRoom.game.mySkip ? '동의 취소' : currentRoom.game.opponentSkip ? '건너뛰기 동의' : '단계 건너뛰기' }}
            </button>
        </template>
    </section>

    <section class="surface grid grid-cols-3 gap-1.5 p-1.5">
        <button
            v-for="step in steps"
            :key="step.no"
            :disabled="!isPractice" @click="setPhase(step.no)"
            :class="currentPhase === step.no
                ? 'bg-forest-800 text-beige-50 shadow-card'
                : currentPhase > step.no
                    ? 'text-beige-700 hover:bg-beige-100'
                    : 'text-beige-500 hover:bg-beige-100'"
            class="relative overflow-hidden rounded-xl px-3 py-2.5 text-left transition sm:px-4">
            <div class="flex items-center gap-2">
                <span
                    :class="currentPhase === step.no
                        ? 'bg-beige-50 text-forest-800'
                        : currentPhase > step.no ? 'bg-olive-600 text-white' : 'bg-beige-200 text-beige-600'"
                    class="flex h-5 w-5 shrink-0 items-center justify-center rounded-full text-[10px] font-black">
                    <svg v-if="currentPhase > step.no" class="h-3 w-3" fill="none" stroke="currentColor" stroke-width="3.5" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7" /></svg>
                    <template v-else>{{ step.no }}</template>
                </span>
                <span class="truncate text-xs font-extrabold sm:text-sm">{{ step.title }}</span>
                <span
                    v-if="currentPhase === step.no"
                    :class="isHurry ? 'text-clay-200' : 'text-beige-200'"
                    class="ml-auto hidden font-mono text-xs font-bold tabular-nums sm:inline">
                    {{ phaseTimeLeft }}s
                </span>
                <span v-else class="ml-auto hidden text-[11px] font-semibold opacity-70 sm:inline">{{ step.sec }}초</span>
            </div>
            <!-- 남은 시간 막대 -->
            <div v-if="currentPhase === step.no" class="absolute inset-x-0 bottom-0 h-1 bg-forest-900/60">
                <div
                    :class="isHurry ? 'bg-clay-500' : 'bg-olive-500'"
                    class="h-full transition-[width] duration-1000 ease-linear"
                    :style="{ width: phaseProgress + '%' }"></div>
            </div>
        </button>
    </section>
    <p class="-mt-2 text-center text-xs font-bold tabular-nums text-beige-600 sm:hidden">
        이번 단계 남은 시간 <span :class="isHurry ? 'text-clay-600' : 'text-olive-700'">{{ phaseTimeLeft }}초</span>
    </p>

    <!-- 메인 스테이지 -->
    <div class="grid flex-1 grid-cols-2 items-start gap-3 sm:gap-4 lg:grid-cols-12">

        <!-- 나 (A측) -->
        <aside class="order-1 flex flex-col gap-3 rounded-2xl border border-tide-200 bg-tide-50 p-3 shadow-card sm:p-4 lg:col-span-3">
            <div class="flex items-center justify-between gap-1">
                <span class="badge bg-tide-600 text-white">{{ isPractice ? 'A측' : mySide === 'A' ? 'A · 나' : 'A · 상대' }}</span>
                <span v-if="!isPractice" class="truncate text-xs font-bold text-tide-700">{{ mySide === 'A' ? currentUser.nickname : opponentName }}</span>
            </div>

            <div class="aspect-square w-full overflow-hidden rounded-xl border border-tide-200 bg-white">
                <ClaimArt :text="battleTopic.sideA" :category="currentRoom.category" side="A" :image-url="topicImages.A" />
            </div>

            <p class="text-sm font-extrabold leading-snug text-beige-900 sm:text-base">{{ battleTopic.sideA }}</p>

            <div v-if="currentPhase >= 2 && (!isPractice || openingArguments.sideA)" class="space-y-1 border-t border-tide-200 pt-3">
                <p class="text-[10px] font-black tracking-wide text-tide-700">📌 핵심 근거</p>
                <p class="rounded-lg border border-tide-100 bg-white/80 p-2.5 text-xs font-medium leading-relaxed text-beige-900">
                    <span class="whitespace-pre-wrap break-words">{{ openingArguments.sideA || '미제출' }}</span>
                </p>
            </div>

            <AiSummary v-if="currentPhase >= 3 && summaryStatus !== 'idle'" :status="summaryStatus" :text="aiMidSummary?.sideASummary" class="border-t border-tide-200 pt-3" @retry="requestSummary" />

            <div v-if="currentPhase === 4 || (isPractice && currentPhase === 3 && closingArguments.sideA)" class="space-y-1 border-t border-tide-200 pt-3">
                <p class="text-[10px] font-black tracking-wide text-forest-700">🏁 최후 변론</p>
                <p class="rounded-lg border border-tide-100 bg-white/80 p-2.5 text-xs font-medium leading-relaxed text-beige-900">
                    <span class="whitespace-pre-wrap break-words">{{ closingArguments.sideA || '미제출' }}</span>
                </p>
            </div>

            <div v-else-if="isPractice && currentPhase === 1" class="border-t border-tide-200 pt-2.5">
                <p class="text-[11px] font-bold text-tide-700/80">
                    {{ openingArguments.sideA ? '✓ 등록 완료' : '근거는 1회만 작성할 수 있어요' }}
                </p>
            </div>
        </aside>

        <!-- 채팅 -->
        <div class="order-3 col-span-2 flex flex-col gap-2.5 lg:order-2 lg:col-span-6">
            <section ref="chatContainer" class="surface max-h-[520px] min-h-[380px] flex-1 space-y-4 overflow-y-auto bg-white/50 p-4 sm:p-5">
                <div class="sticky top-0 z-10 -mt-1 flex justify-center">
                    <span class="rounded-full border border-beige-200 bg-beige-50/95 px-3.5 py-1.5 text-xs font-bold text-beige-800 shadow-xs backdrop-blur">
                        {{ phaseGuideText }}
                    </span>
                </div>

                <div v-if="!isPractice && (currentPhase === 1 || currentPhase === 3)"
                     class="mt-6 space-y-4 text-sm">
                    <p class="text-center font-bold text-olive-700" aria-live="polite">
                        {{ currentRoom.game.opponentSubmitted ? '상대방이 제출했어요.' : '상대방이 작성 중이에요.' }}
                    </p>
                    <div v-if="currentRoom.game.myArgument" class="rounded-xl bg-white p-4">
                        <p class="mb-2 font-bold">내 변론 · 제출 완료</p>
                        <p class="whitespace-pre-wrap break-words">{{ currentRoom.game.myArgument }}</p>
                    </div>
                    <form v-else @submit.prevent="lobby.submitArgument(chatInput.trim())" class="space-y-2">
                        <textarea v-model="chatInput" rows="6" maxlength="500" :disabled="lobby.busy || !phaseTimeLeft"
                                  :placeholder="phaseInputPlaceholder" :aria-label="phaseInputPlaceholder"
                                  class="w-full rounded-xl border border-beige-300 bg-white p-3"></textarea>
                        <div class="flex items-center justify-between">
                            <span class="text-xs text-beige-600">{{ chatInput.length }} / 500자 · 제출 후 수정 불가</span>
                            <button type="submit" class="btn btn-md btn-primary"
                                    :disabled="lobby.busy || !phaseTimeLeft || !chatInput.trim()">제출</button>
                        </div>
                    </form>
                    <p class="text-center text-xs text-beige-600">두 사람이 모두 제출하면 바로 공개됩니다. 시간이 끝나거나 단계를 건너뛰면 제출된 내용만 공개됩니다.</p>
                </div>

                <div
                    v-for="msg in chatMessages"
                    :key="msg.id"
                    :class="msg.side === 'A' ? 'flex-row' : 'flex-row-reverse'"
                    class="flex animate-fade-up items-end gap-2">
                    <span
                        :class="msg.side === 'A' ? 'bg-tide-600 text-white' : 'bg-clay-100 text-clay-700'"
                        class="mb-5 flex h-7 w-7 shrink-0 items-center justify-center rounded-full text-[11px] font-black">
                        {{ msg.side }}
                    </span>
                    <div :class="msg.side === 'A' ? 'items-start' : 'items-end'" class="flex max-w-[78%] flex-col gap-1">
                        <span class="px-1 text-[11px] font-bold text-beige-600">
                            {{ isPractice ? `${msg.side}측` : msg.side === mySide ? currentUser.nickname : opponentName }}
                        </span>
                        <div
                            :class="msg.side === 'A'
                                ? 'rounded-2xl rounded-bl-xs bg-tide-600 text-white'
                                : 'rounded-2xl rounded-br-xs border border-clay-200 bg-clay-50 text-beige-900'"
                            class="break-words px-4 py-2.5 text-sm leading-relaxed shadow-xs">
                            {{ msg.text }}
                        </div>
                        <span class="px-1 text-[10px] text-beige-500">{{ msg.time }}</span>
                    </div>
                </div>
            </section>

            <div v-if="isPractice" class="flex items-center justify-center gap-2 text-xs font-bold text-beige-600">
                <span>글을 쓸 쪽</span>
                <button
                    v-for="side in ['A', 'B']"
                    :key="side"
                    @click="mySide = side"
                    :aria-pressed="mySide === side"
                    :class="mySide !== side ? 'btn-outline' : side === 'A' ? 'bg-tide-600 text-white' : 'bg-clay-600 text-white'"
                    class="btn btn-sm">{{ side }}측</button>
            </div>

            <p v-if="!isPractice && (currentPhase === 2 || currentPhase === 4)" class="text-center text-sm text-beige-600">
                {{ currentPhase === 4 ? '판정 결과를 확인해 주세요.' :
                    !chat.connected.value ? '채팅 연결 중…' : chat.sending.value ? '전송 중…' : chatInput.length + ' / 300자' }}
            </p>
            <form v-if="isPractice || currentPhase === 2"
                @submit.prevent="isPractice ? sendChatMessage() : chat.send()"
                :class="isInputLocked ? 'opacity-70' : 'focus-within:border-olive-600 focus-within:ring-4 focus-within:ring-olive-600/10'"
                class="flex items-center gap-2 rounded-2xl border border-beige-300 bg-white/80 p-1.5 pl-4 shadow-card transition">
                <input
                    v-model="chatInput"
                    type="text"
                    :disabled="isInputLocked || (!isPractice && !phaseTimeLeft)"
                    :readonly="!isPractice && chat.sending.value"
                    :maxlength="inputMaxLength"
                    :placeholder="phaseInputPlaceholder"
                    class="min-w-0 flex-1 bg-transparent py-2 text-sm text-beige-900 placeholder:text-beige-500 focus:outline-none disabled:cursor-not-allowed">
                <button
                    type="submit"
                    :disabled="isInputLocked || chatLocked || !chatInput.trim()"
                    class="btn btn-md btn-primary shrink-0 rounded-xl">
                    {{ submitButtonLabel }}
                </button>
            </form>
        </div>

        <!-- 상대 (B측) -->
        <aside class="order-2 flex flex-col gap-3 rounded-2xl border border-clay-200 bg-clay-50 p-3 shadow-card sm:p-4 lg:order-3 lg:col-span-3">
            <div class="flex items-center justify-between gap-1">
                <span class="badge bg-clay-600 text-white">{{ isPractice ? 'B측' : mySide === 'B' ? 'B · 나' : 'B · 상대' }}</span>
                <span class="truncate text-xs font-bold text-clay-700">{{ mySide === 'B' ? currentUser.nickname : opponentName }}</span>
            </div>

            <div class="aspect-square w-full overflow-hidden rounded-xl border border-clay-200 bg-white">
                <ClaimArt :text="battleTopic.sideB" :category="currentRoom.category" side="B" :image-url="topicImages.B" />
            </div>

            <p class="text-sm font-extrabold leading-snug text-beige-900 sm:text-base">{{ battleTopic.sideB }}</p>

            <div v-if="currentPhase >= 2 && (!isPractice || openingArguments.sideB)" class="space-y-1 border-t border-clay-200 pt-3">
                <p class="text-[10px] font-black tracking-wide text-clay-700">📌 핵심 근거</p>
                <p class="rounded-lg border border-clay-100 bg-white/80 p-2.5 text-xs font-medium leading-relaxed text-beige-900">
                    <span class="whitespace-pre-wrap break-words">{{ openingArguments.sideB || '미제출' }}</span>
                </p>
            </div>

            <AiSummary v-if="currentPhase >= 3 && summaryStatus !== 'idle'" :status="summaryStatus" :text="aiMidSummary?.sideBSummary" class="border-t border-clay-200 pt-3" @retry="requestSummary" />

            <div v-if="currentPhase === 4 || (isPractice && currentPhase === 3 && closingArguments.sideB)" class="space-y-1 border-t border-clay-200 pt-3">
                <p class="text-[10px] font-black tracking-wide text-forest-700">🏁 최후 변론</p>
                <p class="rounded-lg border border-clay-100 bg-white/80 p-2.5 text-xs font-medium leading-relaxed text-beige-900">
                    <span class="whitespace-pre-wrap break-words">{{ closingArguments.sideB || '미제출' }}</span>
                </p>
            </div>
            <div v-else-if="isPractice && currentPhase === 1" class="border-t border-clay-200 pt-2.5">
                <p class="flex items-center gap-1.5 text-[11px] font-bold text-clay-700/80">
                    <span v-if="!openingArguments.sideB" class="h-1.5 w-1.5 animate-pulse rounded-full bg-clay-500"></span>
                    {{ openingArguments.sideB ? '✓ 작성 완료' : '작성 중...' }}
                </p>
            </div>
        </aside>

    </div>
    </template>
</main>
</template>
