import http from './http.js'

// 내 정보: { userId, email, nickname, nicknameConfigured, role }
export const fetchMe = () => http.get('/api/users/me').then((res) => res.data)
// 판정이 끝난 경기 기준 전적: { gameCount, winCount, averageScore } (경기가 없으면 averageScore는 null)
export const fetchMyStats = () => http.get('/api/users/me/stats').then((res) => res.data)
export const updateNickname = (nickname) =>
  http.patch('/api/users/me/nickname', { nickname }).then((res) => res.data)
