import { defineStore } from 'pinia'
import { ref } from 'vue'

// 모달, 메뉴, 토스트처럼 화면 전체에서 쓰는 UI 상태
export const useUiStore = defineStore('ui', () => {
  const isMobileMenuOpen = ref(false)
  const isCreateModalOpen = ref(false)
  const isAuthModalOpen = ref(false)
  const authMode = ref('login')
  const toastMessage = ref('')
  // 입장 모달: mode 'password'(비공개 방 비밀번호) | 'code'(초대 코드)
  const joinModal = ref({ open: false, mode: 'code', roomId: null })
  const openJoinModal = (mode, roomId = null) => { joinModal.value = { open: true, mode, roomId } }
  const closeJoinModal = () => { joinModal.value.open = false }
  let toastTimer = null

  // 로그인이 필요한 행동을 하려다 막혔을 때, 로그인 후 이어서 실행할 동작
  let pendingAction = null
  const setPendingAction = (fn) => { pendingAction = fn }
  const runPendingAction = () => {
    const fn = pendingAction
    pendingAction = null
    if (fn) fn()
  }

  const openAuthModal = (mode = 'login') => {
    authMode.value = mode
    isAuthModalOpen.value = true
  }

  const showToast = (msg) => {
    toastMessage.value = msg
    clearTimeout(toastTimer)
    toastTimer = setTimeout(() => { toastMessage.value = '' }, 2500)
  }

  return { setPendingAction, runPendingAction, joinModal, openJoinModal, closeJoinModal, isMobileMenuOpen, isCreateModalOpen, isAuthModalOpen, authMode, toastMessage, openAuthModal, showToast }
})
