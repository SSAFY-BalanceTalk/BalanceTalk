<script setup>
// 3단계부터 보여 주는 자유토론 AI 한 줄 요약
defineProps({
  text: { type: String, required: true },
})
</script>

<template>
<div class="space-y-1">
    <p class="text-[10px] font-black tracking-wide text-olive-700">🤖 AI 요약</p>
    <p class="rounded-lg border border-olive-100 bg-olive-50 p-2.5 text-xs font-medium leading-relaxed text-beige-900" aria-live="polite">{{ text }}</p>
</div>
</template>
