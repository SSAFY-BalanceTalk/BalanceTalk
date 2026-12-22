import http from './http.js'

const base = '/api/rooms'
const data = response => response.data

export const listRooms = () => http.get(base).then(data)
export const myRoom = () => http.get(`${base}/me`).then(data)
export const createRoom = body => http.post(base, body).then(data)
export const findInvite = code => http.get(`${base}/invites/${encodeURIComponent(code)}`).then(data)
export const joinRoom = (id, password) => http.post(`${base}/${id}/join`, { password }).then(data)
export const startGame = id => http.post(`${base}/${id}/games`).then(data)
export const currentGame = id => http.get(`${base}/${id}/games/current`).then(data)
export const submitArgument = (id, game, content) => http.post(
  `${base}/${id}/games/${game.gameId}/stages/${game.stage}/arguments`, { content },
).then(data)
export const voteSkip = (id, game) => http.put(
  `${base}/${id}/games/${game.gameId}/stages/${game.stage}/skip`, null,
  { params: { agreed: !game.mySkip } },
).then(data)
export const leaveGame = (id, gameId) => http.delete(`${base}/${id}/games/${gameId}/players/me`)
export const leaveRoom = id => http.delete(`${base}/${id}/members/me`)
export const setReady = (id, ready) => http.put(`${base}/${id}/members/me/ready`, { ready })
export const settings = (id, body) => http.put(`${base}/${id}/settings`, body)
export const access = (id, body) => http.put(`${base}/${id}/access`, body)
export const renew = id => http.post(`${base}/${id}/invite-code`, {}, { responseType: 'text' }).then(data)

export function roomError(error) {
  return ({
    400: '방 제목, 주제, 시간과 비밀번호를 확인해 주세요.',
    401: '로그인이 필요해요.',
    403: '비밀번호나 방장 권한을 확인해 주세요.',
    404: '방이 종료되었거나 초대 코드가 유효하지 않아요.',
    409: '이미 참여 중이거나, 정원이 찼거나, 게임이 시작된 방이에요.',
  })[error.response?.status] ?? '방 정보를 처리하지 못했어요. 다시 시도해 주세요.'
}
