<script setup>
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import ClaimArt from './ClaimArt.vue'
import { useBattleStore } from '../stores/battle.js'

const battle = useBattleStore()
const { battleTopic, topicImages, currentRoom, mySide, opponentSide } = storeToRefs(battle)

// 늦게 들어오거나 새로고침해도 서버 시각에 맞는 장면부터 이어지도록, 처음 한 번만 읽어 애니메이션을 앞당깁니다.
const elapsed = `${-battle.revealElapsed}ms`

// A/B 배정과 관계없이 상대는 왼쪽, 나는 오른쪽에 둡니다.
const cards = computed(() => [
  { side: opponentSide.value, mine: false },
  { side: mySide.value, mine: true },
].map(card => ({
  ...card,
  claim: battleTopic.value[`side${card.side}`],
  image: topicImages.value[card.side],
})))
</script>

<template>
<section class="reveal note-reveal" :style="{ '--elapsed': elapsed }" aria-label="주제 공개">
    <div class="reveal-half reveal-half-opponent"></div>
    <div class="reveal-half reveal-half-mine"></div>

    <!-- 질문이 위로 비켜나면 같은 자리에 역할 안내가 나타나요 -->
    <div class="reveal-heading">
        <h2 class="reveal-question">{{ battleTopic.question }}</h2>
        <p class="reveal-role">당신이 맡은 입장은</p>
    </div>

    <div class="reveal-stage">
        <article v-for="card in cards" :key="card.side" class="reveal-card note-reveal-card" :class="card.mine ? 'reveal-card-mine' : 'reveal-card-opponent'">
            <div class="aspect-square w-full overflow-hidden">
                <ClaimArt :text="card.claim" :category="currentRoom.category" :side="card.side" :image-url="card.image" />
            </div>
            <div class="flex flex-1 flex-col items-start gap-1 p-3 sm:p-4">
                <p class="text-xs font-bold" :class="card.mine ? 'text-tide-100' : 'text-beige-700'">{{ card.mine ? '나의 주장' : '상대 주장' }}</p>
                <p class="text-sm font-black leading-snug sm:text-xl">{{ card.claim }}</p>
            </div>
        </article>

        <div class="reveal-center" aria-hidden="true">
            <span class="reveal-ring"></span>
            <span class="reveal-vs">VS</span>
        </div>
    </div>

    <p class="reveal-cheer">이 입장에서 상대방을 설득하세요!</p>

    <div class="reveal-flash" aria-hidden="true"></div>
</section>
</template>

<style scoped>
/* 장면 순서: 0~0.6초 카드 돌진 → 0.6초 충돌(번쩍임·흔들림·VS) → 1.1초 질문 → 2초 내 카드 강조 → 4초까지 유지
   각 요소의 기본 모습은 마지막 장면이고, 애니메이션이 그 앞 장면을 보여 줍니다. */
.reveal {
    @apply fixed inset-0 z-50 flex flex-col items-center justify-center gap-6 overflow-hidden bg-beige-900 px-4 sm:gap-10;
}

/* 비스듬히 갈라진 배경 */
.reveal-half {
    @apply absolute inset-0;
    animation: 0.45s cubic-bezier(0.2, 0.8, 0.2, 1) var(--elapsed) both;
}
.reveal-half-opponent {
    @apply bg-beige-700;
    clip-path: polygon(0 0, 58% 0, 42% 100%, 0 100%);
    animation-name: from-left;
}
.reveal-half-mine {
    @apply bg-tide-800;
    clip-path: polygon(58% 0, 100% 0, 100% 100%, 42% 100%);
    animation-name: from-right;
}

.reveal-heading {
    @apply relative grid w-full max-w-3xl items-end text-center;
}
.reveal-question {
    @apply col-start-1 row-start-1 text-xl font-black leading-snug text-beige-50 sm:text-4xl;
    transform: translateY(-3.25rem) scale(0.65);
    transform-origin: bottom;
    animation:
        question-in 0.4s ease-out calc(1.1s + var(--elapsed)) both,
        question-up 0.45s cubic-bezier(0.2, 0.8, 0.2, 1) calc(2s + var(--elapsed)) forwards;
}
.reveal-role {
    @apply col-start-1 row-start-1 text-2xl font-black leading-snug text-beige-50 sm:text-4xl;
    animation: rise-in 0.4s ease-out calc(2.1s + var(--elapsed)) both;
}
.reveal-cheer {
    @apply relative text-center text-base font-bold text-beige-50 sm:text-2xl;
    animation: rise-in 0.4s ease-out calc(2.4s + var(--elapsed)) both;
}

.reveal-stage {
    @apply relative flex w-full max-w-3xl items-stretch justify-center gap-4 sm:gap-10;
    animation: shake 0.4s linear calc(0.6s + var(--elapsed)) both;
}
.reveal-card {
    @apply flex w-1/2 flex-col overflow-hidden rounded-2xl border-4 shadow-lift;
    /* 낮은 화면에서도 질문과 주장이 함께 보이도록 높이에 맞춰 줄입니다. */
    max-width: min(20rem, 46vh);
}
.reveal-card-opponent {
    @apply border-beige-300 bg-beige-100 text-beige-900;
    transform: scale(0.8);
    filter: brightness(0.5);
    animation:
        clash-opponent 1s linear var(--elapsed) both,
        step-back 0.45s cubic-bezier(0.2, 0.8, 0.2, 1) calc(2s + var(--elapsed)) forwards;
}
.reveal-card-mine {
    @apply z-10 border-tide-200 bg-tide-800 text-white;
    transform: translateX(-4%) scale(1.1);
    animation:
        clash-mine 1s linear var(--elapsed) both,
        step-forward 0.45s cubic-bezier(0.2, 0.8, 0.2, 1) calc(2s + var(--elapsed)) forwards;
}

.reveal-center {
    @apply pointer-events-none absolute inset-0 z-20 flex items-center justify-center;
}
.reveal-vs {
    @apply text-7xl font-black italic text-beige-50 sm:text-9xl;
    -webkit-text-stroke: 0.09em theme('colors.beige.900');
    paint-order: stroke fill;
    opacity: 0;
    animation:
        stamp 0.35s cubic-bezier(0.2, 0.9, 0.3, 1) calc(0.6s + var(--elapsed)) both,
        stamp-out 0.25s ease-in calc(1.95s + var(--elapsed)) forwards;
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
@keyframes clash-opponent {
    0%, 100% { filter: brightness(1); }
    0% { transform: translateX(-100vw) rotate(-14deg); animation-timing-function: cubic-bezier(0.6, 0, 0.9, 0.6); }
    60% { transform: translateX(8%) rotate(4deg); animation-timing-function: ease-out; }
    78% { transform: translateX(-7%) rotate(-6deg); animation-timing-function: ease-in-out; }
    100% { transform: rotate(-3deg); }
}
@keyframes clash-mine {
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
@keyframes stamp-out {
    from { opacity: 1; transform: scale(1); }
    to { opacity: 0; transform: scale(1.4); }
}
@keyframes question-in {
    from { opacity: 0; transform: translateY(-16px); }
    to { opacity: 1; transform: none; }
}
@keyframes question-up {
    from { transform: none; }
    to { transform: translateY(-3.25rem) scale(0.65); }
}
@keyframes rise-in {
    from { opacity: 0; transform: translateY(16px); }
}
/* 부딪힌 자세에서 마지막 장면으로 갑니다. 앞 애니메이션이 멈춘 값을 덮도록 끝 모습도 적어 둡니다. */
@keyframes step-back {
    from { transform: rotate(-3deg); filter: brightness(1); }
    to { transform: scale(0.8); filter: brightness(0.5); }
}
@keyframes step-forward {
    from { transform: rotate(3deg); }
    to { transform: translateX(-4%) scale(1.1); }
}

/* 끝나면 배틀 화면 위에서 사라집니다. */
.reveal-leave-active {
    transition: opacity 0.3s ease;
}
.reveal-leave-to {
    opacity: 0;
}

/* 움직임 줄이기 설정이면 내 입장을 강조한 마지막 장면만 보여 줍니다. */
@media (prefers-reduced-motion: reduce) {
    .reveal,
    .reveal * {
        animation: none;
    }
}
</style>
