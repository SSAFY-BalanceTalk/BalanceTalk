<script setup>
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import { watch } from 'vue'
import { STEP_OPTIONS, useLobbyStore } from '../stores/lobby.js'
import { useUiStore } from '../stores/ui.js'

const router = useRouter()
const lobby = useLobbyStore()
const { editing } = storeToRefs(lobby)
const { isCreateModalOpen } = storeToRefs(useUiStore())
const { categories, newRoomForm, newRoomError, formattedNewRoomTotalTime } = storeToRefs(lobby)
const { getTopicsByCategory } = lobby

const selectCategory = (catId) => {
  newRoomForm.value.category = catId
  newRoomForm.value.topicId = null
}

const selectTopicMode = (mode) => {
  newRoomForm.value.topicMode = mode
  if (mode === 'pick' && !newRoomForm.value.topicId) {
    newRoomForm.value.topicId = getTopicsByCategory(newRoomForm.value.category)[0]?.id ?? null
  }
}

watch(isCreateModalOpen, open => {
  if (!open) newRoomForm.value.password = ''
})
const createRoom = async () => {
  if (newRoomError.value || !await lobby.saveForm()) return
  isCreateModalOpen.value = false
  if (editing.value === 'create') router.push({ name: 'battle', params: { id: lobby.active.id } })
  else useUiStore().showToast('방 설정을 저장했어요.')
}

const stepFields = [
  { key: 'step1', no: 1, label: '핵심 근거', options: STEP_OPTIONS.step1 },
  { key: 'step2', no: 2, label: '자유 반박', options: STEP_OPTIONS.step2 },
  { key: 'step3', no: 3, label: '최후 변론', options: STEP_OPTIONS.step3 },
]
</script>

<template>
<Transition name="modal">
<div v-if="isCreateModalOpen" @click.self="isCreateModalOpen = false" class="modal-backdrop">
    <div class="modal-panel max-w-md">
        <div class="modal-header">
            <div>
                <h3 class="text-lg font-black tracking-tight text-beige-900">{{ editing === 'create' ? '방 만들기' : editing === 'settings' ? '방 설정' : '공개 설정' }}</h3>
                <p class="text-xs text-beige-600">{{ editing === 'access' ? '공개 여부와 입장 비밀번호를 설정하세요.' : '주제와 단계별 시간을 정해 주세요.' }}</p>
            </div>
            <button @click="isCreateModalOpen = false" class="icon-btn" aria-label="닫기">
                <svg class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" d="M6 6l12 12M18 6L6 18" /></svg>
            </button>
        </div>

        <div class="space-y-5 px-6 py-5">
            <template v-if="editing !== 'access'">
            <div>
                <label for="room-title" class="field-label">방 제목</label>
                <input maxlength="30" id="room-title" v-model="newRoomForm.title" type="text" placeholder="예) 논리로 찢어드립니다" class="field">
            </div>

            <div>
                <span class="field-label">카테고리</span>
                <div class="flex flex-wrap gap-1.5">
                    <button
                        v-for="cat in categories.filter(c => c.id !== 'all')"
                        :key="cat.id"
                        type="button"
                        @click="selectCategory(cat.id)"
                        :class="newRoomForm.category === cat.id
                            ? 'border-olive-600 bg-olive-50 text-olive-800'
                            : 'border-beige-300 bg-white/60 text-beige-700 hover:border-beige-400'"
                        class="h-8 rounded-full border px-3 text-xs font-bold transition">
                        {{ cat.label }}
                    </button>
                </div>
            </div>

            <div>
                <span class="field-label">주제</span>
                <div class="grid grid-cols-2 rounded-full bg-beige-200/70 p-1 text-xs font-bold">
                    <button
                        type="button"
                        @click="selectTopicMode('random')"
                        :class="newRoomForm.topicMode === 'random' ? 'bg-beige-50 text-beige-900 shadow-xs' : 'text-beige-600 hover:text-beige-900'"
                        class="h-8 rounded-full transition">
                        🎲 카테고리 안에서 랜덤
                    </button>
                    <button
                        type="button"
                        @click="selectTopicMode('pick')"
                        :class="newRoomForm.topicMode === 'pick' ? 'bg-beige-50 text-beige-900 shadow-xs' : 'text-beige-600 hover:text-beige-900'"
                        class="h-8 rounded-full transition">
                        📌 직접 고르기
                    </button>
                </div>

                <p v-if="newRoomForm.topicMode === 'random'" class="mt-2 text-[11px] text-beige-500">
                    게임이 시작될 때 {{ getTopicsByCategory(newRoomForm.category).length }}개 주제 중 하나가 뽑혀요.
                </p>

                <div v-else class="mt-2 max-h-44 space-y-1.5 overflow-y-auto pr-1">
                    <label
                        v-for="topic in getTopicsByCategory(newRoomForm.category)"
                        :key="topic.id"
                        :class="newRoomForm.topicId === topic.id
                            ? 'border-olive-600 bg-olive-50'
                            : 'border-beige-200 bg-white/60 hover:border-beige-300'"
                        class="flex cursor-pointer items-center gap-2 rounded-xl border px-3 py-2 text-xs transition">
                        <input v-model="newRoomForm.topicId" type="radio" :value="topic.id" class="sr-only">
                        <span
                            :class="newRoomForm.topicId === topic.id ? 'border-olive-600 bg-olive-600' : 'border-beige-300 bg-white'"
                            class="h-3.5 w-3.5 shrink-0 rounded-full border-2 ring-2 ring-inset ring-white"></span>
                        <span class="min-w-0 flex-1 font-bold text-tide-800">{{ topic.sideA }}</span>
                        <span class="shrink-0 text-[10px] font-black italic text-beige-400">VS</span>
                        <span class="min-w-0 flex-1 text-right font-bold text-clay-800">{{ topic.sideB }}</span>
                    </label>
                    <p class="px-1 pt-0.5 text-[11px] text-beige-500">고른 주제는 로비에 공개되지 않고, 입장한 사람에게만 보여요.</p>
                </div>
            </div>

            </template>
            <div v-if="editing !== 'settings'">
                <span class="field-label">공개 설정</span>
                <div class="grid grid-cols-2 rounded-full bg-beige-200/70 p-1 text-xs font-bold">
                    <button
                        type="button"
                        @click="newRoomForm.isPrivate = false"
                        :class="!newRoomForm.isPrivate ? 'bg-beige-50 text-beige-900 shadow-xs' : 'text-beige-600 hover:text-beige-900'"
                        class="h-8 rounded-full transition">
                        🌐 공개
                    </button>
                    <button
                        type="button"
                        @click="newRoomForm.isPrivate = true"
                        :class="newRoomForm.isPrivate ? 'bg-beige-50 text-beige-900 shadow-xs' : 'text-beige-600 hover:text-beige-900'"
                        class="h-8 rounded-full transition">
                        🔒 비공개
                    </button>
                </div>
                <input
                    v-if="newRoomForm.isPrivate"
                    v-model="newRoomForm.password"
                    type="password"
                    autocomplete="new-password"
                    maxlength="20"
                    placeholder="입장 비밀번호 (4자 이상)"
                    class="field mt-2">
                <p v-if="newRoomError" class="mt-1.5 text-[11px] font-bold text-clay-600">{{ newRoomError }}</p>
                <p class="mt-2 text-[11px] text-beige-500">
                    {{ newRoomForm.isPrivate ? '목록에 표시되며 초대 코드나 링크로 입장할 때도 비밀번호가 필요해요.' : '방을 만들면 초대 코드가 생겨요. 준비 화면에서 복사해 친구에게 보내세요.' }}
                </p>
            </div>

            <div v-if="editing !== 'access'">
                <div class="mb-1.5 flex items-center justify-between">
                    <span class="field-label mb-0">단계별 시간</span>
                    <span class="badge bg-olive-600/10 text-olive-700">총 {{ formattedNewRoomTotalTime }}</span>
                </div>
                <div class="grid grid-cols-3 gap-2 rounded-2xl border border-beige-200 bg-beige-100/70 p-2">
                    <label v-for="field in stepFields" :key="field.key" class="rounded-xl bg-white/80 p-2.5">
                        <span class="block text-[10px] font-bold text-beige-500">STEP {{ field.no }}</span>
                        <span class="block text-xs font-extrabold text-beige-900">{{ field.label }}</span>
                        <select
                            v-model.number="newRoomForm[field.key]"
                            class="mt-2 w-full cursor-pointer rounded-lg border border-beige-200 bg-beige-50 px-2 py-1.5 text-xs font-bold text-beige-900 focus:border-olive-600 focus:outline-none">
                            <option v-for="sec in field.options" :key="sec" :value="sec">{{ sec }}초</option>
                        </select>
                    </label>
                </div>
            </div>
        </div>

        <p v-if="editing === 'settings' && newRoomError" class="px-6 text-sm text-clay-600">{{ newRoomError }}</p>
        <div class="flex gap-2 border-t border-beige-200 bg-beige-100/50 px-6 py-4">
            <button @click="isCreateModalOpen = false" class="btn btn-lg btn-soft flex-1 rounded-xl">취소</button>
            <button @click="createRoom" :disabled="!!newRoomError || lobby.busy" :title="newRoomError" class="btn btn-lg btn-primary flex-[2] rounded-xl">{{ editing === 'create' ? '생성하고 입장' : '저장하기' }}</button>
        </div>
    </div>
</div>
</Transition>
</template>
