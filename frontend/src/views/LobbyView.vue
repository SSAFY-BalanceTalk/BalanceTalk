<script setup>
import { computed, ref } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth.js'
import { useRoomEvents } from '../api/roomEvents.js'
import { useLobbyStore } from '../stores/lobby.js'
import { useUiStore } from '../stores/ui.js'

const router = useRouter()
const lobby = useLobbyStore()
const { selectedCategory, searchQuery, onlyWaiting, excludePrivate, categories, rooms, filteredRooms } = storeToRefs(lobby)
const { getCategoryLabel, resetFilters } = lobby

const waitingCount = computed(() => rooms.value.filter((room) => room.status === 'waiting').length)
const playingCount = computed(() => rooms.value.filter((room) => room.status === 'playing').length)

const formatPhases = (room) => {
  const cfg = room.phaseConfig
  if (!cfg) return room.timeLimit
  return `${cfg.step1}s · ${cfg.step2}s · ${cfg.step3}s`
}

const ui = useUiStore()
const auth = useAuthStore()

// 방 만들기·코드 입장·방 입장은 로그인해야 할 수 있어요.
const openCreate = () => auth.requireLogin(() => lobby.openForm())
const openPractice = () => auth.requireLogin(() => router.push({ name: 'practice' }))
const openCodeJoin = () => auth.requireLogin(() => ui.openJoinModal('code'))
const enterRoom = room => auth.requireLogin(async () => {
  if (await lobby.enter(room)) router.push({ name: 'battle', params: { id: room.id } })
})
const failed = ref(false)
const refresh = async () => {
  try {
    await lobby.refresh(true)
    failed.value = false
  } catch {
    failed.value = true
  }
}
useRoomEvents('/topic/lobby', refresh, 5000)
</script>

<template>
<main class="flex flex-1 flex-col">

    <!-- 히어로 -->
    <section class="relative overflow-hidden border-b border-beige-200 bg-beige-100">
        <div class="pointer-events-none absolute inset-0 opacity-[0.35] [background-image:radial-gradient(#D5C7B2_1px,transparent_1px)] [background-size:18px_18px]"></div>

        <div class="relative mx-auto max-w-5xl px-4 pb-7 pt-10 text-center sm:pb-9 sm:pt-12">
            <p class="text-xs font-bold tracking-[0.2em] text-olive-700">A OR B · 1 VS 1</p>
            <h1 class="mt-2 text-[28px] font-black leading-tight tracking-tight text-beige-900 sm:text-4xl">
                주제별 1대1 논리 배틀
            </h1>
            <p class="mx-auto mt-3 max-w-md text-sm leading-relaxed text-beige-600">
                근거, 반박, 최후 변론 3단계로 맞붙고 AI 심판이 판정합니다.
            </p>

            <div class="mt-5 flex items-center justify-center gap-2 text-xs font-bold">
                <span class="badge border border-beige-300 bg-beige-50 text-beige-800">
                    <span class="h-1.5 w-1.5 rounded-full bg-olive-600"></span> 대기 {{ waitingCount }}
                </span>
                <span class="badge border border-beige-300 bg-beige-50 text-beige-800">
                    <span class="h-1.5 w-1.5 animate-pulse rounded-full bg-clay-500"></span> 진행 {{ playingCount }}
                </span>
            </div>

            <button @click="openPractice" class="btn btn-md btn-soft mt-4">🤖 AI 판정 연습</button>

            <!-- 카테고리 -->
            <div class="no-scrollbar -mx-4 mt-7 flex gap-2 overflow-x-auto px-4 sm:mx-0 sm:flex-wrap sm:justify-center sm:px-0">
                <button
                    v-for="cat in categories"
                    :key="cat.id"
                    @click="selectedCategory = cat.id"
                    :class="selectedCategory === cat.id
                        ? 'border-beige-800 bg-beige-800 text-beige-50 shadow-card'
                        : 'border-beige-300 bg-beige-50 text-beige-800 hover:border-beige-400 hover:bg-white'"
                    class="h-9 shrink-0 rounded-full border px-4 text-xs font-bold transition sm:h-10 sm:px-5 sm:text-sm">
                    {{ cat.label }}
                </button>
            </div>
        </div>
    </section>

    <section class="mx-auto w-full max-w-5xl space-y-5 px-4 py-8 sm:py-10">

        <!-- 목록 툴바: 제목(왼쪽) · 찾기(가운데) · 방 만들기/코드 입장(오른쪽) -->
        <div class="grid grid-cols-2 items-center gap-3 lg:grid-cols-[1fr_auto_1fr]">
            <div class="flex items-baseline gap-2">
                <h2 class="text-xl font-extrabold tracking-tight text-beige-900">대전 목록</h2>
                <span class="text-sm font-bold text-beige-500">{{ filteredRooms.length }}</span>
            </div>

            <div class="flex items-center justify-end gap-2 lg:order-3">
                <button @click="openCodeJoin" class="btn btn-md btn-outline">🎟️ 코드로 입장</button>
                <button @click="openCreate" class="btn btn-md btn-primary">
                    <svg class="h-4 w-4" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><path stroke-linecap="round" d="M12 5v14M5 12h14" /></svg>
                    방 만들기
                </button>
            </div>

            <div class="col-span-2 flex flex-wrap items-center justify-center gap-2 lg:order-2 lg:col-span-1">
                <div class="relative w-full sm:w-56">
                    <svg class="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-beige-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
                    </svg>
                    <input
                        v-model="searchQuery"
                        type="text"
                        placeholder="방 제목, 방장 검색"
                        class="field h-10 rounded-full py-0 pl-10">
                </div>

                <label
                    :class="onlyWaiting ? 'border-olive-600 bg-olive-50 text-olive-700' : 'border-beige-300 bg-beige-50 text-beige-700 hover:border-beige-400'"
                    class="flex h-10 cursor-pointer select-none items-center gap-1.5 rounded-full border px-3.5 text-xs font-bold transition">
                    <input v-model="onlyWaiting" type="checkbox" class="sr-only">
                    <svg v-if="onlyWaiting" class="h-3.5 w-3.5" fill="none" stroke="currentColor" stroke-width="3" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7" /></svg>
                    대기방만
                </label>
                <label
                    :class="excludePrivate ? 'border-olive-600 bg-olive-50 text-olive-700' : 'border-beige-300 bg-beige-50 text-beige-700 hover:border-beige-400'"
                    class="flex h-10 cursor-pointer select-none items-center gap-1.5 rounded-full border px-3.5 text-xs font-bold transition">
                    <input v-model="excludePrivate" type="checkbox" class="sr-only">
                    <svg v-if="excludePrivate" class="h-3.5 w-3.5" fill="none" stroke="currentColor" stroke-width="3" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7" /></svg>
                    비공개 제외
                </label>
            </div>
        </div>

        <button v-if="lobby.active" class="btn btn-md btn-outline mb-4" @click="enterRoom(lobby.active)">
            참여 중인 방으로 돌아가기 · {{ lobby.active.title }}
        </button>
        <p v-if="!auth.isLoggedIn" class="py-10 text-center">로그인하면 대기방 목록을 볼 수 있어요.</p>
        <button v-else-if="failed" class="btn btn-outline" @click="refresh">방 목록 다시 불러오기</button>
        <div v-else-if="filteredRooms.length === 0" class="rounded-3xl border border-dashed border-beige-300 bg-beige-100/50 px-6 py-14 text-center">
            <p class="text-3xl">🫥</p>
            <p class="mt-3 font-extrabold text-beige-900">조건에 맞는 방이 없어요</p>
            <p class="mt-1 text-sm text-beige-600">필터를 바꾸거나 직접 방을 만들어 보세요.</p>
            <div class="mt-5 flex justify-center gap-2">
                <button @click="resetFilters" class="btn btn-md btn-outline">필터 초기화</button>
                <button @click="openCreate" class="btn btn-md btn-primary">방 만들기</button>
            </div>
        </div>

        <!-- 방 카드 -->
        <div v-else class="grid grid-cols-1 gap-4 md:grid-cols-2 md:gap-5">
            <article
                v-for="room in filteredRooms"
                :key="room.id"
                class="group flex flex-col gap-4 rounded-2xl border border-beige-200 bg-white/60 p-5 shadow-card transition duration-200 hover:-translate-y-0.5 hover:border-beige-300 hover:bg-white/80 hover:shadow-lift">

                <!-- 메타 -->
                <div class="flex items-center justify-between gap-2">
                    <div class="flex min-w-0 items-center gap-1.5">
                        <span
                            :class="room.status === 'waiting' ? 'bg-olive-50 text-olive-700' : 'bg-clay-50 text-clay-700'"
                            class="badge">
                            <span
                                :class="room.status === 'waiting' ? 'bg-olive-600' : 'animate-pulse bg-clay-500'"
                                class="h-1.5 w-1.5 rounded-full"></span>
                            {{ room.status === 'waiting' ? '대기중' : '게임중' }}
                        </span>
                        <span class="badge truncate bg-beige-100 text-beige-700">{{ getCategoryLabel(room.category) }}</span>
                        <span v-if="room.isPrivate" class="badge bg-beige-100 text-beige-700" title="비공개 방">🔒 비공개</span>
                    </div>
                    <span class="shrink-0 font-mono text-[11px] font-semibold text-beige-500">#{{ room.id }}</span>
                </div>

                <!-- 제목 -->
                <div>
                    <h3 class="line-clamp-1 text-base font-extrabold tracking-tight text-beige-900 sm:text-lg">{{ room.title }}</h3>
                </div>

                <!-- 하단 -->
                <div class="mt-auto flex items-center justify-between gap-3 border-t border-beige-200/80 pt-4">
                    <div class="flex min-w-0 items-center gap-3 text-xs text-beige-600">
                        <span class="flex min-w-0 items-center gap-1.5">
                            <span class="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-beige-200 text-[10px] font-black text-beige-800">
                                {{ room.host.charAt(0) }}
                            </span>
                            <strong class="truncate font-bold text-beige-800">{{ room.host }}</strong>
                        </span>
                        <span class="flex shrink-0 items-center gap-1 font-semibold" :title="'단계별 시간: ' + room.timeLimit">
                            <svg class="h-3.5 w-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="13" r="8" /><path stroke-linecap="round" d="M12 9v4l2 2M10 2h4" /></svg>
                            <span class="hidden sm:inline">{{ formatPhases(room) }}</span>
                        </span>
                        <span class="flex shrink-0 items-center gap-1 font-bold" :class="room.status === 'waiting' ? 'text-olive-700' : 'text-beige-600'">
                            <span class="flex gap-0.5">
                                <span v-for="n in 2" :key="n" :class="n <= room.players ? 'bg-current' : 'border border-current'" class="h-2 w-2 rounded-full"></span>
                            </span>
                            {{ room.players }}/2
                        </span>
                    </div>
                    <button
                        v-if="room.status === 'waiting'"
                        :disabled="lobby.busy || (room.players >= 2 && lobby.active?.id !== room.id)" @click="enterRoom(room)"
                        class="btn btn-md btn-primary shrink-0">
                        <svg v-if="room.isPrivate" class="h-3.5 w-3.5" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><rect x="5" y="11" width="14" height="10" rx="2" /><path stroke-linecap="round" d="M8 11V8a4 4 0 018 0v3" /></svg>
                        입장하기
                    </button>
                    <span v-else class="btn btn-md shrink-0 cursor-default bg-beige-100 text-beige-500">
                        게임 중
                    </span>
                </div>
            </article>
        </div>
    </section>
</main>
</template>
