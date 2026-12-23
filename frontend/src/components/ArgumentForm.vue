<script setup>
import { computed, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useBattleStore } from '../stores/battle.js'
import { useLobbyStore } from '../stores/lobby.js'
import { focusWhenReady } from '../utils/focusWhenReady.js'

// 핵심 근거(1단계)와 최후 변론(3단계)을 한 번씩 제출하는 입력창
const lobby = useLobbyStore()
const { currentRoom, currentPhase, phaseTimeLeft, chatInput, phaseInputPlaceholder } = storeToRefs(useBattleStore())
const name = computed(() => currentPhase.value === 1 ? '핵심 근거' : '최후 변론')

const input = ref(null)
const isLocked = computed(() => lobby.busy || !phaseTimeLeft.value)
focusWhenReady(input, isLocked)

const submit = () => {
  const content = chatInput.value.trim()
  if (!isLocked.value && content) lobby.submitArgument(content)
}

// 제출은 되돌릴 수 없으므로, 채팅을 치다가 단계가 넘어온 직후의 Enter는 받지 않습니다.
const ENTER_GUARD_MS = 1500
let openedAt = 0
watch(input, (el) => { if (el) openedAt = performance.now() }, { flush: 'post' })

// Enter는 제출, Shift+Enter는 줄바꿈입니다. 한글을 조합하는 중의 Enter는 글자를 확정하는 데만 씁니다.
const onEnter = (event) => {
  if (event.shiftKey || event.isComposing || event.keyCode === 229) return
  event.preventDefault()
  if (!event.repeat && performance.now() - openedAt > ENTER_GUARD_MS) submit()
}
</script>

<template>
<div v-if="currentRoom.game.myArgument" role="status" class="flex flex-col items-center gap-1 py-8 text-center">
    <span class="mb-2 flex h-11 w-11 items-center justify-center rounded-full bg-olive-600 text-white">
        <svg class="h-6 w-6" fill="none" stroke="currentColor" stroke-width="3.5" viewBox="0 0 24 24" aria-hidden="true"><path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7" /></svg>
    </span>
    <p class="text-lg font-black">{{ name }} 제출 완료</p>
    <p class="text-sm text-beige-700">{{ currentRoom.game.opponentSubmitted ? '곧 두 사람의 글이 공개돼요.' : '상대방의 제출을 기다리고 있어요.' }}</p>
</div>
<form v-else @submit.prevent="submit" class="space-y-2.5">
    <div class="flex flex-wrap items-center justify-between gap-x-3">
        <label for="argument" class="font-black">{{ name }}{{ currentPhase === 1 ? '를' : '을' }} 작성해 주세요.</label>
        <span class="text-xs font-bold text-olive-700" aria-live="polite">
            {{ currentRoom.game.opponentSubmitted ? '상대방이 제출했어요.' : '상대방이 작성 중이에요.' }}
        </span>
    </div>
    <textarea id="argument" ref="input" v-model="chatInput" rows="4" maxlength="500" enterkeyhint="send" :disabled="isLocked" @keydown.enter="onEnter"
              :placeholder="phaseInputPlaceholder" class="field resize-none bg-white placeholder:text-beige-600"></textarea>
    <p class="text-xs leading-relaxed text-beige-700">제출한 내용은 상대방과 동시에 공개되며, 제출 후에는 수정할 수 없어요.</p>
    <div class="flex items-center justify-between">
        <span class="text-xs tabular-nums text-beige-700">{{ chatInput.length }} / 500<span class="hidden sm:inline"> · Enter로 제출, Shift+Enter로 줄바꿈</span></span>
        <button type="submit" class="btn btn-md btn-primary rounded-xl"
                :disabled="isLocked || !chatInput.trim()">제출하기</button>
    </div>
</form>
</template>
