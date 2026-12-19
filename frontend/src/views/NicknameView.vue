<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth.js'
import { useUiStore } from '../stores/ui.js'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const ui = useUiStore()

const nickname = ref(auth.currentUser.nickname || '')
const error = ref('')
const saving = ref(false)

// 닉네임 규칙: 앞뒤 공백 제외 2~12자, 중복 허용
const submit = async () => {
  const value = nickname.value.trim()
  if (value.length < 2 || value.length > 12) {
    error.value = '닉네임은 2~12자로 입력해 주세요.'
    return
  }
  error.value = ''
  saving.value = true
  try {
    await auth.saveNickname(value)
    ui.showToast(`${value}님 환영합니다!`)
    router.replace(route.query.redirect || '/')
  } catch {
    error.value = '저장하지 못했어요. 다시 시도해 주세요.'
  } finally {
    saving.value = false
  }
}
</script>

<template>
<main class="mx-auto mt-16 max-w-sm px-6">
    <h2 class="text-xl font-black tracking-tight text-beige-900">배틀에서 쓸 닉네임을 정해 주세요</h2>
    <p class="mt-1 text-sm text-beige-600">2~12자, 나중에 바꿀 수 있어요.</p>

    <form @submit.prevent="submit" class="mt-6 space-y-3">
        <label for="nickname" class="field-label">닉네임</label>
        <input id="nickname" v-model="nickname" type="text" maxlength="12" placeholder="배틀에서 쓸 이름" class="field">
        <p v-if="error" class="text-xs font-semibold text-red-600">{{ error }}</p>
        <button type="submit" :disabled="saving" class="btn btn-lg btn-primary w-full rounded-xl">
            {{ saving ? '저장 중...' : '시작하기' }}
        </button>
    </form>
</main>
</template>
