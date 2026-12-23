<script setup>
import AppHeader from './components/AppHeader.vue'
import JudgeModal from './components/JudgeModal.vue'
import AuthModal from './components/AuthModal.vue'
import CreateRoomModal from './components/CreateRoomModal.vue'
import JoinRoomModal from './components/JoinRoomModal.vue'
import CardDetailModal from './components/CardDetailModal.vue'
import ToastNotice from './components/ToastNotice.vue'
import PencilFilters from './components/decor/PencilFilters.vue'
</script>

<template>
  <AppHeader />
  <RouterView />
  <JudgeModal />
  <AuthModal />
  <CreateRoomModal />
  <JoinRoomModal />
  <CardDetailModal />
  <ToastNotice />
  <PencilFilters />
</template>
