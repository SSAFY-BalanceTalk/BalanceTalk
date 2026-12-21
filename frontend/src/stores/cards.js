import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import { fetchMyCards } from '../api/card.js'
import { useAuthStore } from './auth.js'
import { useUiStore } from './ui.js'

// 수집 카드(카드도감): 로그인하면 백엔드에서 내 카드를 불러옵니다.
// 카드는 서버가 AI 판정 뒤에 만들어 줍니다. 프론트에서 카드를 저장하는 API는 없습니다.
export const useCardStore = defineStore('cards', () => {
  const collectedCards = ref([])
  const selectedCardDetail = ref(null)

  const loadMyCards = async () => {
    try {
      collectedCards.value = await fetchMyCards()
    } catch (e) {
      if (e.response?.status === 401) return // 로그아웃 처리는 http.js가 합니다
      console.error('카드를 불러오지 못했습니다.', e)
      useUiStore().showToast('카드도감을 불러오지 못했어요.')
    }
  }

  const auth = useAuthStore()
  watch(() => auth.isLoggedIn, (loggedIn) => {
    if (loggedIn) {
      loadMyCards()
    } else {
      collectedCards.value = []
      selectedCardDetail.value = null
    }
  }, { immediate: true })

  // 게임이 아직 목업이라 battle.js가 판정 후 화면에만 카드를 넣습니다. (새로고침하면 사라짐)
  // 게임·판정이 붙으면 이 함수 대신 loadMyCards()를 다시 부르면 됩니다.

  const addCard = (card) => {
    const nextId = Math.max(0, ...collectedCards.value.map((c) => c.id)) + 1
    collectedCards.value.unshift({ id: nextId, ...card })
  }

  return { collectedCards, selectedCardDetail, loadMyCards, addCard }
})
