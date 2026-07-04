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
  return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

function onTimeUpdate() {
  if (audioRef.value) currentTime.value = audioRef.value.currentTime

  // 播放超过 30 秒记录历史（仅记录一次）
  if (currentTime.value >= 30 && !hasRecorded.value && player.currentSong) {
    hasRecorded.value = true
    addHistory({
      songId: String(player.currentSong.id),
      songName: player.currentSong.name || '',
      artist: player.currentSong.ar?.map((a: any) => a.name).join(', ') || player.currentSong.artists?.map((a: any) => a.name).join(', ') || '',
      cover: player.currentSong.al?.picUrl || player.currentSong.album?.picUrl || '',
      duration: player.currentSong.dt || player.currentSong.duration || 0,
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

// 监听歌曲变化
watch(() => player.currentSong, (song) => {
  hasRecorded.value = false  // 重置历史记录标记
  if (!song || !audioRef.value) return
  const url = `https://music.163.com/song/media/outer/url?id=${song.id}.mp3`
  audioRef.value.src = url
  audioRef.value.currentTime = 0
  duration.value = 0
  currentTime.value = 0
  if (player.isPlaying) {
    audioRef.value.play().catch(() => {})
  }
})

// 监听播放状态
watch(() => player.isPlaying, (playing) => {
  if (!audioRef.value || !player.currentSong) return
  if (playing) {
    audioRef.value.play().catch(() => {})
  } else {
    audioRef.value.pause()
  }
})

// 每 15 秒保存播放进度
let saveTimer: ReturnType<typeof setInterval> | null = null

onMounted(() => {
  saveTimer = setInterval(() => {
    if (player.currentSong && audioRef.value && !audioRef.value.paused) {
      player.saveResume(player.currentSong.id, audioRef.value.currentTime)
    }
  }, 15000)
})

onUnmounted(() => {
  if (saveTimer) clearInterval(saveTimer)
})
</script>

<template>
  <!-- 隐藏 audio -->
  <audio
    ref="audioRef"
    preload="metadata"
    @timeupdate="onTimeUpdate"
    @loadedmetadata="onLoadedMetadata"
    @ended="onEnded"
  />

  <!-- 悬浮卡片 -->
  <div v-if="player.hasSong" class="music-player-card">
    <!-- 封面 -->
    <div class="cover-wrapper" @click="showLyric = true">
      <img
        :src="player.currentSong?.al?.picUrl || player.currentSong?.album?.picUrl"
        :alt="player.currentSong?.name"
        class="cover-img"
        :class="{ spinning: player.isPlaying }"
      />
      <div class="play-icon" v-if="!player.isPlaying">▶</div>
    </div>

    <div class="song-info">
      <p class="song-name">{{ player.currentSong?.name }}</p>
      <p class="song-artist">{{ player.currentSong?.ar?.map((a: any) => a.name).join(', ') || player.currentSong?.artists?.map((a: any) => a.name).join(', ') }}</p>
    </div>

    <!-- 进度条 -->
    <div class="progress-area">
      <input
        type="range"
        class="progress-bar"
        :min="0"
        :max="duration || 0"
        :value="currentTime"
        step="0.5"
        @input="onSeek"
      />
      <div class="time-row">
        <span>{{ formatTime(currentTime) }}</span>
        <span>{{ formatTime(duration) }}</span>
      </div>
    </div>

    <!-- 控制按钮 -->
    <div class="controls">
      <button class="ctrl-btn" :class="{ active: player.playMode !== 'loop' }" @click="player.cyclePlayMode" :title="player.playMode">{{ playModeIcon }}</button>
      <button class="ctrl-btn" @click="player.playPrev">⏮</button>
      <button class="ctrl-btn play-btn" @click="player.togglePlay">
        {{ player.isPlaying ? '⏸' : '▶' }}
      </button>
      <button class="ctrl-btn" @click="player.playNext">⏭</button>
      <!-- 音量 -->
      <div class="volume-wrap" @mouseenter="showVolume = true" @mouseleave="showVolume = false">
        <button class="ctrl-btn">🔊</button>
        <div v-show="showVolume" class="volume-slider">
          <input type="range" min="0" max="1" step="0.05" :value="volume" @input="onVolumeChange" />
        </div>
      </div>
    </div>
  </div>

  <!-- 全屏歌词 -->
  <LyricPanel v-if="showLyric" @close="showLyric = false" />
</template>

<style scoped lang="scss">
.music-player-card {
  position: fixed;
  bottom: 100px;
  right: 30px;
  z-index: 999;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  background: rgba(26, 26, 46, 0.95);
  backdrop-filter: blur(12px);
  padding: 18px;
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  width: 180px;
}

.cover-wrapper {
  position: relative;
  width: 100px;
  height: 100px;
  cursor: pointer;
}

.cover-img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  transition: transform 0.3s;
  &.spinning { animation: spin 8s linear infinite; }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.play-icon {
  position: absolute;
  top: 50%; left: 50%;
  transform: translate(-50%, -50%);
  width: 36px; height: 36px;
  border-radius: 50%;
  background: rgba(29, 185, 84, 0.9);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.song-info {
  text-align: center;
  width: 100%;
}

.song-name {
  font-size: 13px; color: #fff; margin: 0;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}

.song-artist {
  font-size: 11px; color: #aaa; margin: 2px 0 0;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}

// Progress
.progress-area {
  width: 100%;
}

.progress-bar {
  width: 100%;
  height: 4px;
  -webkit-appearance: none;
  appearance: none;
  background: linear-gradient(to right, #1db954, #1ed760);
  border-radius: 2px;
  outline: none;
  cursor: pointer;

  &::-webkit-slider-thumb {
    -webkit-appearance: none;
    width: 12px; height: 12px;
    border-radius: 50%;
    background: #fff;
    cursor: pointer;
  }
}

.time-row {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: #888;
  margin-top: 2px;
}

// Controls
.controls {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 100%;
  justify-content: center;
  position: relative;
}

.ctrl-btn {
  background: none;
  border: none;
  color: #fff;
  cursor: pointer;
  font-size: 14px;
  padding: 4px;
  line-height: 1;
  transition: color 0.2s;
  &:hover { color: #1db954; }
  &.active { color: #1db954; }
}

.play-btn { font-size: 20px; }

// Volume
.volume-wrap {
  position: relative;
}

.volume-slider {
  position: absolute;
  bottom: 30px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(26, 26, 46, 0.95);
  padding: 8px;
  border-radius: 8px;

  input {
    width: 80px;
    height: 4px;
    -webkit-appearance: none;
    appearance: none;
    background: #555;
    border-radius: 2px;
    outline: none;
    cursor: pointer;

    &::-webkit-slider-thumb {
      -webkit-appearance: none;
      width: 12px; height: 12px;
      border-radius: 50%;
      background: #1db954;
      cursor: pointer;
    }
  }
}
</style>
