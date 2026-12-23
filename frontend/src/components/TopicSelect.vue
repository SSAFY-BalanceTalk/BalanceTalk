<script setup>
import { computed, nextTick, onBeforeUnmount, ref } from 'vue'

// 주제 드롭다운. 펼친 목록은 popover라서 스크롤되는 창 안에서도 잘리지 않고, 바깥을 누르거나 Esc를 누르면 닫힙니다.
const props = defineProps({ topics: { type: Array, required: true } })
const selectedId = defineModel({ default: null })

const selected = computed(() => props.topics.find(t => t.id === selectedId.value))
const trigger = ref(null)
const list = ref(null)
const isOpen = ref(false)
const position = ref({})

const GAP = 6
const MAX_HEIGHT = 288

// 아래 공간이 모자라고 위가 더 넓으면 위로 펼칩니다.
const place = () => {
  const box = trigger.value.getBoundingClientRect()
  const below = window.innerHeight - box.bottom - GAP * 2
  const above = box.top - GAP * 2
  const upward = below < Math.min(MAX_HEIGHT, above)
  position.value = {
    left: `${box.left}px`,
    width: `${box.width}px`,
    maxHeight: `${Math.min(MAX_HEIGHT, upward ? above : below)}px`,
    top: upward ? 'auto' : `${box.bottom + GAP}px`,
    bottom: upward ? `${window.innerHeight - box.top + GAP}px` : 'auto',
  }
}

const stopFollowing = () => {
  window.removeEventListener('resize', place)
  window.removeEventListener('scroll', place, true)
}
onBeforeUnmount(stopFollowing)

// 그려지기 전에 자리를 잡아야 목록이 엉뚱한 곳에 잠깐 보이지 않습니다.
const onBeforeToggle = (event) => { if (event.newState === 'open') place() }

const options = () => [...list.value.querySelectorAll('[role=option]')]
const onToggle = async (event) => {
  isOpen.value = event.newState === 'open'
  stopFollowing()
  if (!isOpen.value) return
  window.addEventListener('resize', place)
  window.addEventListener('scroll', place, true)
  await nextTick()
  const items = options()
  ;(items.find(el => el.ariaSelected === 'true') ?? items[0])?.focus()
}

const move = (event) => {
  const items = options()
  const now = items.indexOf(document.activeElement)
  const next = { ArrowDown: now + 1, ArrowUp: now - 1, Home: 0, End: items.length - 1 }[event.key]
  if (next === undefined) return
  event.preventDefault()
  items[Math.max(0, Math.min(items.length - 1, next))]?.focus()
}

const choose = (id) => {
  selectedId.value = id
  list.value.hidePopover()
}
</script>

<template>
<div>
    <button
        ref="trigger"
        type="button"
        popovertarget="topic-options"
        aria-haspopup="listbox"
        :aria-expanded="isOpen"
        :aria-label="selected ? `주제: ${selected.sideA} VS ${selected.sideB}` : '주제 고르기'"
        :class="isOpen ? 'border-olive-600 ring-4 ring-olive-600/10' : 'border-beige-300 hover:border-beige-400'"
        class="flex h-11 w-full items-center gap-2 rounded-xl border bg-white/70 px-3 text-xs transition"
        @keydown.down.prevent="list.showPopover()">
        <template v-if="selected">
            <span class="min-w-0 flex-1 truncate text-left font-bold text-tide-800">{{ selected.sideA }}</span>
            <span class="shrink-0 text-[10px] font-black italic text-beige-600">VS</span>
            <span class="min-w-0 flex-1 truncate text-right font-bold text-clay-800">{{ selected.sideB }}</span>
        </template>
        <span v-else class="flex-1 text-left font-bold text-beige-600">주제를 골라 주세요</span>
        <svg :class="{ 'rotate-180': isOpen }" class="h-4 w-4 shrink-0 text-beige-600 transition" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M6 9l6 6 6-6" /></svg>
    </button>

    <div
        id="topic-options"
        ref="list"
        popover
        role="listbox"
        aria-label="주제 목록"
        :style="position"
        class="fixed m-0 space-y-1.5 overflow-y-auto rounded-2xl border border-beige-300 bg-beige-50 p-2 shadow-lift"
        @beforetoggle="onBeforeToggle"
        @toggle="onToggle"
        @keydown="move">
        <button
            v-for="topic in topics"
            :key="topic.id"
            type="button"
            role="option"
            :aria-selected="selectedId === topic.id"
            :class="selectedId === topic.id
                ? 'border-olive-600 bg-olive-50'
                : 'border-beige-200 bg-white/60 hover:border-beige-300'"
            class="flex w-full items-center gap-2 rounded-xl border px-3 py-2 text-xs transition focus-visible:ring-offset-0"
            @click="choose(topic.id)">
            <span
                :class="selectedId === topic.id ? 'border-olive-600 bg-olive-600' : 'border-beige-300 bg-white'"
                class="h-3.5 w-3.5 shrink-0 rounded-full border-2 ring-2 ring-inset ring-white"></span>
            <span class="min-w-0 flex-1 text-left font-bold text-tide-800">{{ topic.sideA }}</span>
            <span class="shrink-0 text-[10px] font-black italic text-beige-600">VS</span>
            <span class="min-w-0 flex-1 text-right font-bold text-clay-800">{{ topic.sideB }}</span>
        </button>
    </div>
</div>
</template>
