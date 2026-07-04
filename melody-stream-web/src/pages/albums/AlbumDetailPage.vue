<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAlbumDetail } from '@/api/discoverApi'
import { usePlayerStore } from '@/stores/playerStore'
import LikeButton from '@/components/player/LikeButton.vue'

const route = useRoute()
const router = useRouter()
const player = usePlayerStore()

interface Track {
  id: number
  name: string
  dt: number
  ar: { name: string }[]
}

interface Album {
  id: number
  name: string
  picUrl: string
  publishTime: number
  description: string
  artist: { name: string }
}

const album = ref<Album | null>(null)
const tracks = ref<Track[]>([])
const loading = ref(true)
const showFullDesc = ref(false)

function formatDuration(ms: number): string {
  const totalSeconds = Math.floor(ms / 1000)
  const minutes = Math.floor(totalSeconds / 60)
  const seconds = totalSeconds % 60
  return `${minutes}:${seconds.toString().padStart(2, '0')}`
}

onMounted(async () => {
  const id = Number(route.params.id)
  try {
    const res: any = await getAlbumDetail(id)
    album.value = res.data?.album || null
    tracks.value = res.data?.songs || []
  } catch (e) {
    console.error('获取专辑详情失败', e)
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div v-if="loading" class="loading">加载中...</div>
  <div v-else-if="!album" class="error">专辑不存在</div>
  <div v-else class="detail-page">
    <div class="header">
      <button class="btn-back" @click="router.back()">← 返回</button>
    </div>

    <div class="album-info">
      <img :src="album.picUrl" :alt="album.name" class="album-cover" />
      <div class="album-meta">
        <h1>{{ album.name }}</h1>
        <p class="artist-name">{{ album.artist?.name || '未知' }}</p>
        <p class="desc" v-if="album.description">
          <span v-if="!showFullDesc">{{ album.description.slice(0, 100) }}...</span>
          <span v-else>{{ album.description }}</span>
          <button class="btn-toggle" @click="showFullDesc = !showFullDesc">
            {{ showFullDesc ? '收起' : '展开' }}
          </button>
        </p>
      </div>
    </div>

    <div class="song-list">
      <div class="list-header">
        <span class="col-index">#</span>
        <span class="col-title">标题</span>
        <span class="col-artist">歌手</span>
        <span class="col-duration">时长</span>
      </div>
      <div
        v-for="(track, index) in tracks"
        :key="track.id"
        class="song-row"
        @click="player.setPlaylist(tracks, index)"
      >
        <span class="col-index">{{ index + 1 }}</span>
        <span class="col-title">{{ track.name }}</span>
        <span class="col-artist">{{ track.ar?.map(a => a.name).join(', ') }}</span>
        <span class="col-duration">{{ formatDuration(track.dt) }}</span>
        <LikeButton
          :song-id="String(track.id)"
          :song-name="track.name"
          :artist="track.ar?.map(a => a.name).join(', ') || ''"
          :cover="track.al?.picUrl || ''"
          :duration="track.dt || 0"
        />
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.loading, .error {
  text-align: center;
  padding: 60px;
  color: #999;
}

.detail-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px;
}

.header { margin-bottom: 20px; }

.btn-back {
  background: none; border: none; color: #1db954; cursor: pointer; font-size: 15px; padding: 0;
}

.album-info {
  display: flex;
  gap: 28px;
  margin-bottom: 28px;
}

.album-cover {
  width: 200px;
  height: 200px;
  border-radius: 12px;
  object-fit: cover;
  flex-shrink: 0;
}

.album-meta {
  flex: 1;

  h1 { font-size: 26px; color: #1a1a2e; margin: 0 0 8px; }

  .artist-name { font-size: 15px; color: #1db954; margin: 0 0 12px; }

  .desc {
    font-size: 14px;
    color: #666;
    line-height: 1.6;
    margin: 0;
  }

  .btn-toggle {
    background: none;
    border: none;
    color: #1db954;
    cursor: pointer;
    font-size: 13px;
    padding: 0;
    margin-left: 4px;
  }
}

.song-list {
  border-radius: 12px;
  overflow: hidden;
}

.list-header {
  display: flex;
  padding: 12px 16px;
  background: #f5f5f5;
  font-size: 13px;
  color: #888;
  font-weight: 600;
  border-bottom: 1px solid #eee;
}

.song-row {
  display: flex;
  align-items: center;
  padding: 10px 16px;
  font-size: 14px;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.15s;
  &:hover { background: #fafafa; }
}

.col-index { width: 40px; color: #999; }
.col-title { flex: 1; color: #333; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.col-artist { width: 150px; color: #888; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.col-duration { width: 60px; text-align: right; color: #999; }
</style>
