import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import { fetchMyCards } from '../api/card.js'
import { useAuthStore } from './auth.js'
import { useUiStore } from './ui.js'

// 수집 카드(카드도감): 로그인하면 백엔드에서 내 카드를 불러옵니다.
// 카드는 서버가 AI 판정 뒤에 만들어 줍니다. 프론트에서 카드를 저장하는 API는 없습니다.
export const useCardStore = defineStore('cards', () => {
  const collectedCards = ref([])
  const selectedStack = ref(null) // 상세 창에서 보고 있는 같은 카드 묶음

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
      selectedStack.value = null
    }
  }, { immediate: true })

  return { collectedCards, selectedStack, loadMyCards }
})
