<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import TradingCard from './TradingCard.vue'
import { useCardStore } from '../stores/cards.js'
import { getNextRarity } from '../utils/cardStack.js'

const { selectedStack } = storeToRefs(useCardStore())

const flipped = ref(false)
const index = ref(0)
const direction = ref('next')
const dialog = ref(null)

const count = computed(() => selectedStack.value?.length ?? 0)
const card = computed(() => selectedStack.value?.[index.value])
const nextRarity = computed(() => getNextRarity(count.value))

// 묶음을 열 때는 항상 최근 카드의 앞면부터 보여 주고, 닫으면 눌렀던 카드로 포커스를 돌려줍니다.
let opener = null
watch(selectedStack, async (stack) => {
  if (!stack) return opener?.focus({ preventScroll: true })
  opener = document.activeElement
  flipped.value = false
  index.value = 0
  await nextTick()
  dialog.value?.focus()
})

// 끝에서 넘기면 처음으로 돌아옵니다. 뒤집은 상태는 그대로 두어 의견끼리 이어서 볼 수 있습니다.
const move = (step) => {
  if (count.value < 2) return
  direction.value = step > 0 ? 'next' : 'prev'
  index.value = (index.value + step + count.value) % count.value
}

// 옆으로 밀면 넘기고, 그냥 누르면 뒤집습니다.
const SWIPE_DISTANCE = 40
let startX = null
let swiped = false
const onPointerDown = (event) => { startX = event.clientX; swiped = false }
const onPointerUp = (event) => {
  if (startX === null) return
  const distance = event.clientX - startX
  startX = null
  if (Math.abs(distance) < SWIPE_DISTANCE) return
  swiped = true
  move(distance < 0 ? 1 : -1)
}
const flip = () => { if (!swiped) flipped.value = !flipped.value }
</script>

<template>
<Transition name="modal">
<div v-if="card" @click.self="selectedStack = null" @keydown.esc="selectedStack = null" @keydown.left="move(-1)" @keydown.right="move(1)" class="modal-backdrop">
    <div ref="dialog" class="flip-stage w-full outline-none" role="dialog" aria-modal="true" aria-label="승리 카드" tabindex="-1">
        <div class="swipe-area" @pointerdown="onPointerDown" @pointerup="onPointerUp" @pointercancel="startX = null" @dragstart.prevent>
            <Transition :name="'slide-' + direction">
                <div :key="card.id" :class="{ 'is-flipped': flipped }" class="flip-card cursor-pointer" @click="flip">
                    <div class="flip-face" :inert="flipped">
                        <TradingCard :card="card" :count="count" />
                    </div>
                    <div class="flip-face flip-back" :inert="!flipped">
                        <TradingCard :card="card" :count="count" back />
                    </div>
                </div>
            </Transition>
        </div>

        <div v-if="count > 1" class="mt-3 flex items-center justify-between text-white">
            <button type="button" @click="move(-1)" aria-label="이전 카드" class="nav-button">‹</button>
            <p class="text-sm font-extrabold tabular-nums" aria-live="polite">{{ index + 1 }} / {{ count }}</p>
            <button type="button" @click="move(1)" aria-label="다음 카드" class="nav-button">›</button>
        </div>
        <p v-if="nextRarity" class="mt-2 text-center text-xs font-bold text-white">{{ nextRarity.left }}장 더 모으면 {{ nextRarity.label }}</p>

        <div class="mt-3 flex gap-2">
            <button type="button" @click="selectedStack = null" class="btn btn-lg btn-outline flex-1 rounded-xl">닫기</button>
            <button type="button" @click="flipped = !flipped" class="btn btn-lg btn-primary flex-[2] rounded-xl">{{ flipped ? '앞면 보기' : '뒷면 보기' }}</button>
        </div>
    </div>
</div>
</Transition>
</template>

<style scoped>
/* 낮은 화면에서도 카드와 버튼이 함께 보이도록 너비를 화면 높이에 맞춰 줄입니다. */
.flip-stage {
    max-width: min(23rem, max(13rem, calc((100dvh - 12rem) * 63 / 88)));
}
.swipe-area {
    position: relative;
    perspective: 1400px;
    touch-action: pan-y;
    user-select: none;
}
.nav-button {
    display: grid;
    place-items: center;
    width: 2.75rem;
    height: 2.75rem;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.2);
    font-size: 1.75rem;
    line-height: 1;
}
.nav-button:hover { background: rgba(255, 255, 255, 0.35); }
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

/* 넘기기: 카드 회전(transform)과 겹치지 않도록 translate로 옮깁니다. */
.slide-next-enter-active, .slide-next-leave-active,
.slide-prev-enter-active, .slide-prev-leave-active {
    transition: translate 0.25s ease-out, opacity 0.25s ease-out;
}
.slide-next-leave-active, .slide-prev-leave-active {
    position: absolute;
    inset: 0;
}
.slide-next-enter-from, .slide-prev-leave-to { translate: 4rem 0; opacity: 0; }
.slide-next-leave-to, .slide-prev-enter-from { translate: -4rem 0; opacity: 0; }

@media (prefers-reduced-motion: reduce) {
    .flip-card,
    .slide-next-enter-active, .slide-next-leave-active,
    .slide-prev-enter-active, .slide-prev-leave-active { transition: none; }
}
</style>
