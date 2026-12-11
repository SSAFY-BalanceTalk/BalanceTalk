<script setup>
import { watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useAuthStore } from '../stores/auth.js'
import { useUiStore } from '../stores/ui.js'

const auth = useAuthStore()
const { isAuthModalOpen, authMode } = storeToRefs(useUiStore())
const { authForm } = storeToRefs(auth)
const { submitAuth } = auth
const ui = useUiStore()

// 모달을 열 때마다 입력칸을 비우고, 로그인하지 않고 닫으면 이어서 하려던 동작은 취소합니다.
watch(isAuthModalOpen, (open) => {
  if (open) auth.resetForm()
  else if (!auth.isLoggedIn) ui.setPendingAction(null)
})
</script>

<template>
<Transition name="modal">
<div v-if="isAuthModalOpen" @click.self="isAuthModalOpen = false" class="modal-backdrop">
    <div class="modal-panel max-w-sm">
        <div class="relative px-6 pb-2 pt-6">
            <button @click="isAuthModalOpen = false" class="icon-btn absolute right-4 top-4" aria-label="닫기">
                <svg class="h-5 w-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" d="M6 6l12 12M18 6L6 18" /></svg>
            </button>
            <h3 class="text-xl font-black tracking-tight text-beige-900">
                {{ authMode === 'login' ? '다시 만나서 반가워요' : '논리 배틀에 참가하기' }}
            </h3>
            <p class="mt-1 text-sm text-beige-600">
                {{ authMode === 'login' ? '로그인하고 카드도감을 이어가세요.' : '가입하면 승리 카드를 모을 수 있어요.' }}
            </p>

            <!-- 탭 -->
            <div class="mt-5 grid grid-cols-2 rounded-full bg-beige-200/70 p-1 text-sm font-bold">
                <button
                    type="button"
                    @click="authMode = 'login'"
                    :class="authMode === 'login' ? 'bg-beige-50 text-beige-900 shadow-xs' : 'text-beige-600 hover:text-beige-900'"
                    class="h-8 rounded-full transition">
                    로그인
                </button>
                <button
                    type="button"
                    @click="authMode = 'signup'"
                    :class="authMode === 'signup' ? 'bg-beige-50 text-beige-900 shadow-xs' : 'text-beige-600 hover:text-beige-900'"
                    class="h-8 rounded-full transition">
                    회원가입
                </button>
            </div>
        </div>

        <form @submit.prevent="submitAuth" class="space-y-4 px-6 pb-6 pt-4">
            <div v-if="authMode === 'signup'">
                <label for="auth-nickname" class="field-label">닉네임</label>
                <input id="auth-nickname" v-model="authForm.nickname" type="text" placeholder="배틀에서 쓸 이름" required class="field">
            </div>
            <div>
                <label for="auth-email" class="field-label">이메일</label>
                <input id="auth-email" v-model="authForm.email" type="email" placeholder="example@email.com" required class="field">
            </div>
            <div>
                <label for="auth-password" class="field-label">비밀번호</label>
                <input id="auth-password" v-model="authForm.password" type="password" placeholder="비밀번호 입력" required class="field">
            </div>

            <button type="submit" class="btn btn-lg btn-primary w-full rounded-xl">
                {{ authMode === 'login' ? '로그인' : '가입하기' }}
            </button>
        </form>
    </div>
</div>
</Transition>
</template>
