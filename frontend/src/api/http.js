import axios from 'axios'

// 백엔드 API 호출 공통 인스턴스: 토큰을 Authorization 헤더에 자동으로 붙입니다.
// 401이면 토큰을 한 번 재발급받아 다시 요청하고, 재발급도 거절되면 로그아웃 처리를 부릅니다.
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'
export const TOKEN_KEY = 'accessToken'

const http = axios.create({ baseURL: API_BASE_URL })

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// 401 처리 함수는 auth 스토어에서 등록합니다. (스토어 ↔ http 순환 import 방지)
let onUnauthorized = null
export const setUnauthorizedHandler = (fn) => { onUnauthorized = fn }

// Refresh Token은 HttpOnly 쿠키라서 자바스크립트로 읽을 수 없고, 아래 두 요청에만 실려 갑니다.
const authPost = (path) =>
  axios.post(`${API_BASE_URL}/api/auth${path}`, null, { withCredentials: true, timeout: 10_000 })

export const revokeSession = () => authPost('/logout')

// 여러 요청이 한꺼번에 401을 받아도 재발급은 한 번만 합니다.
let refreshing = null
const refreshAccessToken = () => {
  refreshing ??= (async () => {
    const before = localStorage.getItem(TOKEN_KEY)
    const { data } = await authPost('/refresh')
    // 기다리는 동안 로그아웃했거나 다른 계정으로 로그인했으면 덮어쓰지 않습니다.
    if (localStorage.getItem(TOKEN_KEY) === before) localStorage.setItem(TOKEN_KEY, data.accessToken)
  })().finally(() => { refreshing = null })
  return refreshing
}

http.interceptors.response.use(
  (res) => res,
  async (error) => {
    const { config, response } = error
    if (response?.status !== 401) return Promise.reject(error)
    const token = localStorage.getItem(TOKEN_KEY)
    if (token && !config.retried) {
      try {
        // 다른 요청이나 다른 탭이 이미 새 토큰을 받았으면 그 토큰으로 바로 다시 보냅니다.
        if (config.headers.Authorization === `Bearer ${token}`) await refreshAccessToken()
      } catch (refreshError) {
        // 서버에 잠시 연결되지 않은 것뿐이면 로그인 상태를 유지합니다.
        if (refreshError.response?.status !== 401) return Promise.reject(refreshError)
        onUnauthorized?.()
        return Promise.reject(error)
      }
      if (localStorage.getItem(TOKEN_KEY)) return http({ ...config, retried: true })
    }
    onUnauthorized?.()
    return Promise.reject(error)
  },
)

// 웹소켓 연결용 토큰: 곧 만료되면 먼저 재발급받습니다. 실패하면 갖고 있던 토큰을 그대로 돌려줍니다.
export const freshAccessToken = async () => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token && expiresAt(token) < Date.now() + 30_000) await refreshAccessToken().catch(() => {})
  return localStorage.getItem(TOKEN_KEY)
}

const expiresAt = (token) => {
  try {
    return JSON.parse(atob(token.split('.')[1].replaceAll('-', '+').replaceAll('_', '/'))).exp * 1000
  } catch {
    return 0
  }
}

export default http
