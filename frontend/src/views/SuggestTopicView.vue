<script setup>
import { onMounted, ref } from 'vue'
import TopicForm from '../components/TopicForm.vue'
import { fetchMySuggestions, suggestTopic, topicError } from '../api/topicSuggestion.js'
import { useUiStore } from '../stores/ui.js'

const ui = useUiStore()
const suggestions = ref([])
const busy = ref(false)
const formKey = ref(0) // 바꾸면 폼이 비워집니다

const STATUS = {
  PENDING: { label: '검토 중', class: 'bg-beige-200 text-beige-800' },
  APPROVED: { label: '등록됨', class: 'bg-olive-600 text-white' },
  REJECTED: { label: '거절됨', class: 'bg-clay-100 text-clay-700' },
}

const load = async () => {
  try {
    suggestions.value = await fetchMySuggestions()
  } catch (e) {
    if (e.response?.status !== 401) ui.showToast('내 제안을 불러오지 못했어요.')
  }
}
onMounted(load)

const submit = async (form) => {
  busy.value = true
  try {
    await suggestTopic(form)
    ui.showToast('제안을 보냈어요. 관리자가 확인하면 등록돼요.')
    formKey.value++
    await load()
  } catch (e) {
    if (e.response?.status !== 401) ui.showToast(topicError(e))
  } finally {
    busy.value = false
  }
}
</script>

<template>
<main class="mx-auto w-full max-w-2xl flex-1 space-y-10 px-4 py-8 sm:py-10">
    <section>
        <h2 class="text-2xl font-black tracking-tight">주제 제안하기</h2>
        <p class="mt-1 text-sm text-beige-600">토론하고 싶은 주제를 보내 주세요. 관리자가 확인한 뒤 등록해요.</p>
        <div class="surface mt-5 p-5 sm:p-7">
            <TopicForm :key="formKey" submit-label="제안 보내기" :busy="busy" @submit="submit" />
        </div>
    </section>

    <section v-if="suggestions.length">
        <h3 class="text-xl font-extrabold tracking-tight">내가 보낸 제안</h3>
        <ul class="mt-4 space-y-3">
            <li v-for="item in suggestions" :key="item.id" class="surface p-4">
                <div class="flex items-start justify-between gap-3">
                    <p class="min-w-0 break-words text-sm font-extrabold text-beige-900">{{ item.question }}</p>
                    <span :class="STATUS[item.status].class" class="badge shrink-0">{{ STATUS[item.status].label }}</span>
                </div>
                <p class="mt-1 break-words text-xs text-beige-700">{{ item.sideA }} <b class="italic">VS</b> {{ item.sideB }}</p>
                <p v-if="item.rejectReason" class="mt-2 break-words text-xs font-semibold text-clay-700">거절 사유: {{ item.rejectReason }}</p>
                <p class="mt-2 text-[11px] text-beige-500">{{ item.createdAt }}</p>
            </li>
        </ul>
    </section>
</main>
</template>
