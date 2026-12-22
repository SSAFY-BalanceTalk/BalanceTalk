import http from './http.js'

export const gameReview = id => http.get(`/api/games/${id}/review`).then(res => res.data)
