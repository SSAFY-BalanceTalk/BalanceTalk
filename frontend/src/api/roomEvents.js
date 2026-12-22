import { Client } from '@stomp/stompjs'
import { watch } from 'vue'
import { API_BASE_URL, TOKEN_KEY } from './http.js'
import { useAuthStore } from '../stores/auth.js'
import { useLobbyStore } from '../stores/lobby.js'

// STOMP 메시지는 갱신 신호다. 실제 데이터는 회원별 REST 응답에서 가져온다.
export function useRoomEvents(destination, refresh, fallbackMs) {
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
      beforeConnect: () => {
        client.connectHeaders = { Authorization: 'Bearer ' + localStorage.getItem(TOKEN_KEY) }
      },
      onConnect: () => {
        if (stopped) return
        client.subscribe(destination, sync)
        // 구독 전후에 놓친 변경과 토큰 만료를 주기적으로 확인한다.
        schedule(30000)
        sync()
      },
      onWebSocketClose: () => schedule(fallbackMs),
    })
    cleanup(() => {
      stopped = true
      stopBusy()
      clearInterval(timer)
      void client.deactivate()
    })
    schedule(fallbackMs)
    sync()
    client.activate()
  }, { immediate: true })
}
