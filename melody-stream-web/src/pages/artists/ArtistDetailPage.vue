<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getArtistDetail, getArtistSongs, getArtistAlbums, getSimilarArtists } from '@/api/discoverApi'
import { usePlayerStore } from '@/stores/playerStore'
import LikeButton from '@/components/player/LikeButton.vue'

const route = useRoute()
const router = useRouter()
const player = usePlayerStore()

interface Artist {
  id: number
  name: string
  picUrl: string
  briefDesc: string
}

interface Track {
  id: number
  name: string
  dt: number
  ar: { name: string }[]
  al: { name: string; picUrl: string }
}

interface Album {
  id: number
  name: string
  picUrl: string
  publishTime: number
  size: number
}

const artist = ref<Artist | null>(null)
const songs = ref<Track[]>([])
const albums = ref<Album[]>([])
const similarArtists = ref<Artist[]>([])
const loading = ref(true)
const activeTab = ref<'songs' | 'albums'>('songs')

function formatDuration(ms: number): string {
  const totalSeconds = Math.floor(ms / 1000)
  const minutes = Math.floor(totalSeconds / 60)
  const seconds = totalSeconds % 60
  return `${minutes}:${seconds.toString().padStart(2, '0')}`
}

function goArtistDetail(id: number) {
  router.push(`/artists/${id}`)
}

onMounted(async () => {
  const id = Number(route.params.id)
  try {
    const [detailRes, songsRes, albumsRes, similarRes] = await Promise.all([
      getArtistDetail(id),
      getArtistSongs(id),
      getArtistAlbums(id),
      getSimilarArtists(id),
    ])
    artist.value = detailRes.data?.data?.artist || null
    songs.value = songsRes.data?.songs || []
    albums.value = albumsRes.data?.hotAlbums || []
    similarArtists.value = similarRes.data?.artists || []
  } catch (e) {
    console.error('获取歌手详情失败', e)
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div v-if="loading" class="loading">加载中...</div>
  <div v-else-if="!artist" class="error">歌手不存在</div>
  <div v-else class="detail-page">
    <div class="header">
      <button class="btn-back" @click="router.back()">← 返回</button>
    </div>

    <div class="artist-info">
      <img :src="artist.picUrl" :alt="artist.name" class="artist-avatar" />
      <div class="artist-meta">
        <h1>{{ artist.name }}</h1>
        <p v-if="artist.briefDesc" class="brief-desc">{{ artist.briefDesc }}</p>
      </div>
    </div>

    <div class="tabs">
      <button
        class="tab-btn"
        :class="{ active: activeTab === 'songs' }"
        @click="activeTab = 'songs'"
      >热门歌曲 ({{ songs.length }})</button>
      <button
        class="tab-btn"
        :class="{ active: activeTab === 'albums' }"
        @click="activeTab = 'albums'"
      >专辑 ({{ albums.length }})</button>
    </div>

    <div v-if="activeTab === 'songs'" class="song-list">
      <div class="list-header">
        <span class="col-index">#</span>
        <span class="col-title">标题</span>
        <span class="col-artist">歌手</span>
        <span class="col-duration">时长</span>
      </div>
      <div
        v-for="(track, index) in songs"
        :key="track.id"
        class="song-row"
        @click="player.setPlaylist(songs, index)"
      >
        <span class="col-index">{{ index + 1 }}</span>
        <span class="col-title">{{ track.name }}</span>
        <span class="col-artist">{{ artist?.name }}</span>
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

    <div v-if="activeTab === 'albums'" class="album-grid">
      <div
        v-for="album in albums"
        :key="album.id"
        class="album-card"
        @click="router.push(`/albums/${album.id}`)"
      >
        <img :src="album.picUrl" :alt="album.name" class="album-cover" />
        <p class="album-name">{{ album.name }}</p>
      </div>
    </div>

    <div v-if="similarArtists.length > 0" class="similar-section">
      <h3>相似歌手</h3>
      <div class="similar-scroll">
        <div
          v-for="a in similarArtists"
          :key="a.id"
          class="similar-card"
          @click="goArtistDetail(a.id)"
        >
          <img :src="a.picUrl" :alt="a.name" class="similar-avatar" />
          <p>{{ a.name }}</p>
        </div>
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

.header {
  margin-bottom: 20px;
}

.btn-back {
  background: none;
  border: none;
  color: #1db954;
  cursor: pointer;
  font-size: 15px;
  padding: 0;
}

.artist-info {
  display: flex;
  gap: 28px;
  margin-bottom: 28px;
}

.artist-avatar {
  width: 180px;
  height: 180px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.artist-meta {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;

  h1 {
    font-size: 28px;
    color: #1a1a2e;
    margin: 0 0 8px;
  }

  .brief-desc {
    font-size: 14px;
    color: #888;
    line-height: 1.6;
    margin: 0;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}

.tabs {
  display: flex;
  border-bottom: 2px solid #eee;
  margin-bottom: 20px;
}

.tab-btn {
  padding: 10px 20px;
  border: none;
  background: none;
  font-size: 15px;
  color: #888;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  margin-bottom: -2px;
  transition: all 0.2s;

  &:hover { color: #1db954; }
  &.active { color: #1db954; font-weight: 600; border-bottom-color: #1db954; }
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

.album-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 20px;
}

.album-card {
  cursor: pointer;
  transition: transform 0.2s;
  &:hover { transform: translateY(-3px); }
}

.album-cover {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
  border-radius: 10px;
}

.album-name {
  font-size: 14px;
  color: #333;
  margin: 8px 0 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.similar-section {
  margin-top: 40px;
  h3 { font-size: 18px; color: #1a1a2e; margin: 0 0 16px; }
}

.similar-scroll {
  display: flex;
  gap: 20px;
  overflow-x: auto;
}

.similar-card {
  flex-shrink: 0;
  text-align: center;
  width: 90px;
  cursor: pointer;
  p { font-size: 13px; color: #555; margin: 6px 0 0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
}

.similar-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
}
</style>
