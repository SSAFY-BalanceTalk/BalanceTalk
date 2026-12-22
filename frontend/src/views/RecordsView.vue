<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import ClaimArt from '../components/ClaimArt.vue'
import { fetchMyStats } from '../api/user.js'
import { getRarity } from '../utils/claimArt.js'
import { getGrade } from '../utils/grade.js'
import { useAuthStore } from '../stores/auth.js'
import { useCardStore } from '../stores/cards.js'
import { useLobbyStore } from '../stores/lobby.js'
import { useUiStore } from '../stores/ui.js'
import { NICKNAME_MAX, nicknameError } from '../utils/nickname.js'

const router = useRouter()
const auth = useAuthStore()
const ui = useUiStore()
const { currentUser, isLoggedIn } = storeToRefs(auth)
const cardStore = useCardStore()
const { selectedCardDetail, collectedCards } = storeToRefs(cardStore)
const { getCategoryLabel } = useLobbyStore()

// 로그아웃하면 로비로 돌아갑니다.
watch(isLoggedIn, (loggedIn) => { if (!loggedIn) router.replace({ name: 'lobby' }) })

// 카드는 서버가 판정 뒤에 저장하므로, 도감에 들어올 때마다 최신 목록을 다시 불러옵니다.
onMounted(() => {
  if (!isLoggedIn.value) return
  cardStore.loadMyCards()
  loadStats()
})

// 전적: 불러오기 전이나 실패했을 때는 숫자 대신 '-'를 보여 줍니다.
const stats = ref(null)
const loadStats = async () => {
  try {
    stats.value = await fetchMyStats()
  } catch (e) {
    if (e.response?.status !== 401) ui.showToast('전적을 불러오지 못했어요.')
  }
}
const averageScore = computed(() => stats.value?.averageScore?.toFixed(1) ?? '-')

// 닉네임 변경: 이름 자리에서 바로 고칩니다.
const isEditingNickname = ref(false)
const nicknameInput = ref('')
const nicknameMessage = ref('')
const isSavingNickname = ref(false)
const nicknameField = ref(null)

const startEditNickname = async () => {
  nicknameInput.value = currentUser.value.nickname
  nicknameMessage.value = ''
  isEditingNickname.value = true
  await nextTick()
  nicknameField.value?.select()
}

const saveNickname = async () => {
  if (isSavingNickname.value) return
  const value = nicknameInput.value.trim()
  nicknameMessage.value = nicknameError(value)
  if (nicknameMessage.value) return
  if (value === currentUser.value.nickname) {
    isEditingNickname.value = false
    return
  }
  isSavingNickname.value = true
  try {
    await auth.saveNickname(value)
    isEditingNickname.value = false
    ui.showToast('닉네임을 바꿨어요.')
  } catch {
    nicknameMessage.value = '저장하지 못했어요. 다시 시도해 주세요.'
  } finally {
    isSavingNickname.value = false
  }
}

const frameClass = {
  legend: 'border-2 border-[#C9A227] bg-gradient-to-b from-[#FFF4D2] to-white',
  rare: 'border-2 border-[#A7B3BD] bg-gradient-to-b from-[#EEF2F5] to-white',
  normal: 'border border-beige-200 bg-white',
}
const rarityBadge = {
  legend: 'bg-[#C9A227] text-white',
  rare: 'bg-[#7E8C98] text-white',
  normal: 'bg-beige-200 text-beige-700',
}
</script>

<template>
<main class="mx-auto w-full max-w-5xl flex-1 space-y-10 px-4 py-8 sm:py-10">

    <!-- 프로필 -->
    <section class="relative overflow-hidden rounded-3xl bg-forest-800 p-6 text-beige-50 shadow-lift sm:p-8">
        <div class="pointer-events-none absolute -right-16 -top-16 h-56 w-56 rounded-full bg-olive-600/30 blur-2xl"></div>
        <div class="relative flex flex-col gap-6 sm:flex-row sm:items-center sm:justify-between">
            <div class="flex items-center gap-4">
                <div class="flex h-16 w-16 items-center justify-center rounded-2xl bg-beige-50 text-2xl font-black text-forest-800 shadow-card">
                    {{ currentUser.nickname.charAt(0) }}
                </div>
                <div>
                    <span v-if="stats" class="badge bg-olive-600 text-white">{{ getGrade(stats.winCount) }}</span>
                    <div v-if="!isEditingNickname" class="mt-1.5 flex items-center gap-2">
                        <h2 class="text-2xl font-black tracking-tight sm:text-[28px]">{{ currentUser.nickname }}</h2>
                        <button type="button" @click="startEditNickname" class="rounded-full bg-beige-50/10 px-2.5 py-1 text-[11px] font-bold text-beige-200 ring-1 ring-inset ring-beige-50/15 transition hover:bg-beige-50/20">
                            닉네임 변경
                        </button>
                    </div>
                    <form v-else @submit.prevent="saveNickname" @keydown.esc="isEditingNickname = false" class="mt-1.5">
                        <div class="flex flex-wrap items-center gap-2">
                            <input ref="nicknameField" v-model="nicknameInput" type="text" :maxlength="NICKNAME_MAX" aria-label="새 닉네임" class="field w-44 text-beige-900">
                            <button type="submit" :disabled="isSavingNickname" class="btn btn-sm btn-primary">{{ isSavingNickname ? '저장 중...' : '저장' }}</button>
                            <button type="button" :disabled="isSavingNickname" @click="isEditingNickname = false" class="btn btn-sm text-beige-200 hover:bg-beige-50/10">취소</button>
                        </div>
                        <p class="mt-1.5 text-xs font-semibold" :class="nicknameMessage ? 'text-red-300' : 'text-beige-200/80'">{{ nicknameMessage || '2~12자로 입력해 주세요.' }}</p>
                    </form>
                </div>
            </div>

            <dl class="grid grid-cols-3 divide-x divide-beige-50/15 rounded-2xl bg-beige-50/10 py-3 text-center ring-1 ring-inset ring-beige-50/15 sm:w-auto">
                <div class="px-4 sm:px-6">
                    <dt class="text-[11px] font-bold text-beige-200/80">수집 카드</dt>
                    <dd class="mt-0.5 text-xl font-black tabular-nums">{{ collectedCards.length }}<span class="ml-0.5 text-xs font-bold text-beige-200/80">장</span></dd>
                </div>
                <div class="px-4 sm:px-6">
                    <dt class="text-[11px] font-bold text-beige-200/80">승리</dt>
                    <dd class="mt-0.5 text-xl font-black tabular-nums">{{ stats?.winCount ?? '-' }}<span class="ml-0.5 text-xs font-bold text-beige-200/80">승</span></dd>
                </div>
                <div class="px-4 sm:px-6">
                    <dt class="text-[11px] font-bold text-beige-200/80">평균 점수</dt>
                    <dd class="mt-0.5 text-xl font-black tabular-nums">{{ averageScore }}<span v-if="averageScore !== '-'" class="ml-0.5 text-xs font-bold text-beige-200/80">점</span></dd>
                </div>
            </dl>
        </div>
    </section>

    <!-- 카드도감 -->
    <section class="space-y-4">
        <div class="flex items-end justify-between">
            <div>
                <p class="text-xs font-bold tracking-[0.2em] text-olive-700">COLLECTION</p>
                <h3 class="mt-1 text-xl font-extrabold tracking-tight text-beige-900">
                    승리 카드 <span class="text-beige-500">{{ collectedCards.length }}</span>
                </h3>
            </div>
            <p class="hidden text-xs text-beige-600 sm:block">카드를 누르면 그날의 논리를 다시 볼 수 있어요</p>
        </div>

        <div v-if="collectedCards.length === 0" class="rounded-3xl border border-dashed border-beige-300 bg-beige-100/50 px-6 py-14 text-center">
            <p class="font-extrabold text-beige-900">아직 수집한 카드가 없어요</p>
            <p class="mt-1 text-sm text-beige-600">대전에서 승리하면 내 주장이 카드로 남습니다.</p>
        </div>

        <div v-else class="grid grid-cols-1 gap-5 sm:grid-cols-2 md:grid-cols-3">
            <button
                v-for="card in collectedCards"
                :key="card.id"
                type="button"
                @click="selectedCardDetail = card"
                :class="frameClass[getRarity(card.score).key]"
                class="group flex flex-col overflow-hidden rounded-2xl p-2 text-left shadow-card transition duration-200 hover:-translate-y-1 hover:shadow-lift">

                <div class="relative aspect-[4/3] overflow-hidden rounded-xl bg-beige-200">
                    <ClaimArt :text="card.claim" :category="card.category" :image-url="card.imageUrl" class="transition duration-500 group-hover:scale-105" />
                    <div v-if="getRarity(card.score).key !== 'normal'" :class="'holo-' + getRarity(card.score).key" class="holo pointer-events-none absolute inset-0"></div>

                    <span class="badge absolute left-2.5 top-2.5 bg-beige-900/75 text-beige-50 backdrop-blur-sm">
                        {{ getCategoryLabel(card.category) }}
                    </span>
                    <span class="absolute right-2.5 top-2.5 flex h-11 w-11 flex-col items-center justify-center rounded-full bg-olive-600 text-white shadow-card ring-2 ring-white">
                        <span class="text-[8px] font-bold leading-none opacity-80">AI</span>
                        <span class="text-sm font-black leading-tight">{{ card.score }}</span>
                    </span>
                </div>

                <div class="flex flex-1 flex-col justify-between gap-3 px-2 pb-1.5 pt-3">
                    <div>
                        <h4 class="text-base font-extrabold leading-snug text-beige-900">"{{ card.claim }}"</h4>
                        <p class="mt-1.5 line-clamp-1 text-xs text-beige-600">
                            <span class="font-black italic text-beige-400">VS</span> {{ card.opponentClaim }}
                        </p>
                    </div>

                    <div class="flex items-center justify-between border-t border-dashed border-beige-200 pt-2.5 text-[11px] font-semibold text-beige-500">
                        <span class="flex items-center gap-1.5">
                            <span :class="rarityBadge[getRarity(card.score).key]" class="rounded px-1.5 py-px text-[9px] font-black tracking-wider">{{ getRarity(card.score).label }}</span>
                            {{ card.acquiredAt }}
                        </span>
                        <span class="font-mono font-bold text-beige-700">No.{{ String(card.id).padStart(3, '0') }}</span>
                    </div>
                </div>
            </button>
        </div>
    </section>
</main>
</template>
