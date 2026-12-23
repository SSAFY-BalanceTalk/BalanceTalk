<script setup>
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import ClaimArt from './ClaimArt.vue'
import { useAuthStore } from '../stores/auth.js'
import { useBattleStore } from '../stores/battle.js'

const { currentUser } = storeToRefs(useAuthStore())
const { battleTopic, topicImages, currentRoom, mySide, opponentSide, opponentName } = storeToRefs(useBattleStore())

// A/B 배정과 관계없이 상대는 왼쪽, 나는 오른쪽에 둡니다.
const cards = computed(() => [
  { side: opponentSide.value, mine: false, label: '상대 주장', name: opponentName.value },
  { side: mySide.value, mine: true, label: '나의 주장', name: currentUser.value.nickname },
].map(card => ({ ...card, claim: battleTopic.value[`side${card.side}`] ?? '' })))

// 두 카드의 글자 크기가 같도록 더 긴 주장에 맞춥니다.
const claimSize = computed(() => {
  const length = Math.max(...cards.value.map(card => card.claim.length))
  if (length <= 8) return 'text-lg sm:text-2xl'
  if (length <= 20) return 'text-sm sm:text-lg'
  return 'text-xs sm:text-base'
})
</script>

<template>
<section aria-label="두 사람의 주장"
         class="grid grid-cols-2 items-stretch gap-2 sm:grid-cols-[1fr_minmax(0,0.8fr)_1fr] sm:gap-4">
    <div class="col-span-2 row-start-1 flex min-w-0 flex-col items-center justify-center gap-0.5 text-center sm:col-span-1 sm:col-start-2">
        <h2 class="text-balance text-base font-black leading-snug sm:text-lg">{{ battleTopic.question }}</h2>
        <p v-if="battleTopic.assumptions" class="text-balance text-xs text-beige-700">{{ battleTopic.assumptions }}</p>
        <span class="note-vs hidden text-xl font-black italic text-beige-600 sm:block" aria-hidden="true">VS</span>
    </div>

    <div v-for="card in cards" :key="card.side"
         :class="card.mine
             ? 'flex-row-reverse border-tide-800 bg-tide-800 text-right text-white ring-2 ring-tide-200 sm:col-start-3 sm:ring-4'
             : 'border-beige-300 bg-beige-100 text-beige-900 sm:col-start-1'"
         class="sketch flex min-w-0 items-center gap-2.5 rounded-2xl border p-2 sm:row-start-1 sm:gap-4 sm:p-3">
        <div class="h-12 w-12 shrink-0 overflow-hidden rounded-xl sm:h-20 sm:w-20">
            <ClaimArt :text="card.claim" :category="currentRoom.category" :side="card.side" :image-url="topicImages[card.side]" />
        </div>
        <div class="min-w-0 flex-1">
            <p :class="card.mine ? 'text-tide-100' : 'text-beige-700'" class="truncate text-xs font-bold">
                {{ card.label }}<span class="hidden sm:inline"> · {{ card.name }}</span>
            </p>
            <p :class="claimSize" class="text-balance font-black leading-snug [overflow-wrap:anywhere]">{{ card.claim }}</p>
        </div>
    </div>
</section>
</template>
