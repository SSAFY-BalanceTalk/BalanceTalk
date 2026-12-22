<script setup>
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import ClaimArt from './ClaimArt.vue'
import { useBattleStore } from '../stores/battle.js'

const battle = useBattleStore()
const { battleTopic, topicImages, currentRoom, mySide } = storeToRefs(battle)

// 늦게 들어오거나 새로고침해도 서버 시각에 맞는 장면부터 이어지도록, 처음 한 번만 읽어 애니메이션을 앞당깁니다.
const elapsed = `${-battle.revealElapsed}ms`

const cards = computed(() => ['A', 'B'].map(side => ({
  side,
  claim: battleTopic.value[`side${side}`],
  image: topicImages.value[side],
  owner: mySide.value === side ? '나' : '상대',
})))
</script>

<template>
<section class="reveal" :style="{ '--elapsed': elapsed }" aria-label="주제 공개">
    <div class="reveal-half reveal-half-a"></div>
    <div class="reveal-half reveal-half-b"></div>

    <h2 class="reveal-question">{{ battleTopic.question }}</h2>

    <div class="reveal-stage">
        <article v-for="card in cards" :key="card.side" class="reveal-card" :class="card.side === 'A' ? 'reveal-card-a' : 'reveal-card-b'">
            <div class="aspect-square w-full overflow-hidden">
                <ClaimArt :text="card.claim" :category="currentRoom.category" :side="card.side" :image-url="card.image" />
            </div>
            <div class="flex flex-1 flex-col items-start gap-1.5 p-3 sm:p-4">
                <span class="badge text-white" :class="card.side === 'A' ? 'bg-tide-600' : 'bg-clay-600'">{{ card.side }} · {{ card.owner }}</span>
                <p class="text-sm font-black leading-snug text-beige-900 sm:text-xl">{{ card.claim }}</p>
            </div>
        </article>

        <div class="reveal-center" aria-hidden="true">
            <span class="reveal-ring"></span>
            <span class="reveal-vs">VS</span>
        </div>
    </div>

    <div class="reveal-flash" aria-hidden="true"></div>
</section>
</template>

<style scoped>
/* 장면 순서: 0~0.6초 카드 돌진 → 0.6초 충돌(번쩍임·흔들림·VS) → 1.1초 질문 → 4초까지 유지 */
.reveal {
    @apply fixed inset-0 z-50 flex flex-col items-center justify-center gap-6 overflow-hidden bg-beige-900 px-4 sm:gap-10;
}

/* 비스듬히 갈라진 배경 */
.reveal-half {
    @apply absolute inset-0;
    animation: 0.45s cubic-bezier(0.2, 0.8, 0.2, 1) var(--elapsed) both;
}
.reveal-half-a {
    @apply bg-tide-800;
    clip-path: polygon(0 0, 58% 0, 42% 100%, 0 100%);
    animation-name: from-left;
}
.reveal-half-b {
    @apply bg-clay-800;
    clip-path: polygon(58% 0, 100% 0, 100% 100%, 42% 100%);
    animation-name: from-right;
}

.reveal-question {
    @apply relative max-w-3xl text-center text-xl font-black leading-snug text-beige-50 sm:text-4xl;
    animation: question-in 0.4s ease-out calc(1.1s + var(--elapsed)) both;
}

.reveal-stage {
    @apply relative flex w-full max-w-3xl items-stretch justify-center gap-4 sm:gap-10;
    animation: shake 0.4s linear calc(0.6s + var(--elapsed)) both;
}
.reveal-card {
    @apply flex w-1/2 flex-col overflow-hidden rounded-2xl border-4 bg-beige-50 shadow-lift;
    /* 낮은 화면에서도 질문과 주장이 함께 보이도록 높이에 맞춰 줄입니다. */
    max-width: min(20rem, 46vh);
    animation: 1s linear var(--elapsed) both;
}
.reveal-card-a {
    @apply border-tide-500;
    transform: rotate(-3deg);
    animation-name: clash-a;
}
.reveal-card-b {
    @apply border-clay-500;
    transform: rotate(3deg);
    animation-name: clash-b;
}

.reveal-center {
    @apply pointer-events-none absolute inset-0 flex items-center justify-center;
}
.reveal-vs {
    @apply text-7xl font-black italic text-beige-50 sm:text-9xl;
    -webkit-text-stroke: 0.09em theme('colors.beige.900');
    paint-order: stroke fill;
    animation: stamp 0.35s cubic-bezier(0.2, 0.9, 0.3, 1) calc(0.6s + var(--elapsed)) both;
}
.reveal-ring {
    @apply absolute h-40 w-40 rounded-full border-8 border-beige-50 opacity-0;
    animation: ring 0.6s ease-out calc(0.6s + var(--elapsed));
}
.reveal-flash {
    @apply pointer-events-none absolute inset-0 bg-beige-50 opacity-0;
    animation: flash 0.35s ease-out calc(0.6s + var(--elapsed)) both;
}

@keyframes from-left { from { transform: translateX(-100%); } }
@keyframes from-right { from { transform: translateX(100%); } }

/* 60%에서 부딪힌 뒤 튕겨 나와 제자리에 섭니다. */
@keyframes clash-a {
    0% { transform: translateX(-100vw) rotate(-14deg); animation-timing-function: cubic-bezier(0.6, 0, 0.9, 0.6); }
    60% { transform: translateX(8%) rotate(4deg); animation-timing-function: ease-out; }
    78% { transform: translateX(-7%) rotate(-6deg); animation-timing-function: ease-in-out; }
    100% { transform: rotate(-3deg); }
}
@keyframes clash-b {
    0% { transform: translateX(100vw) rotate(14deg); animation-timing-function: cubic-bezier(0.6, 0, 0.9, 0.6); }
    60% { transform: translateX(-8%) rotate(-4deg); animation-timing-function: ease-out; }
    78% { transform: translateX(7%) rotate(6deg); animation-timing-function: ease-in-out; }
    100% { transform: rotate(3deg); }
}
@keyframes stamp {
    0% { opacity: 0; transform: scale(4) rotate(-12deg); }
    70% { opacity: 1; transform: scale(0.9); }
    100% { opacity: 1; transform: scale(1); }
}
@keyframes ring {
    0% { opacity: 0.9; transform: scale(0.3); }
    100% { opacity: 0; transform: scale(4); }
}
@keyframes flash {
    0% { opacity: 0; }
    15% { opacity: 0.75; }
    100% { opacity: 0; }
}
@keyframes shake {
    0%, 100% { transform: translate(0, 0); }
    15% { transform: translate(-10px, 6px); }
    30% { transform: translate(9px, -7px); }
    50% { transform: translate(-6px, -4px); }
    70% { transform: translate(4px, 3px); }
}
@keyframes question-in {
    from { opacity: 0; transform: translateY(-16px); }
}

/* 끝나면 배틀 화면 위에서 사라집니다. */
.reveal-leave-active {
    transition: opacity 0.3s ease;
}
.reveal-leave-to {
    opacity: 0;
}

/* 움직임 줄이기 설정이면 완성된 장면만 보여 줍니다. */
@media (prefers-reduced-motion: reduce) {
    .reveal,
    .reveal * {
        animation: none;
    }
}
</style>
