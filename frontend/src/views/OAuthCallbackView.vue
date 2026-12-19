<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth.js'
import { useUiStore } from '../stores/ui.js'

const router = useRouter()
const auth = useAuthStore()
const ui = useUiStore()

// 백엔드가 /oauth/callback#accessToken=...&nicknameConfigured=... 로 보내 줍니다.
onMounted(async () => {
  const params = new URLSearchParams(window.location.hash.slice(1))
  const accessToken = params.get('accessToken')
  history.replaceState(history.state, '', window.location.pathname) // 주소창에서 토큰 지우기

  if (!accessToken) {
    ui.showToast('로그인에 실패했어요.')
    return router.replace({ name: 'lobby' })
  }

  try {
    const redirect = await auth.completeLogin(accessToken)
    if (!auth.currentUser.nicknameConfigured) {
      return router.replace({ name: 'nickname', query: { redirect } })
    }
    ui.showToast(`${auth.currentUser.nickname}님 환영합니다!`)
    router.replace(redirect)
  } catch {
    ui.showToast('로그인 처리 중 문제가 생겼어요.')
    router.replace({ name: 'lobby' })
  }
})
</script>

<template>
<main class="flex min-h-[60vh] items-center justify-center text-sm font-semibold text-beige-600">
    로그인 중...
</main>
</template>
