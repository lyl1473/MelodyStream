import request from './http'

export function getRecommendPlaylists(page = 1, size = 30) {
  return request.get('/api/v1/discover/playlists', {
    params: { page, size },
  })
}

export function getPlaylistDetail(id: number) {
    return request.get(`/api/v1/discover/playlists/${id}`)
}

export function getCharts() {
  return request.get('/api/v1/discover/charts')
}

export function getArtists(area = -1, type = 1, page = 1, size = 30) {
  return request.get('/api/v1/artists', {
    params: { area, type, page, size },
  })
}

export function getArtistDetail(id: number) {
    return request.get(`/api/v1/artists/${id}/detail`)
}

export function getArtistSongs(id: number) {
    return request.get(`/api/v1/artists/${id}/songs`)
}

export function getArtistAlbums(id: number, page = 1, size = 20) {
    return request.get(`/api/v1/artists/${id}/albums`, {
        params: { page, size }
    })
}

export function getSimilarArtists(id: number) {
    return request.get(`/api/v1/artists/${id}/similar`)
}

export function getAlbumDetail(id: number) {
  return request.get(`/api/v1/albums/${id}`)
}

export function search(keyword: string, type = 1, page = 1, size = 30) {
  return request.get('/api/v1/search', {
    params: { keyword, type, page, size },
  })
}

export function getLyric(id: number) {
  return request.get(`/api/v1/lyric/${id}`)
}

export function generateAiPlaylist(mood: string) {
  return request.post('/api/v1/ai/playlist/generate', { mood })
}

export function addFavorite(data: { songId: string; songName: string; artist: string; cover: string; duration: number }) {
  return request.post('/api/v1/favorites', data)
}

export function removeFavorite(songId: number) {
  return request.delete(`/api/v1/favorites/${songId}`)
}

export function getFavorites(page = 1, size = 20) {
  return request.get('/api/v1/favorites', { params: { page, size } })
}

export function batchRemoveFavorites(songIds: number[]) {
  return request.delete('/api/v1/favorites/batch', { data: songIds })
}

export function addHistory(data: { songId: string; songName: string; artist: string; cover: string; duration: number }) {
  return request.post('/api/v1/history', data)
}

export function getHistory(page = 1, size = 20) {
  return request.get('/api/v1/history', { params: { page, size } })
}

export function clearHistory() {
  return request.delete('/api/v1/history')
}
