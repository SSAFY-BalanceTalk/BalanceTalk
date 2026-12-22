import { Client } from '@stomp/stompjs'
import { watch } from 'vue'
import { API_BASE_URL, freshAccessToken } from './http.js'
import { useAuthStore } from '../stores/auth.js'
import { useLobbyStore } from '../stores/lobby.js'

// 방 상태는 REST로 갱신하고, 채팅은 같은 연결에서 개인 큐로 받는다.
export function useRoomEvents(destination, refresh, fallbackMs, chat) {
  const auth = useAuthStore()
  const lobby = useLobbyStore()
  watch(() => auth.isLoggedIn, (loggedIn, _, cleanup) => {
    if (!loggedIn) return
    const url = new URL(API_BASE_URL, location.origin)
    url.protocol = url.protocol === 'https:' ? 'wss:' : 'ws:'
    url.pathname = url.pathname.replace(/\/$/, '') + '/ws'
    let stopped = false
    let running = false
    let pending = false
    let timer
    const schedule = ms => {
      clearInterval(timer)
      if (!stopped) timer = setInterval(sync, ms)
    }
    async function sync() {
      if (stopped) return
      pending = true
      if (running || lobby.busy) return
      running = true
      try {
        while (pending && !stopped && !lobby.busy) {
          pending = false
          await refresh()
        }
      } finally {
        running = false
      }
    }
    const stopBusy = watch(() => lobby.busy, busy => {
      if (!busy && pending) sync()
    })
    const client = new Client({
      brokerURL: url.href,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      reconnectDelay: 4000,
      connectionTimeout: 8000,
      beforeConnect: async () => {
        client.connectHeaders = { Authorization: 'Bearer ' + await freshAccessToken() }
      },
      onConnect: () => {
        if (stopped) return
        client.subscribe(destination, sync)
        chat?.connect(client)
        // 구독 전후에 놓친 변경과 토큰 만료를 주기적으로 확인한다.
        schedule(30000)
        sync()
      },
      onWebSocketClose: () => {
        chat?.disconnect()
        schedule(fallbackMs)
      },
    })
    cleanup(() => {
      stopped = true
      stopBusy()
      chat?.disconnect()
      clearInterval(timer)
      void client.deactivate()
    })
    schedule(fallbackMs)
    sync()
    client.activate()
  }, { immediate: true })
}
