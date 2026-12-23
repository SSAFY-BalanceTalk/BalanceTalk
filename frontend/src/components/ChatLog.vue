<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useAuthStore } from '../stores/auth.js'
import { useBattleStore } from '../stores/battle.js'

// 자유토론 채팅 기록. 내 말은 오른쪽, 상대 말은 왼쪽에 보여 줍니다.
const { currentUser } = storeToRefs(useAuthStore())
const { chatMessages, currentPhase, mySide, opponentName } = storeToRefs(useBattleStore())

// 같은 사람이 이어서 보낸 메시지는 이름과 프로필을 처음에만, 시각을 마지막에만 보여 줍니다.
const messages = computed(() => chatMessages.value.map((msg, i, all) => {
  const mine = msg.side === mySide.value
  return {
    ...msg,
    mine,
    name: mine ? currentUser.value.nickname : opponentName.value,
    first: all[i - 1]?.side !== msg.side,
    last: all[i + 1]?.side !== msg.side || all[i + 1].time !== msg.time,
  }
}))

const container = ref(null)
const isAtBottom = ref(true)
const hasUnread = ref(false)

const onScroll = () => {
  const el = container.value
  isAtBottom.value = el.scrollHeight - el.scrollTop - el.clientHeight < 40
  if (isAtBottom.value) hasUnread.value = false
}
const scrollToBottom = async () => {
  await nextTick()
  if (!container.value) return
  container.value.scrollTop = container.value.scrollHeight
  isAtBottom.value = true
  hasUnread.value = false
}
onMounted(scrollToBottom)

// 맨 아래를 보고 있거나 내가 보낸 메시지면 따라 내려가고, 지난 대화를 읽는 중이면 알림만 띄웁니다.
watch(() => chatMessages.value.at(-1)?.id, (id) => {
  if (!id) return
  if (isAtBottom.value || chatMessages.value.at(-1).side === mySide.value) scrollToBottom()
  else hasUnread.value = true
})
// 단계가 바뀌면 구분선이 보이도록 내려갑니다.
watch(currentPhase, scrollToBottom)
</script>

<template>
<div class="relative">
    <div ref="container" tabindex="0" role="log" aria-label="자유토론 대화" @scroll.passive="onScroll"
         class="h-[clamp(300px,calc(100dvh-31rem),560px)] space-y-1.5 overflow-y-auto px-4 pb-4 sm:px-5 sm:pb-5">
        <p v-if="!messages.length" class="flex h-full items-center justify-center text-sm text-beige-600">
            {{ currentPhase === 2 ? '첫 반박을 남겨 보세요.' : '자유토론에서 나눈 대화가 없어요.' }}
        </p>

        <div v-for="(msg, i) in messages" :key="msg.id"
             :class="[msg.mine ? 'flex-row-reverse' : 'flex-row', msg.first && i ? '!mt-5' : '']"
             class="flex animate-fade-up items-start gap-2">
            <span v-if="msg.first" aria-hidden="true"
                  :class="msg.mine ? 'border-tide-800 bg-tide-800 text-white' : 'border-beige-300 bg-beige-100 text-beige-900'"
                  class="flex h-8 w-8 shrink-0 items-center justify-center rounded-full border text-xs font-black">
                {{ msg.name.charAt(0) }}
            </span>
            <span v-else class="w-8 shrink-0" aria-hidden="true"></span>
            <div :class="msg.mine ? 'items-end' : 'items-start'" class="flex min-w-0 max-w-[76%] flex-col gap-1">
                <span :class="msg.first ? '' : 'sr-only'" class="text-xs font-bold text-beige-700">{{ msg.name }}</span>
                <p :class="[
                       msg.mine ? 'border-tide-800 bg-tide-800 text-white' : 'border-beige-300 bg-beige-100 text-beige-900',
                       msg.first && (msg.mine ? 'rounded-tr-xs' : 'rounded-tl-xs'),
                   ]"
                   class="note-bubble whitespace-pre-wrap rounded-2xl border px-4 py-2.5 text-sm leading-relaxed [overflow-wrap:anywhere]">{{ msg.text }}</p>
                <span v-if="msg.last" class="text-[11px] text-beige-600">{{ msg.time }}</span>
            </div>
        </div>

        <div v-if="currentPhase > 2" class="!mt-5 flex items-center gap-3 text-xs font-bold text-beige-700">
            <span class="h-px flex-1 bg-beige-400"></span>자유토론 종료<span class="h-px flex-1 bg-beige-400"></span>
        </div>
    </div>

    <button v-if="hasUnread" type="button" @click="scrollToBottom"
            class="btn btn-md btn-primary absolute bottom-3 left-1/2 -translate-x-1/2 shadow-lift">
        {{ opponentName }} 님의 새 메시지
        <svg class="h-4 w-4" fill="none" stroke="currentColor" stroke-width="3" viewBox="0 0 24 24" aria-hidden="true"><path stroke-linecap="round" stroke-linejoin="round" d="M12 5v14M6 13l6 6 6-6" /></svg>
    </button>
</div>
</template>
