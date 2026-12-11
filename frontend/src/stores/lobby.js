import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { categorySeed, roomSeed, topicSeed } from '../data/mockData.js'

const CODE_CHARS = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789' // 헷갈리는 0·O·1·I는 뺍니다
export const INVITE_CODE_LENGTH = 6

export const STEP_OPTIONS = {
  step1: [10, 20, 30, 40, 50, 60],
  step2: [30, 60, 90, 120, 150, 180, 240, 300],
  step3: [10, 20, 30, 40, 50, 60, 90],
}

// 카테고리, 주제, 대전방 목록과 방 만들기
export const useLobbyStore = defineStore('lobby', () => {
  const categories = ref(structuredClone(categorySeed))
  const topics = ref(structuredClone(topicSeed))
  const rooms = ref(structuredClone(roomSeed))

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
  const findTopic = (topicId) => Object.values(topics.value).flat().find((t) => t.id === topicId) ?? null
  const findRoom = (roomId) => rooms.value.find((r) => r.id === String(roomId)) ?? null

  // 초대 코드
  const normalizeCode = (code) => String(code || '').trim().toUpperCase().replace(/[^A-Z0-9]/g, '')
  const findRoomByInviteCode = (code) => {
    const c = normalizeCode(code)
    return c ? rooms.value.find((r) => r.inviteCode === c) ?? null : null
  }
  const generateInviteCode = () => {
    let code
    do {
      code = Array.from({ length: INVITE_CODE_LENGTH }, () => CODE_CHARS[Math.floor(Math.random() * CODE_CHARS.length)]).join('')
    } while (findRoomByInviteCode(code))
    return code
  }
  // 방장이 새 코드를 만들면 예전 코드는 더 이상 쓸 수 없습니다.
  const regenerateInviteCode = (room) => {
    room.inviteCode = generateInviteCode()
    return room.inviteCode
  }

  // 비공개 방: 비밀번호를 맞혔거나 초대 코드로 들어온 방만 입장할 수 있습니다.
  // (목업이라 프론트에서 비교합니다. 실제로는 서버가 확인하고 입장 토큰을 줍니다.)
  const unlockedRoomIds = ref(new Set())
  const canEnter = (room) => !room.isPrivate || room.createdByMe || unlockedRoomIds.value.has(room.id)
  const unlockRoom = (room) => { unlockedRoomIds.value.add(room.id) }
  const tryPassword = (room, password) => {
    if (room.password !== String(password)) return false
    unlockRoom(room)
    return true
  }

  // 방에 정해진 주제가 없으면 카테고리 안에서 랜덤으로 뽑아 방에 고정합니다.
  const resolveRoomTopic = (room) => {
    const fixed = findTopic(room.topicId || room.drawnTopicId)
    if (fixed) return fixed
    const pool = getTopicsByCategory(room.category)
    const drawn = pool[Math.floor(Math.random() * pool.length)]
    if (drawn) room.drawnTopicId = drawn.id
    return drawn || { id: '', sideA: '찬성 측 주장', sideB: '반대 측 주장' }
  }

  // 방 만들기
  const newRoomForm = ref({ title: '', category: 'love', topicMode: 'random', topicId: null, isPrivate: false, password: '', step1: 20, step2: 120, step3: 30 })

  const PASSWORD_MIN = 4
  const newRoomError = computed(() => {
    const f = newRoomForm.value
    if (f.topicMode === 'pick' && !f.topicId) return '주제를 골라 주세요.'
    if (f.isPrivate && f.password.trim().length < PASSWORD_MIN) return `비밀번호는 ${PASSWORD_MIN}자 이상이어야 해요.`
    return ''
  })

  const formattedNewRoomTotalTime = computed(() => {
    const { step1, step2, step3 } = newRoomForm.value
    const total = step1 + step2 + step3
    const m = Math.floor(total / 60)
    const s = total % 60
    return s > 0 ? `${m}분 ${s}초` : `${m}분`
  })

  const createRoom = (hostNickname) => {
    const form = newRoomForm.value
    let id
    do { id = String(1043 + Math.floor(Math.random() * 900)) } while (findRoom(id))
    const room = {
      id,
      category: form.category,
      status: 'waiting',
      title: form.title.trim() || '1대1 논리 배틀방',
      topicMode: form.topicMode,
      topicId: form.topicMode === 'pick' ? form.topicId : null,
      host: hostNickname,
      createdByMe: true,
      players: 1,
      isPrivate: form.isPrivate,
      password: form.isPrivate ? form.password.trim() : null,
      inviteCode: generateInviteCode(),
      timeLimit: `${form.step1}초/${form.step2}초/${form.step3}초`,
      phaseConfig: { step1: form.step1, step2: form.step2, step3: form.step3 },
    }
    rooms.value.unshift(room)
    form.title = ''
    form.password = ''
    return room
  }

  return {
    categories, topics, rooms,
    selectedCategory, searchQuery, onlyWaiting, excludePrivate, filteredRooms, resetFilters,
    getCategoryLabel, getTopicsByCategory, findTopic, findRoom, resolveRoomTopic,
    findRoomByInviteCode, regenerateInviteCode, canEnter, unlockRoom, tryPassword,
    newRoomForm, newRoomError, formattedNewRoomTotalTime, createRoom,
  }
})
