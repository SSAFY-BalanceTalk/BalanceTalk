<script setup>
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import ClaimArt from './ClaimArt.vue'
import { useAuthStore } from '../stores/auth.js'
import { useBattleStore } from '../stores/battle.js'

const router = useRouter()
const battle = useBattleStore()
const { isLoggedIn } = storeToRefs(useAuthStore())
const { battleTopic, currentRoom, isJudgeModalOpen, isJudging } = storeToRefs(battle)

const closeJudgeAndGoLobby = () => {
  battle.collectRewardAndClose()
  router.push({ name: 'lobby' })
}

// 판정 결과 (지금은 고정값, AI 연동 후 서버 응답으로 바뀝니다)
const result = {
  a: { total: 88, logic: 90, rebuttal: 86 },
  b: { total: 79, logic: 81, rebuttal: 77 },
}
const metrics = [
  { key: 'logic', label: '논리' },
  { key: 'rebuttal', label: '반박' },
]
</script>

<template>
<Transition name="modal">
<div v-if="isJudgeModalOpen" class="modal-backdrop">
    <div class="modal-panel max-w-lg">

        <!-- 판정 중 -->
        <div v-if="isJudging" class="px-6 py-16 text-center">
            <div class="relative mx-auto h-14 w-14">
                <div class="absolute inset-0 rounded-full border-4 border-beige-200"></div>
                <div class="absolute inset-0 animate-spin rounded-full border-4 border-olive-600 border-t-transparent"></div>
                <span class="absolute inset-0 flex items-center justify-center text-lg">🤖</span>
            </div>
            <h3 class="mt-5 text-lg font-black text-beige-900">AI 심판이 판정하고 있어요</h3>
            <p class="mt-1 text-sm text-beige-600">양측 근거와 반박을 비교하는 중...</p>
        </div>

        <div v-else>
            <!-- 결과 헤더 -->
            <div class="bg-forest-800 px-6 pb-6 pt-7 text-center text-beige-50">
                <span class="badge bg-beige-50/10 text-beige-100 ring-1 ring-inset ring-beige-50/20">🤖 AI 판정 결과</span>
                <p class="mt-3 text-4xl">🏆</p>
                <h3 class="mt-1 text-2xl font-black tracking-tight">A측 (나) 승리!</h3>
                <p class="mt-1 text-sm text-beige-200/80">{{ result.a.total - result.b.total }}점 차이로 이겼어요</p>
            </div>

            <div class="space-y-4 p-6">
                <!-- 점수 비교 -->
                <div class="grid grid-cols-[1fr_auto_1fr] items-center gap-3 text-center">
                    <div class="rounded-2xl border border-tide-200 bg-tide-50 py-3">
                        <p class="text-[11px] font-bold text-tide-700">A · 나</p>
                        <p class="text-3xl font-black tabular-nums text-tide-800">{{ result.a.total }}</p>
                    </div>
                    <span class="text-xs font-black italic text-beige-400">VS</span>
                    <div class="rounded-2xl border border-beige-200 bg-beige-100 py-3">
                        <p class="text-[11px] font-bold text-clay-700">B · 상대</p>
                        <p class="text-3xl font-black tabular-nums text-beige-600">{{ result.b.total }}</p>
                    </div>
                </div>

                <div class="space-y-2.5 rounded-2xl border border-beige-200 bg-white/60 p-4">
                    <div v-for="m in metrics" :key="m.key" class="grid grid-cols-[2.5rem_1fr_2.5rem] items-center gap-2 text-xs font-bold">
                        <span class="text-right tabular-nums text-tide-700">{{ result.a[m.key] }}</span>
                        <div class="relative flex h-2 overflow-hidden rounded-full bg-beige-200">
                            <div class="h-full bg-tide-500" :style="{ width: (result.a[m.key] / (result.a[m.key] + result.b[m.key])) * 100 + '%' }"></div>
                            <div class="h-full flex-1 bg-clay-200"></div>
                            <span class="absolute inset-y-0 left-1/2 w-px bg-white"></span>
                        </div>
                        <span class="tabular-nums text-clay-700">{{ result.b[m.key] }}</span>
                        <span class="col-start-2 -mt-1 text-center text-[10px] font-semibold text-beige-500">{{ m.label }}</span>
                    </div>
                </div>

                <!-- 카드 획득 -->
                <div class="flex items-center gap-3.5 rounded-2xl border border-olive-600/30 bg-olive-50 p-3">
                    <div class="h-14 w-14 shrink-0 overflow-hidden rounded-xl border border-olive-600/20"><ClaimArt :text="battleTopic.sideA" :category="currentRoom?.category" /></div>
                    <div class="min-w-0 flex-1">
                        <span class="badge mb-1 bg-olive-600 text-white">✨ {{ isLoggedIn ? '카드 획득' : '로그인 시 카드 획득' }}</span>
                        <p class="truncate text-sm font-extrabold text-beige-900">{{ battleTopic.sideA }}</p>
                    </div>
                </div>

                <!-- 총평 -->
                <div class="space-y-1 text-sm">
                    <p class="text-xs font-black text-beige-800">📋 AI 총평</p>
                    <p class="leading-relaxed text-beige-700">
                        A측은 구체적인 사례로 현실적 제약을 반박하며 논리적 일관성을 유지했습니다. B측은 핵심 반론에 대한 재반박이 부족했습니다.
                    </p>
                </div>

                <button @click="closeJudgeAndGoLobby" class="btn btn-lg btn-primary w-full rounded-xl">
                    {{ isLoggedIn ? '카드 받고 로비로' : '로비로 돌아가기' }}
                </button>
            </div>
        </div>
    </div>
</div>
</Transition>
</template>
