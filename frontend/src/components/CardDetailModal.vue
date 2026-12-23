<script setup>
import { ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import TradingCard from './TradingCard.vue'
import { useCardStore } from '../stores/cards.js'

const { selectedCardDetail } = storeToRefs(useCardStore())

// 카드를 열 때는 항상 앞면부터 보여 줍니다.
const flipped = ref(false)
watch(selectedCardDetail, (card) => { if (card) flipped.value = false })
</script>

<template>
<Transition name="modal">
<div v-if="selectedCardDetail" @click.self="selectedCardDetail = null" @keydown.esc="selectedCardDetail = null" class="modal-backdrop">
    <div class="flip-stage w-full" role="dialog" aria-modal="true" aria-label="승리 카드">
        <div :class="{ 'is-flipped': flipped }" class="flip-card cursor-pointer" @click="flipped = !flipped">
            <div class="flip-face" :inert="flipped">
                <TradingCard :card="selectedCardDetail" />
            </div>
            <div class="flip-face flip-back" :inert="!flipped">
                <TradingCard :card="selectedCardDetail" back />
            </div>
        </div>

        <div class="mt-4 flex gap-2">
            <button type="button" @click="selectedCardDetail = null" class="btn btn-lg btn-outline flex-1 rounded-xl">닫기</button>
            <button type="button" @click="flipped = !flipped" class="btn btn-lg btn-primary flex-[2] rounded-xl">{{ flipped ? '앞면 보기' : '뒷면 보기' }}</button>
        </div>
    </div>
</div>
</Transition>
</template>

<style scoped>
/* 낮은 화면에서도 카드와 버튼이 함께 보이도록 너비를 화면 높이에 맞춰 줄입니다. */
.flip-stage {
    max-width: min(23rem, max(15rem, calc((100dvh - 7rem) * 63 / 88)));
    perspective: 1400px;
}
.flip-card {
    position: relative;
    transform-style: preserve-3d;
    transition: transform 0.6s cubic-bezier(0.3, 0.7, 0.2, 1);
}
.flip-card.is-flipped,
.flip-back {
    transform: rotateY(180deg);
}
.flip-face {
    backface-visibility: hidden;
    -webkit-backface-visibility: hidden;
}
.flip-back {
    position: absolute;
    inset: 0;
}
@media (prefers-reduced-motion: reduce) {
    .flip-card { transition: none; }
}
</style>
