import { ref, watch } from 'vue'
import http from './http.js'
import { useUiStore } from '../stores/ui.js'

// 로컬 네트워크의 HTTP 개발 환경에서는 randomUUID가 제공되지 않을 수 있다.
function messageId() {
  if (crypto.randomUUID) return crypto.randomUUID()
  const bytes = crypto.getRandomValues(new Uint8Array(16))
  bytes[6] = (bytes[6] & 15) | 64
  bytes[8] = (bytes[8] & 63) | 128
  const hex = Array.from(bytes, b => b.toString(16).padStart(2, '0')).join('')
  return [hex.slice(0, 8), hex.slice(8, 12), hex.slice(12, 16), hex.slice(16, 20), hex.slice(20)].join('-')
}

export function useGameChat(battle) {
  const ui = useUiStore()
  const connected = ref(false)
  const sending = ref(false)
  let client
  let pending
  let timeout
  const gameId = () => battle.currentRoom?.game?.gameId

  function finish() {
    clearTimeout(timeout)
    sending.value = false
    pending = null
  }

  watch(() => [gameId(), battle.currentPhase], ([id, phase], [previousId, previousPhase]) => {
    if (id !== previousId || phase !== previousPhase) finish()
  })

  function merge(rows) {
    const messages = new Map(battle.chatMessages.map(m => [m.id, m]))
    for (const row of rows) {
      if (row.gameId !== gameId()) continue
      if (pending?.clientMessageId === row.clientMessageId && row.side === battle.mySide) {
        if (battle.chatInput.trim() === pending.content) battle.chatInput = ''
        finish()
      }
      messages.set(row.messageId, {
        id: row.messageId, side: row.side, text: row.content,
        time: new Date(row.createdAt).toLocaleTimeString('ko-KR', { hour: '2-digit', minute: '2-digit' }),
      })
    }
    battle.chatMessages = [...messages.values()].sort((a, b) => a.id - b.id)
  }

  async function history() {
    const id = gameId()
    if (!id || battle.currentPhase < 2) return
    const { data } = await http.get(`/api/games/${id}/messages`)
    if (gameId() === id) merge(data)
  }

  function connect(socket) {
    client = socket
    socket.subscribe('/user/queue/chat', frame => merge([JSON.parse(frame.body)]))
    socket.subscribe('/user/queue/chat-errors', () => {
      finish()
      ui.showToast('메시지를 보낼 수 없어요. 토론 시간과 내용을 확인해 주세요.')
    })
    connected.value = true
  }

  function disconnect() {
    connected.value = false
    client = null
    clearTimeout(timeout)
    sending.value = false
  }

  function send() {
    const content = battle.chatInput.trim()
    if (!content || content.length > 300 || !client?.connected || sending.value ||
        battle.currentPhase !== 2 || !battle.phaseTimeLeft || !gameId()) return
    // 응답을 받지 못한 메시지는 같은 키로 재시도한다.
    if (pending?.content !== content) pending = { content, clientMessageId: messageId() }
    sending.value = true
    try {
      client.publish({
        destination: `/app/games/${gameId()}/chat`,
        headers: { 'content-type': 'application/json' },
        body: JSON.stringify(pending),
      })
      timeout = setTimeout(() => {
        sending.value = false
        ui.showToast('전송 확인이 늦어지고 있어요. 다시 전송할 수 있어요.')
      }, 5000)
    } catch {
      sending.value = false
      ui.showToast('연결을 확인하고 다시 시도해 주세요.')
    }
  }

  return { connect, disconnect, send, history, connected, sending }
}
