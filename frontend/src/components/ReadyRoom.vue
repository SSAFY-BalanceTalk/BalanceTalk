<script setup>
import { computed, ref } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth.js'
import { useBattleStore } from '../stores/battle.js'
import { useLobbyStore } from '../stores/lobby.js'
import { useUiStore } from '../stores/ui.js'

const router = useRouter()
const battle = useBattleStore()
const { currentUser } = storeToRefs(useAuthStore())
const lobby = useLobbyStore()
const { getCategoryLabel } = lobby
const ui = useUiStore()
const {
  currentRoom, phaseDurations,
  opponentJoined, opponentReady, meReady, isHost, opponentName,
} = storeToRefs(battle)

const canStart = computed(() => isHost.value && meReady.value && opponentReady.value)

// 초대 코드·링크 복사
const inviteLink = computed(() => `${location.origin}/invite/${currentRoom.value.inviteCode}`)
const copied = ref('')
const copy = async (kind) => {
  const text = kind === 'code' ? currentRoom.value.inviteCode : inviteLink.value
  try {
    await navigator.clipboard.writeText(text)
    copied.value = kind
    setTimeout(() => { if (copied.value === kind) copied.value = '' }, 1500)
  } catch {
    ui.showToast('복사하지 못했어요. 직접 선택해서 복사해 주세요.')
  }
}
const renewCode = async () => {
  if (!await lobby.renew()) return
  ui.showToast('새 초대 코드를 만들었어요. 예전 코드는 더 이상 쓸 수 없어요.')
}

const steps = computed(() => [
  { no: 1, title: '핵심 근거', sec: phaseDurations.value.step1 },
  { no: 2, title: '자유 반박', sec: phaseDurations.value.step2 },
  { no: 3, title: '최후 변론', sec: phaseDurations.value.step3 },
])

const guideText = computed(() => {
  if (!opponentJoined.value) return '상대가 입장하면 두 사람의 준비 상태를 확인할 수 있어요.'
  if (!meReady.value) return '준비가 되면 준비 완료를 눌러 주세요.'
  if (!opponentReady.value) return '상대가 준비하는 중이에요.'
  return isHost.value ? '두 사람 모두 준비됐어요.' : '방장이 게임을 시작하기를 기다리고 있어요.'
})
</script>

<template>
<section class="mx-auto flex w-full max-w-xl flex-col gap-6 py-2">

    <!-- 방 정보 -->
    <div class="text-center">
        <div class="flex items-center justify-center gap-1.5 text-[11px] font-bold text-beige-600">
            <span class="font-mono">#{{ currentRoom.id }}</span>
            <span class="text-beige-300">·</span>
            <span>{{ getCategoryLabel(currentRoom.category) }}</span>
        </div>
        <h2 class="mt-1 text-2xl font-black tracking-tight text-beige-900 sm:text-[28px]">{{ currentRoom.title }}</h2>
        <div class="mt-3 flex flex-wrap justify-center gap-1.5">
            <span v-for="step in steps" :key="step.no" class="badge border border-beige-200 bg-white/70 text-beige-700">
                <span class="text-beige-400">STEP {{ step.no }}</span> {{ step.title }} {{ step.sec }}초
            </span>
        </div>
    </div>

    <div v-if="isHost" class="flex flex-wrap justify-center gap-2">
        <button class="btn btn-sm btn-outline" @click="lobby.openForm('settings')">방 설정</button>
        <button class="btn btn-sm btn-outline" @click="lobby.openForm('access')">공개 설정</button>
        <button v-if="!currentRoom.inviteCode" class="btn btn-sm btn-outline" @click="renewCode">초대 코드 발급</button>
    </div>
    <!-- 초대 코드 -->
    <div v-if="isHost && currentRoom.inviteCode" class="flex flex-wrap items-center justify-center gap-2 rounded-2xl border border-beige-200 bg-white/70 px-4 py-3 shadow-card">
        <span class="text-xs font-bold text-beige-600">{{ currentRoom.isPrivate ? '🔒 비공개 방 · ' : '' }}초대 코드</span>
        <span class="rounded-lg bg-beige-100 px-3 py-1 font-mono text-lg font-black tracking-[0.25em] text-beige-900">{{ currentRoom.inviteCode }}</span>
        <button @click="copy('code')" class="btn btn-sm btn-outline">{{ copied === 'code' ? '✓ 복사됨' : '코드 복사' }}</button>
        <button @click="copy('link')" class="btn btn-sm btn-outline">{{ copied === 'link' ? '✓ 복사됨' : '링크 복사' }}</button>
        <button @click="renewCode" class="btn btn-sm btn-ghost" title="새 코드를 만들면 예전 코드는 쓸 수 없어요">↻ 새 코드</button>
    </div>

    <!-- 플레이어 + 주제 카드: 상대는 왼쪽, 나는 오른쪽 -->
    <div class="grid grid-cols-[1fr_auto_1fr] items-start gap-3 sm:gap-5">

        <!-- 상대 -->
        <div class="flex flex-col gap-3">
            <div
                :class="opponentJoined ? 'border-beige-300 bg-beige-100' : 'border-dashed border-beige-300 bg-beige-100/50'"
                class="flex items-center gap-3 rounded-2xl border p-3 transition">
                <span
                    :class="opponentJoined ? 'border border-beige-300 bg-beige-50 text-beige-900' : 'animate-pulse bg-beige-200 text-beige-400'"
                    class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full text-sm font-black">
                    {{ opponentJoined ? opponentName.charAt(0) : '?' }}
                </span>
                <div class="min-w-0">
                    <p class="truncate text-sm font-extrabold text-beige-900">{{ opponentJoined ? opponentName : '기다리는 중…' }}</p>
                    <p v-if="opponentJoined" class="text-[11px] font-bold" :class="opponentReady ? 'text-olive-700' : 'text-beige-600'">
                        {{ (!isHost ? '방장 · ' : '') + (opponentReady ? '✓ 준비 완료' : '준비 중') }}
                    </p>
                    <p v-else class="text-[11px] text-beige-500">빈 자리</p>
                </div>
            </div>

            <div class="flex aspect-[4/5] w-full flex-col items-center justify-center gap-2 rounded-2xl border border-beige-300 bg-[repeating-linear-gradient(135deg,#F4EFE6_0_10px,#E8DFD1_10px_20px)] shadow-card">
                <span class="text-5xl font-black text-beige-500/70">?</span>
                <span class="text-[11px] font-bold text-beige-700">상대 주장</span>
            </div>
        </div>

        <span class="mt-28 text-lg font-black italic text-beige-400 sm:mt-36 sm:text-2xl">VS</span>

        <!-- 나 -->
        <div class="flex flex-col gap-3">
            <div class="flex items-center flex-row-reverse gap-3 rounded-2xl border border-tide-800 bg-tide-800 p-3 text-right text-white">
                <span class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-tide-100 text-sm font-black text-tide-800">
                    {{ currentUser.nickname.charAt(0) }}
                </span>
                <div class="min-w-0">
                    <p class="truncate text-sm font-extrabold">{{ currentUser.nickname }} <span class="text-xs font-bold text-tide-200">(나)</span></p>
                    <p class="text-[11px] font-bold text-tide-100">
                        {{ (isHost ? '방장 · ' : '') + (meReady ? '✓ 준비 완료' : '준비 전') }}
                    </p>
                </div>
            </div>

            <div class="flex aspect-[4/5] w-full flex-col items-center justify-center gap-2 rounded-2xl border border-tide-800 bg-[repeating-linear-gradient(135deg,#273F54_0_10px,#2E4A62_10px_20px)] shadow-card">
                <span class="text-5xl font-black text-tide-200/70">?</span>
                <span class="text-[11px] font-bold text-tide-100">나의 주장</span>
            </div>
        </div>
    </div>

    <!-- 안내 + 버튼 -->
    <div class="flex flex-col items-center gap-3">
        <p class="text-sm font-semibold text-beige-600">{{ guideText }}</p>
        <div class="flex w-full max-w-sm gap-2">
            <button @click="router.push({ name: 'lobby' })" class="btn btn-lg btn-outline flex-1 rounded-xl">나가기</button>
            <button :disabled="lobby.busy" @click="battle.toggleReady()" :class="meReady ? 'btn-soft' : 'btn-primary'" class="btn btn-lg flex-[2] rounded-xl">
                {{ meReady ? '준비 취소' : '준비 완료' }}
            </button>
            <button v-if="canStart" :disabled="lobby.busy" @click="lobby.startGame()"
                    class="btn btn-lg btn-primary flex-[2]">게임 시작</button>
        </div>
    </div>
</section>
</template>
