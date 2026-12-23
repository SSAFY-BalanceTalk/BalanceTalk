<script setup>
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth.js'
import { useCardStore } from '../stores/cards.js'
import { useUiStore } from '../stores/ui.js'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const ui = useUiStore()
const { isLoggedIn, currentUser, isAdmin } = storeToRefs(auth)
const { isMobileMenuOpen } = storeToRefs(ui)
const { collectedCards } = storeToRefs(useCardStore())
const { openAuthModal } = ui

const activeTab = computed(() => route.name)

const navItems = computed(() => [
  { id: 'lobby', label: '대전 로비', show: true },
  { id: 'records', label: '내 정보 · 카드도감', show: isLoggedIn.value, count: collectedCards.value.length },
  { id: 'suggestTopic', label: '주제 제안', show: isLoggedIn.value && !isAdmin.value },
  { id: 'adminTopics', label: '주제 관리', show: isAdmin.value },
].filter((item) => item.show))

const goTo = (name) => {
  isMobileMenuOpen.value = false
  router.push({ name })
}

const leaveBattleRoom = () => goTo('lobby')

const logout = async () => {
  if (route.name === 'battle' && await router.push({ name: 'lobby' })) return
  auth.logout()
  if (route.meta.requiresAuth) router.push({ name: 'lobby' })
}
</script>

<template>
<header class="note-header sticky top-0 z-40 border-b border-beige-200/80 bg-beige-50/85 backdrop-blur-md">
    <div class="mx-auto flex h-16 max-w-6xl items-center justify-between gap-4 px-4 sm:px-6">

        <!-- 로고 -->
        <a href="#" @click.prevent="goTo('lobby')" class="group flex items-center gap-2.5">
            <span class="flex h-8 w-8 items-center justify-center rounded-lg note-logo bg-forest-800 text-[11px] font-black tracking-tighter text-beige-50 transition group-hover:rotate-[-6deg]">
                VS
            </span>
            <span class="note-wordmark text-base font-black tracking-tight text-beige-900 sm:text-lg">BALANCE TALK</span>
            <span class="hidden rounded-full border border-forest-800/20 bg-forest-800/5 px-2 py-0.5 text-[11px] font-bold text-forest-800 sm:inline-block">
                1대1 논리배틀
            </span>
        </a>

        <!-- 데스크톱 메뉴 -->
        <nav class="hidden items-center gap-1 text-sm font-semibold md:flex">
            <button
                v-for="item in navItems"
                :key="item.id"
                @click="goTo(item.id)"
                :class="activeTab === item.id
                    ? 'bg-beige-200/80 text-beige-900'
                    : 'text-beige-600 hover:bg-beige-200/50 hover:text-beige-900'"
                class="flex h-9 items-center gap-1.5 rounded-full px-4 transition">
                {{ item.label }}
                <span
                    v-if="item.count !== undefined"
                    class="min-w-[20px] rounded-full bg-olive-600 px-1.5 text-center text-[11px] font-bold leading-5 text-white">
                    {{ item.count }}
                </span>
            </button>
        </nav>

        <div class="hidden items-center gap-2 md:flex">
            <template v-if="activeTab === 'battle'">
                <button @click="leaveBattleRoom" class="btn btn-md btn-dark">← 로비로 나가기</button>
                <div class="mx-1 h-5 w-px bg-beige-300"></div>
            </template>

            <template v-if="!isLoggedIn">
                <button @click="openAuthModal('login')" class="btn btn-md btn-dark">로그인</button>
            </template>

            <template v-else>
                <div class="flex items-center gap-2 rounded-full border border-beige-200 bg-white/60 py-1 pl-1 pr-1">
                    <span class="flex h-7 w-7 items-center justify-center rounded-full bg-forest-800 text-xs font-black text-beige-50">
                        {{ currentUser.nickname.charAt(0) }}
                    </span>
                    <span class="max-w-[8rem] truncate text-xs font-bold text-beige-900">{{ currentUser.nickname }}</span>
                    <button @click="logout" class="btn btn-sm btn-ghost h-7 px-2.5 text-[11px]">로그아웃</button>
                </div>
            </template>
        </div>

        <button @click="isMobileMenuOpen = !isMobileMenuOpen" class="icon-btn md:hidden" :aria-label="isMobileMenuOpen ? '메뉴 닫기' : '메뉴 열기'">
            <svg v-if="!isMobileMenuOpen" class="h-6 w-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 7h16M4 12h16M4 17h16"></path>
            </svg>
            <svg v-else class="h-6 w-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 6l12 12M18 6L6 18"></path>
            </svg>
        </button>
    </div>

    <!-- 모바일 메뉴 -->
    <div v-if="isMobileMenuOpen" class="note-mobile-menu animate-fade-up space-y-1 border-t border-beige-200 bg-beige-50 px-4 pb-5 pt-3 md:hidden">
        <div v-if="isLoggedIn" class="mb-2 flex items-center gap-3 rounded-2xl bg-beige-100 px-4 py-3">
            <span class="flex h-9 w-9 items-center justify-center rounded-full bg-forest-800 text-sm font-black text-beige-50">
                {{ currentUser.nickname.charAt(0) }}
            </span>
            <div class="min-w-0">
                <p class="truncate text-sm font-extrabold text-beige-900">{{ currentUser.nickname }}</p>
                <p class="text-[11px] font-semibold text-beige-600">카드 {{ collectedCards.length }}장 보유</p>
            </div>
        </div>

        <button
            v-for="item in navItems"
            :key="item.id"
            @click="goTo(item.id)"
            :class="activeTab === item.id ? 'bg-beige-200/70 text-beige-900' : 'text-beige-700 hover:bg-beige-100'"
            class="flex w-full items-center justify-between rounded-xl px-4 py-3 text-left text-sm font-bold transition">
            <span>{{ item.label }}</span>
            <span v-if="item.count !== undefined" class="badge bg-olive-600 text-white">{{ item.count }}장</span>
        </button>

        <button v-if="activeTab === 'battle'" @click="leaveBattleRoom(); isMobileMenuOpen = false" class="btn btn-lg btn-dark mt-2 w-full rounded-xl">
            ← 로비로 나가기
        </button>

        <div class="flex gap-2 pt-2">
            <template v-if="!isLoggedIn">
                <button @click="openAuthModal('login'); isMobileMenuOpen = false" class="btn btn-md btn-dark w-full rounded-xl">로그인</button>
            </template>
            <button v-else @click="logout(); isMobileMenuOpen = false" class="btn btn-md btn-outline w-full rounded-xl">
                로그아웃
            </button>
        </div>
    </div>
</header>
</template>
