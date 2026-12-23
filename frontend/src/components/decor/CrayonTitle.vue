<script setup>
// 제목을 낱말마다 다른 크레용으로 칠합니다.
defineProps({ text: { type: String, required: true } })
</script>
<template><span class="crayon-title"><template v-for="(w, i) in text.split(' ')" :key="i"><span class="crayon" :class="'crayon-' + (i % 4)">{{ w }}</span>{{ ' ' }}</template></span></template>
