<script setup>
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import { useBattleStore } from '../stores/battle.js'

// 채팅 옆에서 한 사람의 핵심 근거, AI 요약, 최후 변론을 보여 줍니다.
const props = defineProps({ mine: { type: Boolean, default: false } })

const {
  currentRoom, currentPhase, mySide, opponentSide, openingArguments, closingArguments, aiMidSummary,
} = storeToRefs(useBattleStore())

const blocks = computed(() => {
  const key = `side${props.mine ? mySide.value : opponentSide.value}`
  const owner = props.mine ? '내' : '상대'
  const phase = currentPhase.value
  const submitted = props.mine && currentRoom.value.game?.myArgument
  const list = [{
    title: `${owner} 핵심 근거`,
    text: phase > 1 ? openingArguments.value[key] || '미제출'
      : submitted || (props.mine ? '아직 제출하지 않았어요. 제출하면 여기에 고정돼요.' : '두 사람이 모두 제출하면 공개돼요.'),
  }]
  if (phase >= 3 && aiMidSummary.value) list.push({ title: 'AI 요약', text: aiMidSummary.value[`${key}Summary`] })
  if (phase === 4) list.push({ title: `${owner} 최후 변론`, text: closingArguments.value[key] || '미제출' })
  else if (phase === 3 && submitted) list.push({ title: '내 최후 변론', text: submitted })
  return list
})
</script>

<template>
<aside :class="mine ? 'border-tide-800 bg-tide-800 text-white' : 'border-beige-300 bg-beige-100 text-beige-900'"
       class="sketch tape flex min-w-0 flex-col gap-4 rounded-2xl border p-3 shadow-card sm:p-4">
    <div v-for="block in blocks" :key="block.title" class="space-y-1.5">
        <h3 :class="mine ? 'text-tide-100' : 'text-beige-700'" class="text-xs font-extrabold">{{ block.title }}</h3>
        <p :class="mine ? 'bg-white/10' : 'bg-white/75'"
           class="whitespace-pre-wrap rounded-xl p-3 text-sm leading-relaxed [overflow-wrap:anywhere]">{{ block.text }}</p>
    </div>
</aside>
</template>
