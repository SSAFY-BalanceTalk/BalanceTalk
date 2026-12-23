<script setup>
import { storeToRefs } from 'pinia'
import TradingCard from './TradingCard.vue'
import { useCardStore } from '../stores/cards.js'

const { selectedCardDetail } = storeToRefs(useCardStore())

const sections = [
  { key: 'step1Argument', label: '내 핵심 근거', empty: '제출하지 않았어요.' },
  { key: 'step2AiSummary', label: '자유토론 AI 요약', empty: '요약이 없어요.' },
  { key: 'step3Closing', label: '내 최후 변론', empty: '제출하지 않았어요.' },
]
</script>

<template>
<Transition name="modal">
<div v-if="selectedCardDetail" @click.self="selectedCardDetail = null" @keydown.esc="selectedCardDetail = null" class="modal-backdrop">
    <div class="modal-panel flex max-h-[92vh] max-w-md flex-col" role="dialog" aria-modal="true" aria-label="승리 카드">
        <!-- 카드 아래에 그날의 의견과 요약을 이어서 보여 줍니다. -->
        <div class="min-h-0 flex-1 overflow-y-auto p-6" tabindex="0" aria-label="카드와 내 의견">
            <div class="mx-auto max-w-[18rem]">
                <TradingCard :card="selectedCardDetail" />
            </div>
            <dl class="mt-7 space-y-4">
                <div v-for="s in sections" :key="s.key">
                    <dt class="text-xs font-extrabold text-olive-700">{{ s.label }}</dt>
                    <dd :class="selectedCardDetail[s.key] ? 'text-beige-900' : 'text-beige-600'" class="mt-1 whitespace-pre-line break-words text-sm leading-relaxed">{{ selectedCardDetail[s.key] || s.empty }}</dd>
                </div>
            </dl>
        </div>

        <div class="border-t border-beige-200 px-6 py-4">
            <button type="button" @click="selectedCardDetail = null" class="btn btn-lg btn-dark w-full rounded-xl">닫기</button>
        </div>
    </div>
</div>
</Transition>
</template>
