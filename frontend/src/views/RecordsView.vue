<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import TradingCard from '../components/TradingCard.vue'
import { fetchMyStats } from '../api/user.js'
import { getGrade } from '../utils/grade.js'
import { stackCards } from '../utils/cardStack.js'
import { useAuthStore } from '../stores/auth.js'
import { useCardStore } from '../stores/cards.js'
import { useUiStore } from '../stores/ui.js'
import { NICKNAME_MAX, nicknameError } from '../utils/nickname.js'

const router = useRouter()
const auth = useAuthStore()
const ui = useUiStore()
const { currentUser, isLoggedIn } = storeToRefs(auth)
const cardStore = useCardStore()
const { selectedStack, collectedCards } = storeToRefs(cardStore)
const stacks = computed(() => stackCards(collectedCards.value))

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
</script>

<template>
<main class="mx-auto w-full max-w-5xl flex-1 space-y-10 px-4 py-8 sm:py-10">

    <!-- 프로필 -->
    <section class="note-profile relative overflow-hidden rounded-3xl bg-forest-800 p-6 text-beige-50 shadow-lift sm:p-8">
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
                    승리 카드 <span class="text-beige-500">{{ stacks.length }}종</span>
                </h3>
            </div>
            <p class="hidden text-xs text-beige-600 sm:block">같은 카드를 3장 모으면 RARE, 5장 모으면 LEGEND가 돼요</p>
        </div>

        <div v-if="collectedCards.length === 0" class="rounded-3xl border border-dashed border-beige-300 bg-beige-100/50 px-6 py-14 text-center">
            <p class="font-extrabold text-beige-900">아직 수집한 카드가 없어요</p>
            <p class="mt-1 text-sm text-beige-600">대전에서 승리하면 내 주장이 카드로 남습니다.</p>
        </div>

        <div v-else class="grid grid-cols-1 gap-x-6 gap-y-9 pt-2 sm:grid-cols-2 md:grid-cols-3">
            <button
                v-for="stack in stacks"
                :key="stack.key"
                type="button"
                @click="selectedStack = stack.cards"
                :aria-label="`${stack.cards[0].claim} 카드 ${stack.cards.length}장 보기`"
                class="note-pin group rounded-2xl text-left transition duration-200 hover:-translate-y-1">
                <TradingCard :card="stack.cards[0]" :count="stack.cards.length" stacked />
            </button>
        </div>
    </section>
</main>
</template>
