import { defineStore } from 'pinia'
import { ref, computed, watch } from 'vue'

export type PlayMode = 'loop' | 'shuffle' | 'single'

const HISTORY_KEY = 'play_history'
const MAX_HISTORY = 20
const RESUME_KEY = 'play_resume'

export const usePlayerStore = defineStore('player', () => {
  const currentSong = ref<any>(null)
  const isPlaying = ref(false)
  const playlist = ref<any[]>([])
  const currentIndex = ref(-1)
  const playMode = ref<PlayMode>('loop')
  const playHistory = ref<any[]>(loadHistory())

  const hasSong = computed(() => !!currentSong.value)

  function loadHistory(): any[] {
    try {
      return JSON.parse(localStorage.getItem(HISTORY_KEY) || '[]')
    } catch { return [] }
  }

  function saveHistory() {
    localStorage.setItem(HISTORY_KEY, JSON.stringify(playHistory.value))
  }

  function addToHistory(song: any) {
    if (!song) return
    const list = playHistory.value.filter((s: any) => s.id !== song.id)
    list.unshift(song)
    if (list.length > MAX_HISTORY) list.pop()
    playHistory.value = list
    saveHistory()
  }

  function clearHistory() {
    playHistory.value = []
    localStorage.removeItem(HISTORY_KEY)
  }

  function saveResume(songId: number, time: number) {
    localStorage.setItem(RESUME_KEY, JSON.stringify({ songId, time }))
  }

  function getResume(): { songId: number; time: number } | null {
    try {
      return JSON.parse(localStorage.getItem(RESUME_KEY) || 'null')
    } catch { return null }
  }

  function clearResume() {
    localStorage.removeItem(RESUME_KEY)
  }

  function play(song: any) {
    const prev = currentSong.value
    if (prev && prev.id !== song?.id) addToHistory(prev)
    currentSong.value = song
    isPlaying.value = true
  }

  function setPlaylist(songs: any[], index = 0) {
    playlist.value = songs
    currentIndex.value = index
    play(songs[index])
  }

  function togglePlay() {
    if (!currentSong.value) return
    isPlaying.value = !isPlaying.value
  }

  function playNext() {
    if (playlist.value.length === 0) return
    const next = getNextIndex()
    currentIndex.value = next
    play(playlist.value[next])
  }

  function playPrev() {
    if (playlist.value.length === 0) return
    currentIndex.value = (currentIndex.value - 1 + playlist.value.length) % playlist.value.length
    play(playlist.value[currentIndex.value])
  }

  function cyclePlayMode() {
    if (playMode.value === 'loop') playMode.value = 'shuffle'
    else if (playMode.value === 'shuffle') playMode.value = 'single'
    else playMode.value = 'loop'
  }

  function getNextIndex(): number {
    const total = playlist.value.length
    if (playMode.value === 'single') return currentIndex.value
    if (playMode.value === 'shuffle') return Math.floor(Math.random() * total)
    return (currentIndex.value + 1) % total
  }

  return {
    currentSong, isPlaying, playlist, currentIndex, playMode, playHistory, hasSong,
    play, setPlaylist, togglePlay, playNext, playPrev, cyclePlayMode, getNextIndex,
    addToHistory, clearHistory, saveResume, getResume, clearResume,
  }
})
