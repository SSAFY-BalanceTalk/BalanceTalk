<script setup>
import { storeToRefs } from 'pinia'
import ClaimArt from './ClaimArt.vue'
import { useCardStore } from '../stores/cards.js'
import { useLobbyStore } from '../stores/lobby.js'

const { selectedCardDetail } = storeToRefs(useCardStore())
const { getCategoryLabel } = useLobbyStore()

const sections = [
  { key: 'step1Argument', step: 'STEP 1', label: '핵심 근거', quote: true },
  { key: 'step2AiSummary', step: 'STEP 2', label: 'AI 요약', quote: false },
  { key: 'step3Closing', step: 'STEP 3', label: '최후 변론', quote: true },
]
</script>

<template>
<Transition name="modal">
<div v-if="selectedCardDetail" @click.self="selectedCardDetail = null" class="modal-backdrop">
    <div class="modal-panel max-w-md">
        <div class="relative h-52 bg-beige-200">
            <ClaimArt :text="selectedCardDetail.claim" :category="selectedCardDetail.category" :image-url="selectedCardDetail.imageUrl" />
            <div class="absolute inset-0 flex flex-col justify-end bg-gradient-to-t from-beige-900/90 via-beige-900/40 to-transparent p-5 text-beige-50">
                <div class="mb-2 flex items-center gap-1.5">
                    <span class="badge bg-olive-600 text-white">AI {{ selectedCardDetail.score }}점</span>
                    <span class="badge bg-beige-50/15 text-beige-50">{{ getCategoryLabel(selectedCardDetail.category) }}</span>
                    <span class="ml-auto text-[11px] font-semibold opacity-80">{{ selectedCardDetail.acquiredAt }}</span>
                </div>
                <h3 class="text-xl font-black leading-snug tracking-tight">"{{ selectedCardDetail.claim }}"</h3>
                <p class="mt-1 line-clamp-1 text-xs text-beige-200/90">
                    <span class="font-black italic">VS</span> {{ selectedCardDetail.opponentClaim }}
                </p>
            </div>
            <button @click="selectedCardDetail = null" class="absolute right-3.5 top-3.5 flex h-8 w-8 items-center justify-center rounded-full bg-beige-900/60 text-beige-50 backdrop-blur-sm transition hover:bg-beige-900" aria-label="닫기">
                <svg class="h-4 w-4" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><path stroke-linecap="round" d="M6 6l12 12M18 6L6 18" /></svg>
            </button>
        </div>

        <!-- 단계별 기록 (타임라인) -->
        <ol class="max-h-[50vh] space-y-0 overflow-y-auto px-6 pt-5">
            <li v-for="(s, i) in sections" :key="s.key" class="relative pb-5 pl-7">
                <span v-if="i < sections.length - 1" class="absolute bottom-0 left-[7px] top-4 w-px bg-beige-300"></span>
                <span class="absolute left-0 top-1 h-[15px] w-[15px] rounded-full border-[3px] border-beige-50 bg-olive-600 ring-1 ring-olive-600/40"></span>
                <p class="text-[10px] font-black tracking-wide text-beige-500">{{ s.step }} · <span class="text-beige-800">{{ s.label }}</span></p>
                <p class="mt-1 text-sm font-medium leading-relaxed text-beige-900">
                    <template v-if="s.quote">"{{ selectedCardDetail[s.key] }}"</template>
                    <template v-else>{{ selectedCardDetail[s.key] }}</template>
                </p>
            </li>
        </ol>

        <div class="px-6 pb-6 pt-1">
            <button @click="selectedCardDetail = null" class="btn btn-lg btn-dark w-full rounded-xl">닫기</button>
        </div>
    </div>
</div>
</Transition>
</template>
