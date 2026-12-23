<script setup>
import { onMounted, ref } from 'vue'
import TopicForm from '../components/TopicForm.vue'
import { approveSuggestion, createTopic, fetchPendingSuggestions, rejectSuggestion, topicError } from '../api/topicSuggestion.js'
import { useLobbyStore } from '../stores/lobby.js'
import { useUiStore } from '../stores/ui.js'

const ui = useUiStore()
const lobby = useLobbyStore()

const tab = ref('create') // create(주제 추가) | review(받은 제안)
const suggestions = ref([])
const openId = ref(null) // 펼쳐서 검토 중인 제안
const rejectReason = ref('')
const busy = ref(false)
const formKey = ref(0) // 바꾸면 추가 폼이 비워집니다

const load = async () => {
  try {
    suggestions.value = await fetchPendingSuggestions()
  } catch (e) {
    if (e.response?.status !== 401) ui.showToast(topicError(e))
  }
}
onMounted(load)

const toggle = (id) => {
  openId.value = openId.value === id ? null : id
  rejectReason.value = ''
}

const run = async (action, message) => {
  if (busy.value) return false
  busy.value = true
  try {
    await action()
    ui.showToast(message)
    return true
  } catch (e) {
    if (e.response?.status !== 401) ui.showToast(topicError(e))
    if (e.response?.status === 409) await load() // 다른 관리자가 먼저 처리한 제안
    return false
  } finally {
    busy.value = false
  }
}

const create = async (form) => {
  if (!await run(() => createTopic(form), '주제를 추가했어요.')) return
  formKey.value++
  lobby.loadTopicCatalog()
}
const approve = async (id, form) => {
  if (!await run(() => approveSuggestion(id, form), '제안을 주제로 등록했어요.')) return
  load()
  lobby.loadTopicCatalog()
}
const reject = async (id) => {
  if (await run(() => rejectSuggestion(id, rejectReason.value.trim()), '제안을 거절했어요.')) load()
}
</script>

<template>
<main class="mx-auto w-full max-w-2xl flex-1 px-4 py-8 sm:py-10">
    <h2 class="text-2xl font-black tracking-tight">주제 관리</h2>

    <div class="mt-4 grid grid-cols-2 rounded-full bg-beige-200/70 p-1 text-sm font-bold">
        <button
            v-for="item in [{ id: 'create', label: '주제 추가' }, { id: 'review', label: `받은 제안 ${suggestions.length}` }]"
            :key="item.id"
            type="button"
            :aria-pressed="tab === item.id"
            @click="tab = item.id"
            :class="tab === item.id ? 'bg-beige-50 text-beige-900 shadow-xs' : 'text-beige-600 hover:text-beige-900'"
            class="h-9 rounded-full transition">
            {{ item.label }}
        </button>
    </div>

    <div v-show="tab === 'create'" class="surface mt-5 p-5 sm:p-7">
        <TopicForm :key="formKey" submit-label="주제 추가하기" :busy="busy" @submit="create" />
    </div>

    <div v-show="tab === 'review'" class="mt-5">
        <p v-if="!suggestions.length" class="rounded-3xl border border-dashed border-beige-300 bg-beige-100/50 px-6 py-14 text-center text-sm text-beige-600">
            검토할 제안이 없어요.
        </p>
        <ul class="space-y-3">
            <li v-for="item in suggestions" :key="item.id" class="surface p-4 sm:p-5">
                <div class="flex items-start justify-between gap-3">
                    <div class="min-w-0">
                        <p class="break-words text-sm font-extrabold text-beige-900">{{ item.question }}</p>
                        <p class="mt-1 break-words text-xs text-beige-700">{{ item.sideA }} <b class="italic">VS</b> {{ item.sideB }}</p>
                        <p class="mt-2 text-[11px] text-beige-500">{{ item.nickname }} · {{ item.createdAt }}</p>
                    </div>
                    <button type="button" :aria-expanded="openId === item.id" @click="toggle(item.id)" class="btn btn-sm btn-outline shrink-0">
                        {{ openId === item.id ? '접기' : '검토하기' }}
                    </button>
                </div>

                <div v-if="openId === item.id" class="mt-5 space-y-5 border-t border-beige-200 pt-5">
                    <TopicForm :topic="item" submit-label="이 내용으로 등록하기" :busy="busy" @submit="approve(item.id, $event)" />
                    <form @submit.prevent="reject(item.id)">
                        <label :for="`reject-${item.id}`" class="field-label">거절 사유 <span class="font-normal text-beige-500">(제안한 사람에게 보여요)</span></label>
                        <div class="flex gap-2">
                            <input :id="`reject-${item.id}`" v-model="rejectReason" type="text" maxlength="200" placeholder="예) 비슷한 주제가 이미 있어요" class="field min-w-0 flex-1">
                            <button type="submit" :disabled="busy || !rejectReason.trim()" class="btn btn-md btn-soft">거절</button>
                        </div>
                    </form>
                </div>
            </li>
        </ul>
    </div>
</main>
</template>
