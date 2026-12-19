import http from './http.js'

// 내 정보: { userId, email, nickname, nicknameConfigured }
export const fetchMe = () => http.get('/api/users/me').then((res) => res.data)
export const updateNickname = (nickname) =>
  http.patch('/api/users/me/nickname', { nickname }).then((res) => res.data)
