<script setup>
import { computed } from 'vue'
import ClaimArt from './ClaimArt.vue'
import { useLobbyStore } from '../stores/lobby.js'
import { getRarity } from '../utils/cardStack.js'

// 승리 카드 한 장. 앞면에는 그림과 점수, 뒷면(back)에는 그날의 의견과 요약이 있습니다.
// 글자와 여백이 카드 너비를 따라 커지므로 목록과 상세 창에서 같은 모양으로 보입니다.
const props = defineProps({
  card: { type: Object, required: true },
  back: { type: Boolean, default: false },
  count: { type: Number, default: 1 }, // 같은 카드를 모은 장수. 등급이 됩니다
  stacked: { type: Boolean, default: false }, // 도감 목록에서 겹쳐 놓은 모양으로 보여 줍니다
})

const { getCategoryLabel } = useLobbyStore()
const rarity = computed(() => getRarity(props.count))
const raritySymbol = { legend: '★', rare: '◆', normal: '●' }

// 카드 바탕색은 카테고리마다 다릅니다.
const PANEL = {
  love: '#F6D5DA', daily: '#D3E4EC', if: '#DDD6EC', work: '#D5E3CC', food: '#F7DDB4', spicy: '#F4C6B2',
}
const panel = computed(() => PANEL[props.card.category] ?? '#E8DFD1')

const records = [
  { key: 'step1Argument', label: '핵심 근거', empty: '제출하지 않았어요.' },
  { key: 'step2AiSummary', label: '자유토론 AI 요약', empty: '요약이 없어요.' },
  { key: 'step3Closing', label: '최후 변론', empty: '제출하지 않았어요.' },
]
</script>

<template>
<div class="tcg">
    <template v-if="stacked && count > 1">
        <div v-for="n in Math.min(count - 1, 2)" :key="n" :class="['tcg-' + rarity.key, 'tcg-under-' + n]" class="tcg-under"></div>
        <span class="tcg-count">{{ count }}장</span>
    </template>
    <div :class="'tcg-' + rarity.key" class="tcg-frame">
        <div class="tcg-panel" :style="{ '--panel': panel }">
            <div class="tcg-head">
                <p class="tcg-name">{{ card.claim }}</p>
                <p class="tcg-score"><span>AI</span>{{ card.score }}</p>
            </div>

            <template v-if="!back">
                <div class="tcg-art">
                    <ClaimArt :text="card.claim" :category="card.category" :image-url="card.imageUrl" />
                    <div v-if="rarity.key !== 'normal'" :class="'holo-' + rarity.key" class="holo pointer-events-none absolute inset-0"></div>
                </div>
                <p class="tcg-strip">{{ getCategoryLabel(card.category) }}<span>{{ card.acquiredAt }}</span></p>
                <div class="tcg-versus">
                    <span class="tcg-vs">VS</span>
                    <div class="min-w-0">
                        <p>{{ card.opponentClaim }}</p>
                        <p v-if="card.opponentNickname" class="tcg-rival">상대 · {{ card.opponentNickname }}</p>
                    </div>
                </div>
                <p class="tcg-foot">
                    <span>{{ raritySymbol[rarity.key] }} {{ rarity.label }}</span>
                    <span>No.{{ String(card.id).padStart(3, '0') }}</span>
                </p>
            </template>

            <dl v-else class="tcg-records" tabindex="0" aria-label="내 의견과 요약">
                <div v-for="r in records" :key="r.key">
                    <dt>{{ r.label }}</dt>
                    <dd :class="{ 'is-empty': !card[r.key] }">{{ card[r.key] || r.empty }}</dd>
                </div>
            </dl>
        </div>
    </div>
</div>
</template>

<style scoped>
/* 1cqw는 카드 너비의 1%입니다. */
.tcg {
    position: relative;
    container-type: inline-size;
    width: 100%;
    aspect-ratio: 63 / 88;
    color: theme('colors.beige.900');
    text-align: left;
}
.tcg-frame {
    position: relative;
    height: 100%;
    padding: 4cqw;
    border-radius: 5cqw;
    box-shadow: theme('boxShadow.lift');
}
.tcg-under {
    position: absolute;
    inset: 0;
    border-radius: 5cqw;
    box-shadow: 0 0 0 0.4cqw rgba(44, 35, 26, 0.35);
}
.tcg-under-1 { transform: translate(1.2cqw, 1.2cqw); }
.tcg-under-2 { transform: translate(2.4cqw, 2.4cqw); }
.tcg-count {
    position: absolute;
    z-index: 1;
    top: -3cqw;
    right: -1.5cqw;
    padding: 1.4cqw 4cqw;
    border-radius: 99px;
    background: theme('colors.alert.700');
    color: #fff;
    font-size: max(13px, 5cqw);
    font-weight: 900;
    box-shadow: theme('boxShadow.card');
}
.tcg-normal { background: #E3C15A; }
.tcg-rare { background: linear-gradient(135deg, #8E9CA8, #E9EEF2 30%, #A3B0BB 55%, #F4F7F9 75%, #8E9CA8); }
.tcg-legend { background: linear-gradient(135deg, #A97A12, #FBE7A1 28%, #C9971F 52%, #FFF3C4 74%, #A97A12); }
.tcg-panel {
    display: flex;
    flex-direction: column;
    height: 100%;
    padding: 0 3.5cqw;
    border-radius: 2.5cqw;
    background: linear-gradient(160deg, #fff, var(--panel) 45%);
    box-shadow: 0 0 0 0.4cqw rgba(44, 35, 26, 0.35);
}
.tcg-head {
    display: flex;
    flex: none;
    align-items: center;
    justify-content: space-between;
    gap: 3cqw;
    height: 15cqw;
}
.tcg-name {
    display: -webkit-box;
    overflow: hidden;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    font-size: 5.4cqw;
    font-weight: 900;
    line-height: 1.15;
    letter-spacing: -0.02em;
}
.tcg-score {
    flex: none;
    font-size: 9cqw;
    font-weight: 900;
    line-height: 1;
    color: theme('colors.alert.700');
    font-variant-numeric: tabular-nums;
}
.tcg-score span { margin-right: 1cqw; font-size: 4.2cqw; }
.tcg-art {
    position: relative;
    flex: none;
    aspect-ratio: 1;
    overflow: hidden;
    border: 1.2cqw solid #F7EFD8;
    outline: 0.4cqw solid rgba(44, 35, 26, 0.45);
}
.tcg-strip {
    display: flex;
    flex: none;
    justify-content: space-between;
    margin: 1.8cqw 3cqw 0;
    padding: 0.8cqw 3cqw;
    border-radius: 1cqw;
    background: #F7EFD8;
    font-size: 3.9cqw;
    font-weight: 700;
}
.tcg-versus {
    display: flex;
    flex: 1;
    align-items: center;
    gap: 3cqw;
    min-height: 0;
    font-size: 4.8cqw;
    font-weight: 800;
    line-height: 1.2;
}
.tcg-versus p {
    display: -webkit-box;
    overflow: hidden;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
}
.tcg-versus .tcg-rival {
    margin-top: 0.4cqw;
    font-size: 3.9cqw;
    font-weight: 700;
    -webkit-line-clamp: 1;
}
.tcg-vs {
    display: grid;
    flex: none;
    place-items: center;
    width: 10cqw;
    height: 10cqw;
    border-radius: 50%;
    background: theme('colors.beige.900');
    color: #fff;
    font-size: 4.2cqw;
    font-weight: 900;
    font-style: italic;
}
.tcg-foot {
    display: flex;
    flex: none;
    justify-content: space-between;
    padding: 1.4cqw 0 1.8cqw;
    border-top: 0.3cqw solid rgba(44, 35, 26, 0.35);
    font-size: 3.9cqw;
    font-weight: 800;
}
.tcg-records {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    margin-bottom: 3.5cqw;
    padding: 0 4cqw;
    border-radius: 1.5cqw;
    background: rgba(255, 253, 247, 0.88);
}
.tcg-records > div { padding: 3.5cqw 0; }
.tcg-records > div + div { border-top: 1px solid theme('colors.beige.300'); }
.tcg-records dt { font-size: max(12px, 3.9cqw); font-weight: 900; color: theme('colors.alert.700'); }
.tcg-records dd {
    margin-top: 1cqw;
    font-size: max(13px, 4cqw);
    line-height: 1.6;
    white-space: pre-line;
    overflow-wrap: break-word;
}
.tcg-records .is-empty { color: theme('colors.beige.600'); }
</style>
