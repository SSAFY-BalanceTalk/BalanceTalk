<script setup>
import { onBeforeUnmount, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useBattleStore } from '../stores/battle.js'

// 자유토론에서 최후 변론으로 넘어가는 순간에만 잠깐 띄웁니다. 입력을 막지 않도록 클릭은 통과시킵니다.
const NOTICE_MS = 2200
const { currentPhase, battleTopic, mySide } = storeToRefs(useBattleStore())
const isOpen = ref(false)
let timer = null

watch(currentPhase, (phase, previous) => {
  clearTimeout(timer)
  isOpen.value = previous === 2 && phase === 3
  if (isOpen.value) timer = setTimeout(() => { isOpen.value = false }, NOTICE_MS)
})
onBeforeUnmount(() => clearTimeout(timer))
</script>

<template>
<Transition name="modal">
<div v-if="isOpen" role="status" class="modal-backdrop pointer-events-none">
    <div class="modal-panel flex max-w-lg flex-col items-center gap-2 px-6 py-9 text-center">
        <p class="text-sm font-bold text-beige-700">자유토론이 끝났어요</p>
        <p class="text-balance text-2xl font-black leading-snug sm:text-3xl">이제 최후 변론을 작성해 주세요</p>
        <p class="mt-2 rounded-2xl bg-tide-800 px-5 py-2 font-bold text-white [overflow-wrap:anywhere]">나의 입장 · {{ battleTopic[`side${mySide}`] }}</p>
    </div>
</div>
</Transition>
</template>
