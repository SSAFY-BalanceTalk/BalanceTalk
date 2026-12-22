<script setup>
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import { useBattleStore } from '../stores/battle.js'
import { useLobbyStore } from '../stores/lobby.js'

// 핵심 근거(1단계)와 최후 변론(3단계)을 한 번씩 제출하는 입력창
const lobby = useLobbyStore()
const { currentRoom, currentPhase, phaseTimeLeft, chatInput, phaseInputPlaceholder } = storeToRefs(useBattleStore())
const name = computed(() => currentPhase.value === 1 ? '핵심 근거' : '최후 변론')
</script>

<template>
<div v-if="currentRoom.game.myArgument" role="status" class="flex flex-col items-center gap-1 py-8 text-center">
    <span class="mb-2 flex h-11 w-11 items-center justify-center rounded-full bg-olive-600 text-white">
        <svg class="h-6 w-6" fill="none" stroke="currentColor" stroke-width="3.5" viewBox="0 0 24 24" aria-hidden="true"><path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7" /></svg>
    </span>
    <p class="text-lg font-black">{{ name }} 제출 완료</p>
    <p class="text-sm text-beige-700">{{ currentRoom.game.opponentSubmitted ? '곧 두 사람의 글이 공개돼요.' : '상대방의 제출을 기다리고 있어요.' }}</p>
</div>
<form v-else @submit.prevent="lobby.submitArgument(chatInput.trim())" class="space-y-2.5">
    <div class="flex flex-wrap items-center justify-between gap-x-3">
        <label for="argument" class="font-black">{{ name }}{{ currentPhase === 1 ? '를' : '을' }} 작성해 주세요.</label>
        <span class="text-xs font-bold text-olive-700" aria-live="polite">
            {{ currentRoom.game.opponentSubmitted ? '상대방이 제출했어요.' : '상대방이 작성 중이에요.' }}
        </span>
    </div>
    <textarea id="argument" v-model="chatInput" rows="4" maxlength="500" :disabled="lobby.busy || !phaseTimeLeft"
              :placeholder="phaseInputPlaceholder" class="field resize-none bg-white placeholder:text-beige-600"></textarea>
    <p class="text-xs leading-relaxed text-beige-700">제출한 내용은 상대방과 동시에 공개되며, 제출 후에는 수정할 수 없어요.</p>
    <div class="flex items-center justify-between">
        <span class="text-xs tabular-nums text-beige-700">{{ chatInput.length }} / 500</span>
        <button type="submit" class="btn btn-md btn-primary rounded-xl"
                :disabled="lobby.busy || !phaseTimeLeft || !chatInput.trim()">제출하기</button>
    </div>
</form>
</template>
