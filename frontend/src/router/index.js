import { createRouter, createWebHistory } from 'vue-router'
import LobbyView from '../views/LobbyView.vue'
import BattleView from '../views/BattleView.vue'
import RecordsView from '../views/RecordsView.vue'
import { useAuthStore } from '../stores/auth.js'
import { useBattleStore } from '../stores/battle.js'
import { useLobbyStore } from '../stores/lobby.js'
import { useUiStore } from '../stores/ui.js'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'lobby', component: LobbyView },
    {
      path: '/room/:id',
      name: 'battle',
      component: BattleView,
      props: true,
      beforeEnter: async to => {
        const lobby = useLobbyStore()
        const ui = useUiStore()
        if (!useAuthStore().isLoggedIn) {
          ui.openAuthModal('login')
          return { name: 'lobby' }
        }
        try {
          if (lobby.active?.id !== to.params.id) await lobby.refresh(true, true)
          if (lobby.active?.id === to.params.id) return true
          const room = lobby.rooms.find(r => r.id === to.params.id)
          if (room && await lobby.enter(room)) return true
          if (!room) ui.showToast('존재하지 않는 방이에요.')
        } catch {
          ui.showToast('방 정보를 불러오지 못했어요.')
        }
        return { name: 'lobby' }
      },
    },
    // AI 판정 연습: 방 없이 혼자 A·B를 모두 써 보고 실제 AI 요약과 판정을 받습니다.
    {
      path: '/practice',
      name: 'practice',
      component: BattleView,
      meta: { requiresAuth: true },
      beforeEnter: async () => {
        const lobby = useLobbyStore()
        if (!lobby.isTopicsLoaded) await lobby.loadTopicCatalog()
        if (useBattleStore().startPractice()) return true
        useUiStore().showToast('연습할 주제를 불러오지 못했어요.')
        return { name: 'lobby' }
      },
    },
    {
      path: '/invite/:code',
      name: 'invite',
      component: LobbyView,
      beforeEnter: async to => {
        const auth = useAuthStore()
        const lobby = useLobbyStore()
        if (!auth.isLoggedIn) {
          useUiStore().openAuthModal('login')
          return true
        }
        try {
          await lobby.refresh(false, true)
          const room = await lobby.byCode(to.params.code)
          if (await lobby.enter(room)) return { name: 'battle', params: { id: room.id } }
        } catch {
          useUiStore().showToast('초대 코드를 확인하고 다시 시도해 주세요.')
        }
        return { name: 'lobby' }
      },
    },
    { path: '/me', name: 'records', component: RecordsView, meta: { requiresAuth: true } },
    // 구글 로그인 후 백엔드가 토큰을 붙여 보내는 화면
    { path: '/oauth/callback', name: 'oauthCallback', component: () => import('../views/OAuthCallbackView.vue') },
    // 첫 로그인 시 닉네임 설정
    { path: '/nickname', name: 'nickname', component: () => import('../views/NicknameView.vue'), meta: { requiresAuth: true } },
    { path: '/:pathMatch(.*)*', redirect: { name: 'lobby' } },
  ],
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach(async (to) => {
  const ui = useUiStore()
  ui.isMobileMenuOpen = false
  const auth = useAuthStore()
  // 새로고침 직후에는 토큰만 있으므로 내 정보를 먼저 불러온 뒤 로그인과 닉네임을 확인합니다.
  if (auth.isLoggedIn && !auth.currentUser.id && to.name !== 'oauthCallback') await auth.loadMe()
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    ui.openAuthModal('login')
    return { name: 'lobby' }
  }
  // 닉네임을 아직 안 정했으면 닉네임 화면으로 보냅니다. (서버 오류로 내 정보를 못 불러왔으면 그대로 둡니다)
  if (auth.isLoggedIn && auth.currentUser.id && !auth.currentUser.nicknameConfigured
      && !['nickname', 'oauthCallback'].includes(to.name)) {
    return { name: 'nickname', query: { redirect: to.fullPath } }
  }
})

export default router
