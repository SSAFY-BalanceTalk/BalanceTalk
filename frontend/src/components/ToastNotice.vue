<script setup>
import { storeToRefs } from 'pinia'
import { useUiStore } from '../stores/ui.js'

const { toastMessage } = storeToRefs(useUiStore())
</script>

<template>
<Transition name="toast">
<div
    v-if="toastMessage"
    role="status"
    class="fixed bottom-6 left-1/2 z-[60] max-w-[calc(100vw-2rem)] -translate-x-1/2 rounded-full bg-beige-900 px-5 py-3 text-sm font-semibold text-beige-50 shadow-lift">
    {{ toastMessage }}
</div>
</Transition>
</template>
