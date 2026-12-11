import { defineStore } from 'pinia'
import { ref } from 'vue'
import { useUiStore } from './ui.js'

export const GUEST_NICKNAME = '논리도전자'

// 로그인 상태 (지금은 서버 없이 흉내 내는 목업)
export const useAuthStore = defineStore('auth', () => {
  const ui = useUiStore()
  const isLoggedIn = ref(false)
  const currentUser = ref({ nickname: GUEST_NICKNAME, email: '' })
  const authForm = ref({ nickname: '', email: '', password: '' })

  const resetForm = () => {
    authForm.value = { nickname: '', email: '', password: '' }
  }

  const submitAuth = () => {
    const nickname = ui.authMode === 'signup' && authForm.value.nickname.trim()
      ? authForm.value.nickname.trim()
      : (authForm.value.email.split('@')[0] || GUEST_NICKNAME)
    currentUser.value = { nickname, email: authForm.value.email }
    isLoggedIn.value = true
    ui.isAuthModalOpen = false
    resetForm()
    ui.showToast(`${nickname}님 환영합니다!`)
    ui.runPendingAction()
  }

  // 로그인해야 할 수 있는 행동: 로그인 상태면 바로 실행하고, 아니면 로그인 창을 띄운 뒤 로그인하면 이어서 실행합니다.
  const requireLogin = (action) => {
    if (isLoggedIn.value) return action()
    ui.setPendingAction(action)
    ui.showToast('로그인하면 게임에 참여할 수 있어요.')
    ui.openAuthModal('login')
  }

  const logout = () => {
    ui.setPendingAction(null)
    isLoggedIn.value = false
    currentUser.value = { nickname: GUEST_NICKNAME, email: '' }
    ui.showToast('로그아웃되었습니다.')
  }

  return { isLoggedIn, currentUser, authForm, resetForm, submitAuth, logout, requireLogin }
})
