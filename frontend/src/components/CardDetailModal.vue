<script setup>
import { storeToRefs } from 'pinia'
import TradingCard from './TradingCard.vue'
import { useCardStore } from '../stores/cards.js'

const { selectedCardDetail } = storeToRefs(useCardStore())
</script>

<template>
<Transition name="modal">
<div v-if="selectedCardDetail" @click.self="selectedCardDetail = null" @keydown.esc="selectedCardDetail = null" class="modal-backdrop">
    <div class="flex max-h-full w-full max-w-[22rem] flex-col" role="dialog" aria-modal="true" aria-label="승리 카드">
        <!-- 글이 길어 화면을 넘으면 카드만 스크롤되고 닫기 버튼은 늘 보입니다. -->
        <div class="no-scrollbar min-h-0 overflow-y-auto rounded-[1.15rem]" tabindex="0" aria-label="카드 내용">
            <TradingCard :card="selectedCardDetail" detail />
        </div>
        <button type="button" @click="selectedCardDetail = null" class="btn btn-lg btn-outline mt-3 w-full shrink-0 rounded-xl">닫기</button>
    </div>
</div>
</Transition>
</template>
