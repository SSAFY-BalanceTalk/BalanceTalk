import { defineStore } from 'pinia'
import { ref } from 'vue'
import { cardSeed } from '../data/mockData.js'

// 수집 카드(카드도감)
export const useCardStore = defineStore('cards', () => {
  const collectedCards = ref(structuredClone(cardSeed))
  const selectedCardDetail = ref(null)

  const addCard = (card) => {
    const nextId = Math.max(0, ...collectedCards.value.map((c) => c.id)) + 1
    collectedCards.value.unshift({ id: nextId, ...card })
  }

  return { collectedCards, selectedCardDetail, addCard }
})
