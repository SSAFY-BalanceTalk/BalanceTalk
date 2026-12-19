import { createRouter, createWebHistory } from 'vue-router'
import LobbyView from '../views/LobbyView.vue'
import BattleView from '../views/BattleView.vue'
import RecordsView from '../views/RecordsView.vue'
import { useAuthStore } from '../stores/auth.js'
import { useLobbyStore } from '../stores/lobby.js'
import { useUiStore } from '../stores/ui.js'

// 게임 화면은 로그인해야 들어갈 수 있습니다. 로그인하면 원래 가려던 주소로 이어서 갑니다.
const loginFirst = (to) => {
  const auth = useAuthStore()
  if (auth.isLoggedIn) return true
  const target = to.fullPath
  auth.requireLogin(() => router.push(target))
  return false
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'lobby', component: LobbyView },
    {
      path: '/room/:id',
      name: 'battle',
      component: BattleView,
      props: true,
      // 없는 방이거나 이미 게임 중인 방(남이 만든 방)이면 로비로 돌려보냅니다.
      beforeEnter: (to) => {
        const lobby = useLobbyStore()
        const ui = useUiStore()
        if (!loginFirst(to)) return { name: 'lobby' }
        const room = lobby.findRoom(to.params.id)
        if (!room || (room.status === 'playing' && !room.createdByMe)) {
          ui.showToast(room ? '이미 게임이 진행 중인 방이에요.' : '존재하지 않는 방이에요.')
          return { name: 'lobby' }
        }
        // 비공개 방은 비밀번호나 초대 코드로 열어야 들어갈 수 있습니다.
        if (!lobby.canEnter(room)) {
          ui.openJoinModal('password', room.id)
          return { name: 'lobby' }
        }
      },
    },
    {
      // 초대 링크: /invite/K7Q2MX → 비밀번호 없이 그 방으로 들어갑니다.
      path: '/invite/:code',
      name: 'invite',
      redirect: (to) => {
        if (!loginFirst(to)) return { name: 'lobby' }
        const lobby = useLobbyStore()
        const room = lobby.findRoomByInviteCode(to.params.code)
        if (!room) {
          useUiStore().showToast('유효하지 않은 초대 코드예요.')
          return { name: 'lobby' }
        }
        lobby.unlockRoom(room)
        return { name: 'battle', params: { id: room.id } }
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

router.beforeEach((to) => {
  const ui = useUiStore()
  ui.isMobileMenuOpen = false
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    ui.openAuthModal('login')
    return { name: 'lobby' }
  }
  // 닉네임을 아직 안 정했으면 닉네임 화면으로 보냅니다. (내 정보를 불러온 뒤에만 판단)
  if (auth.isLoggedIn && auth.currentUser.id && !auth.currentUser.nicknameConfigured
      && !['nickname', 'oauthCallback'].includes(to.name)) {
    return { name: 'nickname', query: { redirect: to.fullPath } }
  }
})

export default router
