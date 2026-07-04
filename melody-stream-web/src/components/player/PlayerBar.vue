<script setup lang="ts">
import { ref, watch, computed, onMounted, onUnmounted } from 'vue'
import { usePlayerStore } from '@/stores/playerStore'
import LyricPanel from './LyricPanel.vue'
import { addHistory } from '@/api/discoverApi'

const player = usePlayerStore()

const audioRef = ref<HTMLAudioElement | null>(null)
const currentTime = ref(0)
const duration = ref(0)
const volume = ref(parseFloat(localStorage.getItem('player_volume') || '0.5'))
const showVolume = ref(false)
const showLyric = ref(false)
const hasRecorded = ref(false)

const playModeIcon = computed(() => {
  if (player.playMode === 'shuffle') return '🔀'
  if (player.playMode === 'single') return '🔂'
  return '🔁'
})

function formatTime(seconds: number): string {
  if (!seconds || isNaN(seconds)) return '00:00'
  const m = Math.floor(seconds / 60)
  const s = Math.floor(seconds % 60)
  return `${m}:${s.toString().padStart(2, '0')}`
}

function onTimeUpdate() {
  if (audioRef.value) currentTime.value = audioRef.value.currentTime
  if (currentTime.value >= 30 && !hasRecorded.value && player.currentSong) {
    hasRecorded.value = true
    addHistory({
      songId: String(player.currentSong.id),
      songName: player.currentSong.name || '',
      artist: player.currentSong.ar?.map((a: any) => a.name).join(', ') || '',
      cover: player.currentSong.al?.picUrl || '',
      duration: player.currentSong.dt || 0,
    }).catch(() => {})
  }
}

function onLoadedMetadata() {
  if (audioRef.value) duration.value = audioRef.value.duration || 0
}

function onEnded() {
  if (player.playMode === 'single') {
    audioRef.value!.currentTime = 0
    audioRef.value!.play()
  } else {
    player.playNext()
  }
}

function onSeek(event: Event) {
  const val = parseFloat((event.target as HTMLInputElement).value)
  currentTime.value = val
  if (audioRef.value) audioRef.value.currentTime = val
}

function onVolumeChange(event: Event) {
  const val = parseFloat((event.target as HTMLInputElement).value)
  volume.value = val
  if (audioRef.value) audioRef.value.volume = val
  localStorage.setItem('player_volume', String(val))
}

watch(() => player.currentSong, (song) => {
  hasRecorded.value = false
  if (!song || !audioRef.value) return
  const url = `https://music.163.com/song/media/outer/url?id=${song.id}.mp3`
  audioRef.value.src = url
  audioRef.value.currentTime = 0
  duration.value = 0
  currentTime.value = 0
  if (player.isPlaying) audioRef.value.play().catch(() => {})
})

watch(() => player.isPlaying, (playing) => {
  if (!audioRef.value || !player.currentSong) return
  if (playing) audioRef.value.play().catch(() => {})
  else audioRef.value.pause()
})

let saveTimer: ReturnType<typeof setInterval> | null = null
onMounted(() => {
  saveTimer = setInterval(() => {
    if (player.currentSong && audioRef.value && !audioRef.value.paused) {
      player.saveResume(player.currentSong.id, audioRef.value.currentTime)
    }
  }, 15000)
})
onUnmounted(() => { if (saveTimer) clearInterval(saveTimer) })
</script>

<template>
  <audio ref="audioRef" preload="metadata"
    @timeupdate="onTimeUpdate" @loadedmetadata="onLoadedMetadata" @ended="onEnded" />

  <div v-if="player.hasSong" class="player-bar">
    <!-- 左侧：封面 + 歌名 -->
    <div class="player-left">
      <img :src="player.currentSong?.al?.picUrl || player.currentSong?.album?.picUrl" class="bar-cover" @click="showLyric = true" />
      <div class="bar-song-info">
        <p class="bar-title">{{ player.currentSong?.name }}</p>
        <p class="bar-artist">{{ player.currentSong?.ar?.map((a: any) => a.name).join(', ') }}</p>
      </div>
    </div>

    <!-- 中间：控制 + 进度条 -->
    <div class="player-center">
      <div class="bar-controls">
        <button class="bar-btn" @click="player.cyclePlayMode" :title="player.playMode">{{ playModeIcon }}</button>
        <button class="bar-btn" @click="player.playPrev">⏮</button>
        <button class="bar-btn bar-play" @click="player.togglePlay">{{ player.isPlaying ? '⏸' : '▶' }}</button>
        <button class="bar-btn" @click="player.playNext">⏭</button>
        <button class="bar-btn" @click="showLyric = true">🎤</button>
      </div>
      <div class="bar-progress">
        <span class="bar-time">{{ formatTime(currentTime) }}</span>
        <input type="range" class="bar-slider" :min="0" :max="duration || 0" :value="currentTime" step="0.5" @input="onSeek" />
        <span class="bar-time">{{ formatTime(duration) }}</span>
      </div>
    </div>

    <!-- 右侧：音量 -->
    <div class="player-right">
      <span class="vol-icon">🔊</span>
      <input type="range" class="vol-slider" min="0" max="1" step="0.05" :value="volume" @input="onVolumeChange" />
    </div>
  </div>

  <LyricPanel v-if="showLyric" @close="showLyric = false" />
</template>

<style scoped lang="scss">
.player-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: var(--player-bg);
  border-top: 1px solid var(--player-border);
  display: flex;
  align-items: center;
  padding: 0 20px;
  z-index: 999;
}

.player-left {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 240px;
}

.bar-cover {
  width: 44px;
  height: 44px;
  border-radius: 4px;
  object-fit: cover;
  cursor: pointer;
}

.bar-song-info {
  min-width: 0;
}

.bar-title {
  font-size: 14px;
  color: var(--color-text);
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.bar-artist {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin: 2px 0 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.player-center {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.bar-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bar-btn {
  background: none;
  border: none;
  color: var(--color-text);
  cursor: pointer;
  font-size: 16px;
  padding: 4px;
  line-height: 1;
  transition: color 0.2s;

  &:hover { color: var(--color-primary); }
}

.bar-play {
  font-size: 22px;
  color: var(--color-primary);
  &:hover { color: var(--color-primary-hover); }
}

.bar-progress {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  max-width: 500px;
}

.bar-time {
  font-size: 11px;
  color: var(--color-text-secondary);
  min-width: 35px;
  text-align: center;
}

.bar-slider {
  flex: 1;
  height: 4px;
  -webkit-appearance: none;
  appearance: none;
  background: var(--player-border);
  border-radius: 2px;
  outline: none;
  cursor: pointer;

  &::-webkit-slider-thumb {
    -webkit-appearance: none;
    width: 10px;
    height: 10px;
    border-radius: 50%;
    background: var(--color-primary);
    cursor: pointer;
  }
}

.player-right {
  width: 150px;
  display: flex;
  align-items: center;
  gap: 6px;
  justify-content: flex-end;
}

.vol-icon {
  font-size: 16px;
  color: var(--color-text);
}

.vol-slider {
  width: 80px;
  height: 4px;
  -webkit-appearance: none;
  appearance: none;
  background: var(--player-border);
  border-radius: 2px;
  outline: none;
  cursor: pointer;

  &::-webkit-slider-thumb {
    -webkit-appearance: none;
    width: 12px;
    height: 12px;
    border-radius: 50%;
    background: var(--color-primary);
    cursor: pointer;
  }
}
</style>
