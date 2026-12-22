import { gameReview } from '../api/judgment.js'
import * as api from '../api/room.js'
import { defineStore } from 'pinia'
import { computed, ref, watch } from 'vue'
import { fetchCategories, fetchTopicsByCategory } from '../api/topic.js'
import { CATEGORY_META } from '../utils/category.js'
import { useAuthStore } from './auth.js'
import { useUiStore } from './ui.js'

const ALL_CATEGORY = { id: 'all', label: '🌐 전체' }

const toCategory = (c) => {
  const meta = CATEGORY_META[c.name]
  return {
    id: meta?.key ?? String(c.id), // 화면용 키
    apiId: c.id, // 백엔드 categories.id
    label: meta ? `${meta.emoji} ${c.name}` : c.name,
  }
}

// 로그인 전 로비 필터에 보여 줄 카테고리. 로그인하면 백엔드에서 받은 목록으로 바뀝니다.
const guestCategories = () => [
  ALL_CATEGORY,
  ...Object.entries(CATEGORY_META).map(([name, { key, emoji }]) => ({ id: key, label: `${emoji} ${name}` })),
]


export const INVITE_CODE_LENGTH = 6

export const STEP_OPTIONS = {
  step1: [10, 20, 30, 40, 50, 60],
  step2: [30, 60, 90, 120, 150, 180, 240, 300],
  step3: [10, 20, 30, 40, 50, 60, 90],
}

// 카테고리, 주제, 대전방 목록과 방 만들기
export const useLobbyStore = defineStore('lobby', () => {
  // 방 만들기 폼 (주제를 불러온 뒤 카테고리를 맞추므로 먼저 선언합니다)
  const newRoomForm = ref({ title: '', category: 'love', topicMode: 'random', topicId: null, isPrivate: false, password: '', step1: 60, step2: 180, step3: 60 })

  // 주제는 백엔드에서 받은 것만 씁니다. 불러오기에 실패하면 빈 목록이 보여요.
  const categories = ref(guestCategories())
  const topics = ref({}) // { [카테고리 키]: [주제] }
  const summaries = ref([])
  const current = ref(null)
  const busy = ref(false)
  const editing = ref(null)
  const inviteTarget = ref(null)
  const categoryKey = id => categories.value.find(c => c.apiId === id)?.id ?? String(id)
  const mapRoom = r => ({
    id: String(r.roomId), title: r.title, category: categoryKey(r.categoryId),
    host: r.hostNickname ?? '', players: r.memberCount, status: r.status.toLowerCase(),
    isPrivate: r.visibility === 'PRIVATE',
    phaseConfig: { step1: r.openingSeconds, step2: r.debateSeconds, step3: r.closingSeconds },
    timeLimit: [r.openingSeconds, r.debateSeconds, r.closingSeconds].map(n => n + '초').join('/'),
  })
  const rooms = computed(() => summaries.value.map(mapRoom))
  const active = computed(() => {
    const data = current.value
    if (!data?.room) return null
    return { ...mapRoom({ ...data.room, visibility: data.visibility }), members: data.room.members,
      game: data.game, inviteCode: data.inviteCode, topicId: data.selectedTopicId }
  })

  // 카테고리 목록과 카테고리별 주제를 한 번에 불러옵니다. 주제가 수십 개라 미리 다 받아 둡니다.
  const isTopicsLoaded = ref(false)
  const loadTopicCatalog = async () => {
    try {
      const loaded = (await fetchCategories()).map(toCategory)
      const lists = await Promise.all(loaded.map((c) => fetchTopicsByCategory(c.apiId)))
      categories.value = [ALL_CATEGORY, ...loaded]
      topics.value = Object.fromEntries(loaded.map((c, i) => [c.id, lists[i]]))
      isTopicsLoaded.value = true
      // 방 만들기 폼의 카테고리가 없어졌으면 첫 카테고리로 맞춥니다.
      if (loaded.length && !loaded.some((c) => c.id === newRoomForm.value.category)) {
        newRoomForm.value.category = loaded[0].id
        newRoomForm.value.topicId = null
      }
    } catch (e) {
      if (e.response?.status === 401) return // 로그아웃 처리는 http.js가 합니다
      console.error('주제 목록을 불러오지 못했습니다.', e)
      useUiStore().showToast('주제 목록을 불러오지 못했어요.')
    }
  }

  let revision = 0
  const auth = useAuthStore()
  watch(() => auth.isLoggedIn, (loggedIn) => {
    if (loggedIn) {
      loadTopicCatalog()
    } else {
      revision++
      current.value = null
      summaries.value = []
      inviteTarget.value = null
      categories.value = guestCategories()
      topics.value = {}
      isTopicsLoaded.value = false
    }
  }, { immediate: true })

  // 로비 필터
  const selectedCategory = ref('all')
  const searchQuery = ref('')
  const onlyWaiting = ref(false)
  const excludePrivate = ref(false)

  const filteredRooms = computed(() => rooms.value.filter((room) => {
    if (selectedCategory.value !== 'all' && room.category !== selectedCategory.value) return false
    if (onlyWaiting.value && room.status !== 'waiting') return false
    if (excludePrivate.value && room.isPrivate) return false
    const q = searchQuery.value.trim().toLowerCase()
    if (q && !room.title.toLowerCase().includes(q) && !room.host.toLowerCase().includes(q)) return false
    return true
  }))

  const resetFilters = () => {
    selectedCategory.value = 'all'
    searchQuery.value = ''
    onlyWaiting.value = false
    excludePrivate.value = false
  }

  const getCategoryLabel = (catId) => categories.value.find((c) => c.id === catId)?.label ?? catId
  const getTopicsByCategory = (catId) => topics.value[catId] || []
  const findRoom = id => rooms.value.find(r => r.id === String(id)) ?? (inviteTarget.value?.id === String(id) ? inviteTarget.value : null)
  // 판정이 끝나면 방은 바로 대기 상태로 돌아옵니다. 화면에 떠 있던 경기의 결과는 '계속하기'를 누를 때까지 남겨 둡니다.
  async function finishedGame(shown) {
    if (!['PLAYING', 'JUDGING'].includes(shown.status)) return shown
    try {
      const game = await api.currentGame(active.value.id)
      if (game.gameId !== shown.gameId) return null
      return { ...game, review: await gameReview(game.gameId) }
    } catch (error) {
      if (error.response?.status === 404) return null // 상대가 나가 무효가 된 경기
      throw error
    }
  }
  // 결과를 확인하고 대기방에 남습니다.
  const closeResult = () => {
    if (current.value) current.value = { ...current.value, game: null }
  }

  let loading = false
  async function refresh(list = false, force = false) {
    if (!auth.isLoggedIn || (!force && (loading || busy.value))) return
    const version = ++revision
    loading = true
    try {
      const [mine, rows] = await Promise.all([api.myRoom(), list ? api.listRooms() : null])
      if (version !== revision) return
      if (mine?.room?.status === 'PLAYING') {
        mine.game = await api.currentGame(mine.room.roomId)
        if (mine.game.stage === 'CLOSING' || mine.game.status !== 'PLAYING') {
          mine.game.review = await gameReview(mine.game.gameId)
        }
        if (version !== revision) return
      } else if (mine?.room && String(mine.room.roomId) === active.value?.id && active.value.game) {
        mine.game = await finishedGame(current.value.game)
        if (version !== revision) return
      }
      current.value = mine || null
      if (rows) summaries.value = rows
    } finally {
      loading = false
    }
  }

  async function mutate(action, errorMessage = api.roomError) {
    if (busy.value) return false
    busy.value = true
    revision++
    try {
      await action()
      return true
    } catch (error) {
      useUiStore().showToast(errorMessage(error))
      return false
    } finally {
      busy.value = false
    }
  }

  async function enter(room, password) {
    if (active.value?.id === room.id) return true
    if (room.isPrivate && !password) {
      inviteTarget.value = room
      useUiStore().openJoinModal('password', room.id)
      return false
    }
    return mutate(async () => {
      const detail = await api.joinRoom(room.id, password)
      current.value = { room: detail, visibility: room.isPrivate ? 'PRIVATE' : 'PUBLIC' }
    })
  }

  async function byCode(code) {
    const normalized = String(code).trim().toUpperCase()
    if (!/^[A-Z0-9]{6}$/.test(normalized)) throw new Error('invalid code')
    return mapRoom(await api.findInvite(normalized))
  }

  function openForm(mode = 'create') {
    editing.value = mode
    const r = active.value
    newRoomForm.value = mode === 'create'
      ? { title: '', category: categories.value[1]?.id, topicMode: 'random', topicId: null,
          isPrivate: false, password: '', step1: 60, step2: 180, step3: 60 }
      : { title: r.title, category: r.category, topicMode: r.topicId ? 'pick' : 'random',
          topicId: r.topicId, isPrivate: r.isPrivate, password: '', ...r.phaseConfig }
    useUiStore().isCreateModalOpen = true
  }

  const newRoomError = computed(() => {
    const f = newRoomForm.value
    if (editing.value !== 'access') {
      if (!isTopicsLoaded.value || !getTopicsByCategory(f.category).length) return '주제가 있는 카테고리를 선택해 주세요.'
      if (f.title.trim().length < 2 || f.title.trim().length > 30) return '방 제목은 2~30자로 입력해 주세요.'
      if (f.topicMode === 'pick' && !f.topicId) return '주제를 골라 주세요.'
    }
    if (editing.value !== 'settings' && f.isPrivate && f.password.trim().length < 4) return '비밀번호는 4자 이상이어야 해요.'
    return ''
  })

  const formattedNewRoomTotalTime = computed(() => {
    const { step1, step2, step3 } = newRoomForm.value
    const total = step1 + step2 + step3
    const m = Math.floor(total / 60)
    const s = total % 60
    return s > 0 ? `${m}분 ${s}초` : `${m}분`
  })

  const saveForm = () => mutate(async () => {
    const f = newRoomForm.value
    const settings = {
      title: f.title.trim(), categoryId: categories.value.find(c => c.id === f.category)?.apiId,
      selectedTopicId: f.topicMode === 'pick' ? f.topicId : null,
      openingSeconds: f.step1, debateSeconds: f.step2, closingSeconds: f.step3,
    }
    const access = { visibility: f.isPrivate ? 'PRIVATE' : 'PUBLIC', password: f.isPrivate ? f.password : null }
    if (editing.value === 'create') {
      const room = await api.createRoom({ ...settings, ...access })
      current.value = { room, visibility: room.visibility, inviteCode: room.inviteCode, selectedTopicId: room.selectedTopicId }
    } else {
      if (editing.value === 'access') await api.access(active.value.id, access)
      else await api.settings(active.value.id, settings)
      await refresh(false, true)
    }
    f.password = ''
  })

  const submitArgument = content => mutate(async () => {
    const { id, game } = active.value
    current.value.game = await api.submitArgument(id, game, content)
  }, error => ({
    400: '변론은 공백만 입력할 수 없어요. 1~500자로 입력해 주세요.',
    409: '이미 제출했거나 제출 시간이 끝났어요.',
  })[error.response?.status] ?? '변론을 제출하지 못했어요. 다시 시도해 주세요.')

  const voteSkip = () => mutate(async () => {
    const { id, game } = active.value
    current.value.game = await api.voteSkip(id, game)
  })
  const startGame = () => mutate(async () => {
    const game = await api.startGame(active.value.id)
    current.value = { ...current.value, room: { ...current.value.room, status: 'PLAYING' }, game }
  })
  const ready = value => mutate(async () => {
    await api.setReady(active.value.id, value)
    await refresh(false, true)
  })
  const renew = () => mutate(async () => {
    const code = await api.renew(active.value.id)
    current.value.inviteCode = code
  })
  const leave = () => mutate(async () => {
    try {
      if (active.value.status === 'playing' && active.value.game) await api.leaveGame(active.value.id, active.value.game.gameId)
      else await api.leaveRoom(active.value.id)
    } catch (error) {
      if (error.response?.status !== 404) throw error
    }
    current.value = null
  })

  return {
    categories, topics, rooms, isTopicsLoaded, loadTopicCatalog,
    selectedCategory, searchQuery, onlyWaiting, excludePrivate, filteredRooms, resetFilters,
    getCategoryLabel, getTopicsByCategory, findRoom, active, busy, editing, refresh, enter, byCode,
    openForm, saveForm, startGame, voteSkip, submitArgument, ready, renew, leave, closeResult,
    newRoomForm, newRoomError, formattedNewRoomTotalTime,
  }
})
