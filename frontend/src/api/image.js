import { API_BASE_URL } from './http.js'

// DB에 저장된 경로('/cards/...', '/topics/...')를 백엔드 이미지 주소로 바꿉니다. 이미지가 없으면 null입니다.
export const toImageUrl = (path) => (path ? `${API_BASE_URL}/api/images${path}` : null)

const MAX_SIZE = 1024 // 카드 이미지의 긴 변

// 올리기 전에 브라우저에서 줄여 용량을 아낍니다. 이미지로 열 수 없는 파일이면 오류가 납니다.
export const shrinkImage = async (file) => {
  const bitmap = await createImageBitmap(file)
  const scale = Math.min(1, MAX_SIZE / Math.max(bitmap.width, bitmap.height))
  const canvas = document.createElement('canvas')
  canvas.width = Math.max(1, Math.round(bitmap.width * scale))
  canvas.height = Math.max(1, Math.round(bitmap.height * scale))
  const context = canvas.getContext('2d')
  context.fillStyle = '#fff' // JPG에는 투명이 없어서 투명한 곳이 검게 되지 않게 합니다
  context.fillRect(0, 0, canvas.width, canvas.height)
  context.drawImage(bitmap, 0, 0, canvas.width, canvas.height)
  bitmap.close()
  return new Promise((resolve, reject) => {
    canvas.toBlob((blob) => (blob ? resolve(blob) : reject(new Error('이미지 변환 실패'))), 'image/jpeg', 0.85)
  })
}
