<script setup>
import { storeToRefs } from 'pinia'
import { useAuthStore } from '../stores/auth.js'
import { useUiStore } from '../stores/ui.js'

const auth = useAuthStore()
const { isAuthModalOpen } = storeToRefs(useUiStore())
</script>

<template>
<Transition name="modal">
<div v-if="isAuthModalOpen" @click.self="isAuthModalOpen = false" class="modal-backdrop">
    <div class="modal-panel max-w-sm">
        <div class="relative px-6 pb-2 pt-6">
            <button @click="isAuthModalOpen = false" class="icon-btn absolute right-4 top-4" aria-label="닫기">
                <svg class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" d="M6 6l12 12M18 6L6 18" /></svg>
            </button>
            <h3 class="text-xl font-black tracking-tight text-beige-900">논리 배틀에 참가하기</h3>
            <p class="mt-1 text-sm text-beige-600">로그인하고 승리 카드를 모아 보세요.</p>
        </div>

        <div class="px-6 pb-6 pt-4">
            <button type="button" @click="auth.loginWithGoogle()" class="btn btn-lg btn-outline w-full gap-2 rounded-xl">
                <svg class="h-5 w-5" viewBox="0 0 48 48" aria-hidden="true">
                    <path fill="#FFC107" d="M43.6 20.5H42V20H24v8h11.3C33.7 32.7 29.2 36 24 36c-6.6 0-12-5.4-12-12s5.4-12 12-12c3.1 0 5.8 1.2 7.9 3.1l5.7-5.7C34 6.1 29.3 4 24 4 12.9 4 4 12.9 4 24s8.9 20 20 20 20-8.9 20-20c0-1.3-.1-2.4-.4-3.5z"/>
                    <path fill="#FF3D00" d="M6.3 14.7l6.6 4.8C14.7 15.1 19 12 24 12c3.1 0 5.8 1.2 7.9 3.1l5.7-5.7C34 6.1 29.3 4 24 4 16.3 4 9.7 8.3 6.3 14.7z"/>
                    <path fill="#4CAF50" d="M24 44c5.2 0 9.9-2 13.4-5.2l-6.2-5.2C29.2 35.1 26.7 36 24 36c-5.2 0-9.6-3.3-11.3-8l-6.5 5C9.5 39.6 16.2 44 24 44z"/>
                    <path fill="#1976D2" d="M43.6 20.5H42V20H24v8h11.3c-.8 2.2-2.2 4.2-4.1 5.6l6.2 5.2C37 39.2 44 34 44 24c0-1.3-.1-2.4-.4-3.5z"/>
                </svg>
                Google로 계속하기
            </button>
            <p class="mt-3 text-center text-xs text-beige-600">처음이면 자동으로 가입돼요.</p>
        </div>
    </div>
</div>
</Transition>
</template>
