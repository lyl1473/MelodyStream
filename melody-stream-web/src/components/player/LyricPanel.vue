<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { usePlayerStore } from '@/stores/playerStore'
import { getLyric } from '@/api/discoverApi'

const emit = defineEmits<{ close: [] }>()
const player = usePlayerStore()

interface LyricLine {
  time: number
  text: string
}

const lyrics = ref<LyricLine[]>([])
const currentLine = ref(-1)
const loadingLyric = ref(false)
const audioRef = ref<HTMLAudioElement | null>(null)

function formatTime(seconds: number): string {
  if (!seconds || isNaN(seconds)) return '00:00'
  const m = Math.floor(seconds / 60)
  const s = Math.floor(seconds % 60)
  return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

function parseLyric(lrcStr: string): LyricLine[] {
  const lines = lrcStr.split('\n')
  const result: LyricLine[] = []
  const regex = /\[(\d{2}):(\d{2})\.(\d{2,3})\]/
  for (const line of lines) {
    const match = regex.exec(line)
    if (match) {
      const m = parseInt(match[1])
      const s = parseInt(match[2])
      const ms = parseInt(match[3].padEnd(3, '0'))
      const time = m * 60 + s + ms / 1000
      const text = line.replace(match[0], '').trim()
      if (text) result.push({ time, text })
    }
  }
  return result
}

async function fetchLyric() {
  if (!player.currentSong?.id) return
  loadingLyric.value = true
  try {
    const res: any = await getLyric(player.currentSong.id)
    const lrc = res.data?.lrc?.lyric
    if (lrc) {
      lyrics.value = parseLyric(lrc)
    } else {
      lyrics.value = []
    }
  } catch {
    lyrics.value = []
  } finally {
    loadingLyric.value = false
  }
}

function onTimeUpdate() {
  if (!audioRef.value || lyrics.value.length === 0) return
  const t = audioRef.value.currentTime
  let idx = -1
  for (let i = lyrics.value.length - 1; i >= 0; i--) {
    if (t >= lyrics.value[i].time) { idx = i; break }
  }
  currentLine.value = idx

  // 滚动到当前行
  if (idx >= 0) {
    const el = document.getElementById(`lyric-${idx}`)
    el?.scrollIntoView({ behavior: 'smooth', block: 'center' })
  }
}

watch(() => player.currentSong, () => {
  fetchLyric()
}, { immediate: true })

onMounted(() => {
  audioRef.value = document.querySelector('audio')
  audioRef.value?.addEventListener('timeupdate', onTimeUpdate)
})

onUnmounted(() => {
  audioRef.value?.removeEventListener('timeupdate', onTimeUpdate)
})
</script>

<template>
  <div class="lyric-overlay" @click.self="emit('close')">
    <div class="lyric-bg" :style="{ backgroundImage: player.currentSong?.al?.picUrl ? `url(${player.currentSong.al.picUrl})` : undefined }"></div>

    <div class="lyric-header">
      <button class="btn-back" @click="emit('close')">← 返回</button>
      <div class="header-info">
        <span class="header-title">{{ player.currentSong?.name }}</span>
        <span class="header-artist">{{ player.currentSong?.ar?.map((a: any) => a.name).join(', ') || player.currentSong?.artists?.map((a: any) => a.name).join(', ') }}</span>
      </div>
    </div>

    <div class="lyric-body" v-if="!loadingLyric">
      <div v-if="lyrics.length === 0" class="no-lyric">暂无歌词</div>
      <div v-else class="lyric-scroll">
        <div
          v-for="(line, index) in lyrics"
          :key="index"
          :id="`lyric-${index}`"
          class="lyric-line"
          :class="{ active: currentLine === index }"
        >
          {{ line.text }}
        </div>
      </div>
    </div>
    <div v-else class="no-lyric">歌词加载中...</div>

    <!-- 底部控制 -->
    <div class="lyric-footer">
      <span>{{ formatTime(audioRef?.currentTime || 0) }}</span>
      <div class="footer-controls">
        <button class="ctrl-btn" @click="player.playPrev">⏮</button>
        <button class="ctrl-btn play-btn" @click="player.togglePlay">
          {{ player.isPlaying ? '⏸' : '▶' }}
        </button>
        <button class="ctrl-btn" @click="player.playNext">⏭</button>
      </div>
      <span>{{ formatTime(audioRef?.duration || 0) }}</span>
    </div>
  </div>
</template>

<style scoped lang="scss">
.lyric-overlay {
  position: fixed;
  inset: 0;
  z-index: 1000;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.lyric-bg {
  position: absolute;
  inset: -20px;
  background: center / cover no-repeat;
  filter: blur(40px) brightness(0.3);
  z-index: -1;
}

.lyric-header {
  display: flex;
  align-items: center;
  padding: 16px 24px;
  gap: 16px;
}

.btn-back {
  background: none;
  border: none;
  color: #fff;
  font-size: 16px;
  cursor: pointer;
}

.header-info {
  display: flex;
  flex-direction: column;
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.header-artist {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}

.lyric-body {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.no-lyric {
  color: rgba(255, 255, 255, 0.5);
  font-size: 16px;
}

.lyric-scroll {
  height: 60vh;
  overflow-y: auto;
  padding: 20px 40px;
  scrollbar-width: none;
  &::-webkit-scrollbar { display: none; }
}

.lyric-line {
  text-align: center;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.4);
  padding: 12px 0;
  transition: all 0.3s;
  line-height: 1.6;

  &.active {
    color: #fff;
    font-size: 20px;
    font-weight: 600;
  }
}

.lyric-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  padding: 20px;
  color: #fff;
  font-size: 13px;
}

.footer-controls {
  display: flex;
  align-items: center;
  gap: 16px;
}

.ctrl-btn {
  background: none;
  border: none;
  color: #fff;
  cursor: pointer;
  font-size: 18px;
  transition: color 0.2s;
  &:hover { color: #1db954; }
}

.play-btn { font-size: 28px; }
</style>
