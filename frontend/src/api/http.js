import axios from 'axios'

// 백엔드 API 호출 공통 인스턴스: 토큰을 Authorization 헤더에 자동으로 붙이고, 401이면 로그아웃 처리를 부릅니다.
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

http.interceptors.response.use(
  (res) => res,
  (error) => {
    if (error.response?.status === 401 && onUnauthorized) onUnauthorized()
    return Promise.reject(error)
  },
)

export default http
