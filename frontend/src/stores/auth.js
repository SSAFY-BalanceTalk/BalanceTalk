import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { useUiStore } from './ui.js'
import { API_BASE_URL, TOKEN_KEY, revokeSession, setUnauthorizedHandler } from '../api/http.js'
import { fetchMe, updateNickname } from '../api/user.js'

export const GUEST_NICKNAME = '논리도전자'
const REDIRECT_KEY = 'loginRedirect'

const emptyUser = () => ({ id: null, nickname: GUEST_NICKNAME, email: '', nicknameConfigured: false, role: 'USER' })

// 로그인 상태: 구글 로그인 후 백엔드가 준 JWT를 localStorage에 보관합니다.
export const useAuthStore = defineStore('auth', () => {
  const ui = useUiStore()
  const isLoggedIn = ref(!!localStorage.getItem(TOKEN_KEY)) // 새로고침해도 로그인 유지
  const currentUser = ref(emptyUser())
  // 메뉴를 보여 줄지 정할 때만 씁니다. 실제 권한은 서버가 확인합니다.
  const isAdmin = computed(() => currentUser.value.role === 'ADMIN')

  const applyMe = (me) => {
    currentUser.value = {
      id: me.userId,
      nickname: me.nickname ?? '',
      email: me.email,
      nicknameConfigured: me.nicknameConfigured,
      role: me.role,
    }
  }

  const clearSession = () => {
    localStorage.removeItem(TOKEN_KEY)
    isLoggedIn.value = false
    currentUser.value = emptyUser()
  }

  // 구글 로그인 시작: 돌아올 주소를 기억해 두고 백엔드 로그인 주소로 이동합니다.
  const loginWithGoogle = (redirectPath = window.location.pathname + window.location.search) => {
    sessionStorage.setItem(REDIRECT_KEY, redirectPath)
    window.location.href = `${API_BASE_URL}/oauth2/authorization/google`
  }

  // /oauth/callback 화면에서 호출: 토큰 저장 → 내 정보 불러오기 → 돌아갈 주소 반환
  const completeLogin = async (accessToken) => {
    localStorage.setItem(TOKEN_KEY, accessToken)
    isLoggedIn.value = true
    applyMe(await fetchMe())
    const redirect = sessionStorage.getItem(REDIRECT_KEY) || '/'
    sessionStorage.removeItem(REDIRECT_KEY)
    return redirect
  }

  // 새로고침 후: 토큰으로 내 정보를 다시 불러옵니다. 401 로그아웃은 http.js가 처리합니다.
  const loadMe = async () => {
    if (!isLoggedIn.value) return
    try {
      applyMe(await fetchMe())
    } catch (e) {
      if (e.response?.status === 401) return
      if (e.response?.status === 404) return clearSession() // 탈퇴한 회원
      ui.showToast('내 정보를 불러오지 못했어요. 잠시 후 새로고침해 주세요.')
    }
  }

  const saveNickname = async (nickname) => {
    applyMe(await updateNickname(nickname))
  }

  // 로그인해야 할 수 있는 행동: 로그인 상태면 바로 실행하고, 아니면 로그인 창을 띄웁니다.
  // (구글 로그인은 페이지를 이동하므로 로그인 후에는 원래 주소로 돌아오기만 합니다.)
  const requireLogin = (action) => {
    if (isLoggedIn.value) return action()
    ui.setPendingAction(null)
    ui.showToast('로그인하면 게임에 참여할 수 있어요.')
    ui.openAuthModal('login')
  }

  // 브라우저의 Access Token을 지우고, 서버에는 Refresh Token 폐기를 요청합니다.
  const logout = () => {
    ui.setPendingAction(null)
    clearSession()
    revokeSession().catch(() => console.error('서버의 로그인 정보를 지우지 못했습니다.'))
    ui.showToast('로그아웃되었습니다.')
  }

  // 어떤 API든 401이 오고 재발급도 거절되면 로그아웃하고 로그인 창을 띄웁니다.
  setUnauthorizedHandler(() => {
    if (!isLoggedIn.value) return
    clearSession()
    ui.showToast('로그인이 만료되었어요. 다시 로그인해 주세요.')
    ui.openAuthModal('login')
  })

  return { isLoggedIn, currentUser, isAdmin, loginWithGoogle, completeLogin, loadMe, saveNickname, requireLogin, logout }
})
