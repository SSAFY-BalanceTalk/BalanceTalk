<script setup>
// 3단계에서 보여 주는 AI 한 줄 요약. 기다리는 중·실패·완료 상태를 모두 그립니다.
defineProps({
  status: { type: String, required: true }, // idle | loading | done | error
  text: { type: String, default: '' },
})
defineEmits(['retry'])
</script>

<template>
<div class="space-y-1">
    <p class="text-[10px] font-black tracking-wide text-olive-700">🤖 AI 요약</p>
    <div class="rounded-lg border border-olive-100 bg-olive-50 p-2.5 text-xs font-medium leading-relaxed text-beige-900" aria-live="polite">
        <template v-if="status === 'loading'">
            <p class="animate-pulse text-olive-700">자유토론을 요약하고 있어요...</p>
            <div class="mt-2 h-2 w-full animate-pulse rounded bg-olive-100"></div>
            <div class="mt-1.5 h-2 w-2/3 animate-pulse rounded bg-olive-100"></div>
        </template>
        <template v-else-if="status === 'error'">
            <p class="text-beige-700">요약을 만들지 못했어요.</p>
            <button @click="$emit('retry')" class="mt-1 font-bold text-olive-700 underline">다시 시도</button>
        </template>
        <template v-else>{{ text }}</template>
    </div>
</div>
</template>
