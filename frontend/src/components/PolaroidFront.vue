<script setup>
import { computed } from 'vue'
import ClaimArt from './ClaimArt.vue'
import { useLobbyStore } from '../stores/lobby.js'
import { getRarity } from '../utils/claimArt.js'

// 승리 카드의 앞면. 정사각형 사진 아래에 넓은 여백을 둔 폴라로이드 모양이고, 크기는 부모의 너비를 따릅니다.
const props = defineProps({ card: { type: Object, required: true } })

const { getCategoryLabel } = useLobbyStore()
const rarity = computed(() => getRarity(props.card.score))

const frameClass = {
  legend: 'border-[#C9A227] bg-gradient-to-b from-[#FFF4D2] to-white',
  rare: 'border-[#A7B3BD] bg-gradient-to-b from-[#EEF2F5] to-white',
  normal: 'border-beige-200 bg-white',
}
const rarityBadge = {
  legend: 'bg-[#8A6D12] text-white',
  rare: 'bg-[#5F6D79] text-white',
  normal: 'bg-beige-200 text-beige-700',
}
</script>

<template>
<div :class="frameClass[rarity.key]" class="flex h-full flex-col rounded-md border p-3 text-left shadow-lift">
    <div class="relative aspect-square overflow-hidden rounded-sm bg-beige-200">
        <ClaimArt :text="card.claim" :category="card.category" :image-url="card.imageUrl" />
        <div v-if="rarity.key !== 'normal'" :class="'holo-' + rarity.key" class="holo pointer-events-none absolute inset-0"></div>
        <span class="badge absolute left-2.5 top-2.5 bg-beige-900/75 text-beige-50 backdrop-blur-sm">{{ getCategoryLabel(card.category) }}</span>
        <span class="absolute right-2.5 top-2.5 flex h-12 w-12 flex-col items-center justify-center rounded-full bg-olive-600 text-white shadow-card ring-2 ring-white">
            <span class="text-[9px] font-bold leading-none">AI</span>
            <span class="text-base font-black leading-tight">{{ card.score }}</span>
        </span>
    </div>

    <div class="flex flex-1 flex-col justify-between gap-4 px-1 pb-1 pt-4">
        <div>
            <p class="line-clamp-2 text-lg font-extrabold leading-snug tracking-tight text-beige-900">{{ card.claim }}</p>
            <p class="mt-1 line-clamp-1 text-xs text-beige-600"><span class="font-black italic">VS</span> {{ card.opponentClaim }}</p>
        </div>
        <div class="flex items-center justify-between text-[11px] font-semibold text-beige-600">
            <span class="flex items-center gap-1.5">
                <span :class="rarityBadge[rarity.key]" class="rounded px-1.5 py-px text-[10px] font-black">{{ rarity.label }}</span>
                {{ card.acquiredAt }}
            </span>
            <span class="font-bold tabular-nums text-beige-700">No.{{ String(card.id).padStart(3, '0') }}</span>
        </div>
    </div>
</div>
</template>
