<script setup>
import { computed, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import ClaimArt from './ClaimArt.vue'
import TopicForm from './TopicForm.vue'
import { useLobbyStore } from '../stores/lobby.js'

// 등록된 주제 목록. 변경과 삭제 요청은 AdminTopicsView가 보냅니다.
defineProps({ busy: { type: Boolean, default: false } })
const emit = defineEmits(['update', 'remove'])
const openId = defineModel('openId', { default: null }) // 펼쳐서 수정 중인 주제

const { categories, topics, isTopicsLoaded } = storeToRefs(useLobbyStore())
const category = ref('all')
const search = ref('')
const confirmId = ref(null) // 삭제할지 한 번 더 묻는 중인 주제

const shown = computed(() => {
  const word = search.value.trim().toLowerCase()
  return categories.value
    .filter((c) => c.apiId && (category.value === 'all' || category.value === c.id))
    .flatMap((c) => (topics.value[c.id] ?? []).map((topic) => ({ ...topic, category: c })))
    .filter((t) => [t.question, t.sideA, t.sideB].some((text) => text.toLowerCase().includes(word)))
})

watch([category, search], () => {
  openId.value = null
  confirmId.value = null
})

const toggle = (id) => {
  openId.value = openId.value === id ? null : id
  confirmId.value = null
}
</script>

<template>
<div>
    <div class="flex flex-wrap gap-1.5">
        <button
            v-for="cat in categories"
            :key="cat.id"
            type="button"
            :aria-pressed="category === cat.id"
            @click="category = cat.id"
            :class="category === cat.id
                ? 'border-olive-600 bg-olive-50 text-olive-800'
                : 'border-beige-300 bg-white/60 text-beige-700 hover:border-beige-400'"
            class="h-8 rounded-full border px-3 text-xs font-bold transition">
            {{ cat.label }}
        </button>
    </div>
    <input v-model="search" type="search" aria-label="주제 검색" placeholder="질문이나 입장으로 찾기" class="field mt-3">

    <p v-if="!shown.length" class="mt-4 rounded-3xl border border-dashed border-beige-300 bg-beige-100/50 px-6 py-14 text-center text-sm text-beige-600">
        {{ isTopicsLoaded ? '조건에 맞는 주제가 없어요.' : '주제를 불러오는 중이에요.' }}
    </p>

    <ul class="mt-4 space-y-3">
        <li v-for="item in shown" :key="item.id" class="surface p-4">
            <div class="flex items-center gap-3">
                <div class="flex shrink-0 gap-1">
                    <div v-for="side in ['A', 'B']" :key="side" class="h-12 w-12 overflow-hidden rounded-lg border border-beige-300">
                        <ClaimArt :text="item[`side${side}`]" :category="item.category.id" :image-url="item[`side${side}ImageUrl`]" />
                    </div>
                </div>
                <div class="min-w-0 flex-1">
                    <p class="text-[11px] font-bold text-beige-500">{{ item.category.label }}</p>
                    <p class="break-words text-sm font-extrabold text-beige-900">{{ item.question }}</p>
                    <p class="mt-0.5 break-words text-xs text-beige-700">{{ item.sideA }} <b class="italic">VS</b> {{ item.sideB }}</p>
                    <p v-if="item.assumptions" class="mt-0.5 break-words text-[11px] text-beige-600">전제: {{ item.assumptions }}</p>
                </div>
            </div>

            <div class="mt-3 flex flex-wrap items-center justify-end gap-1.5">
                <template v-if="confirmId === item.id">
                    <span class="mr-auto text-xs font-bold text-clay-700">삭제하면 새 게임에 나오지 않아요. 삭제할까요?</span>
                    <button type="button" :disabled="busy" @click="confirmId = null" class="btn btn-sm btn-ghost">취소</button>
                    <button type="button" :disabled="busy" @click="emit('remove', item.id)" class="btn btn-sm btn-dark">삭제하기</button>
                </template>
                <template v-else>
                    <button type="button" :aria-expanded="openId === item.id" @click="toggle(item.id)" class="btn btn-sm btn-outline">
                        {{ openId === item.id ? '접기' : '수정' }}
                    </button>
                    <button type="button" @click="confirmId = item.id" class="btn btn-sm btn-ghost">삭제</button>
                </template>
            </div>

            <div v-if="openId === item.id" class="mt-4 border-t border-beige-200 pt-5">
                <TopicForm :topic="item" submit-label="변경 내용 저장하기" :busy="busy" @submit="emit('update', item.id, $event)" />
            </div>
        </li>
    </ul>
</div>
</template>
