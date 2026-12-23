<script setup>
import { ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import PolaroidFront from './PolaroidFront.vue'
import { useCardStore } from '../stores/cards.js'

const { selectedCardDetail } = storeToRefs(useCardStore())

// 앞면은 사진과 점수, 뒷면은 그날의 의견과 요약입니다. 카드를 열 때는 항상 앞면부터 보여 줍니다.
const flipped = ref(false)
watch(selectedCardDetail, (card) => { if (card) flipped.value = false })

const sections = [
  { key: 'step1Argument', label: '내 핵심 근거', empty: '제출하지 않았어요.' },
  { key: 'step2AiSummary', label: '자유토론 AI 요약', empty: '요약이 없어요.' },
  { key: 'step3Closing', label: '내 최후 변론', empty: '제출하지 않았어요.' },
]
</script>

<template>
<Transition name="modal">
<div v-if="selectedCardDetail" @click.self="selectedCardDetail = null" @keydown.esc="selectedCardDetail = null" class="modal-backdrop">
    <div class="polaroid-stage w-full" role="dialog" aria-modal="true" aria-label="승리 카드">
        <div :class="{ 'is-flipped': flipped }" class="polaroid-card cursor-pointer" @click="flipped = !flipped">
            <div class="polaroid-face" :inert="flipped">
                <PolaroidFront :card="selectedCardDetail" />
            </div>

            <div class="polaroid-face polaroid-back flex flex-col rounded-md border border-beige-200 bg-beige-50 p-5 shadow-lift" :inert="!flipped">
                <p class="line-clamp-2 border-b border-beige-300 pb-3 text-sm font-extrabold leading-snug text-beige-900">{{ selectedCardDetail.claim }}</p>
                <dl class="min-h-0 flex-1 space-y-4 overflow-y-auto pt-4" tabindex="0" aria-label="내 의견과 요약">
                    <div v-for="s in sections" :key="s.key">
                        <dt class="text-xs font-extrabold text-olive-700">{{ s.label }}</dt>
                        <dd :class="selectedCardDetail[s.key] ? 'text-beige-900' : 'text-beige-600'" class="mt-1 whitespace-pre-line break-words text-sm leading-relaxed">{{ selectedCardDetail[s.key] || s.empty }}</dd>
                    </div>
                </dl>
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
.polaroid-stage {
    max-width: min(23rem, max(15rem, calc(100dvh - 15rem)));
    perspective: 1400px;
}
.polaroid-card {
    position: relative;
    transform-style: preserve-3d;
    transition: transform 0.6s cubic-bezier(0.3, 0.7, 0.2, 1);
}
.polaroid-card.is-flipped,
.polaroid-back {
    transform: rotateY(180deg);
}
.polaroid-face {
    backface-visibility: hidden;
    -webkit-backface-visibility: hidden;
}
.polaroid-back {
    position: absolute;
    inset: 0;
}
@media (prefers-reduced-motion: reduce) {
    .polaroid-card { transition: none; }
}
</style>
