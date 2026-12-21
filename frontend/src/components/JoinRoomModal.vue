<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import { INVITE_CODE_LENGTH, useLobbyStore } from '../stores/lobby.js'
import { useUiStore } from '../stores/ui.js'

const router = useRouter()
const lobby = useLobbyStore()
const ui = useUiStore()
const { joinModal } = storeToRefs(ui)

const value = ref('')
const error = ref('')
const inputEl = ref(null)

const room = computed(() => (joinModal.value.mode === 'password' ? lobby.findRoom(joinModal.value.roomId) : null))
const isCode = computed(() => joinModal.value.mode === 'code')

watch(() => joinModal.value.open, async (open) => {
  value.value = ''
  if (!open) return
  error.value = ''
  await nextTick()
  inputEl.value?.focus()
})

const goIn = (target) => {
  ui.closeJoinModal()
  router.push({ name: 'battle', params: { id: target.id } })
}

const searching = ref(false)
const submit = async () => {
  if (searching.value || lobby.busy) return
  error.value = ''
  searching.value = true
  try {
    const target = isCode.value ? await lobby.byCode(value.value) : room.value
    if (!target) return ui.closeJoinModal()
    if (target.status !== 'waiting') return (error.value = '이미 게임이 진행 중인 방이에요.')
    const password = isCode.value ? undefined : value.value
    value.value = ''
    if (await lobby.enter(target, password)) goIn(target)
    else await nextTick(() => inputEl.value?.focus())
  } catch {
    error.value = '초대 코드를 확인하고 다시 시도해 주세요.'
  } finally {
    searching.value = false
  }
}

// 초대 코드는 대문자로 바꾸고, 영문·숫자만 남깁니다.
const onCodeInput = (e) => {
  value.value = e.target.value.toUpperCase().replace(/[^A-Z0-9]/g, '').slice(0, INVITE_CODE_LENGTH)
}

const switchToCode = () => { joinModal.value.mode = 'code'; value.value = ''; error.value = ''; nextTick(() => inputEl.value?.focus()) }
</script>

<template>
<Transition name="modal">
<div v-if="joinModal.open" @click.self="ui.closeJoinModal()" class="modal-backdrop">
    <div class="modal-panel max-w-sm">
        <div class="relative px-6 pb-2 pt-6">
            <button @click="ui.closeJoinModal()" class="icon-btn absolute right-4 top-4" aria-label="닫기">
                <svg class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" d="M6 6l12 12M18 6L6 18" /></svg>
            </button>
            <span class="flex h-11 w-11 items-center justify-center rounded-2xl bg-beige-200 text-xl">{{ isCode ? '🎟️' : '🔒' }}</span>
            <h3 class="mt-3 text-xl font-black tracking-tight text-beige-900">
                {{ isCode ? '초대 코드로 입장' : '비공개 방이에요' }}
            </h3>
            <p class="mt-1 text-sm text-beige-600">
                <template v-if="isCode">받은 {{ INVITE_CODE_LENGTH }}자리 코드를 입력하세요. 비공개 방은 비밀번호도 필요해요.</template>
                <template v-else-if="room"><strong class="text-beige-800">{{ room.title }}</strong>에 들어가려면 비밀번호가 필요해요.</template>
            </p>
        </div>

        <form @submit.prevent="submit" class="space-y-3 px-6 pb-6 pt-4">
            <input
                v-if="isCode"
                ref="inputEl"
                :value="value"
                @input="onCodeInput"
                type="text"
                autocomplete="off"
                spellcheck="false"
                placeholder="K7Q2MX"
                :maxlength="INVITE_CODE_LENGTH"
                class="field h-14 text-center font-mono text-2xl font-black uppercase tracking-[0.4em] placeholder:tracking-[0.4em]">
            <input
                v-else
                ref="inputEl"
                v-model="value"
                type="password"
                autocomplete="off"
                placeholder="비밀번호 입력"
                class="field h-12">

            <p v-if="error" class="text-xs font-bold text-clay-600">{{ error }}</p>

            <button
                type="submit"
                :disabled="isCode ? value.length !== INVITE_CODE_LENGTH : !value"
                class="btn btn-lg btn-primary w-full rounded-xl">
                입장하기
            </button>
            <button v-if="!isCode" type="button" @click="switchToCode" class="w-full text-center text-xs font-bold text-beige-600 hover:text-beige-900">
                다른 초대 코드 입력하기
            </button>
        </form>
    </div>
</div>
</Transition>
</template>
