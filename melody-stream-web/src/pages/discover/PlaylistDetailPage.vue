<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getPlaylistDetail } from '@/api/discoverApi'
import { usePlayerStore } from '@/stores/playerStore'
import LikeButton from '@/components/player/LikeButton.vue'

const route = useRoute()
const player = usePlayerStore()

interface Track {
  id: number
  name: string
  dt: number
  ar: { name: string }[]
  al: { name: string; picUrl: string }
}

interface Playlist {
  id: number
  name: string
  coverImgUrl: string
  description: string
  creator: { nickname: string }
  tracks: Track[]
}

const playlist = ref<Playlist | null>(null)
const loading = ref(true)

function playAll() {
  if (playlist.value?.tracks) {
    player.setPlaylist(playlist.value.tracks, 0)
  }
}

function playSong(track: any, index: number) {
  if (playlist.value?.tracks) {
    player.setPlaylist(playlist.value.tracks, index)
  }
}

function formatDuration(ms: number): string {
  const totalSeconds = Math.floor(ms / 1000)
  const minutes = Math.floor(totalSeconds / 60)
  const seconds = totalSeconds % 60
  return `${minutes}:${seconds.toString().padStart(2, '0')}`
}

onMounted(async () => {
  try {
    const id = Number(route.params.id)
    const res: any = await getPlaylistDetail(id)
    playlist.value = res.data?.playlist || null
  } catch (e) {
    console.error('获取歌单详情失败', e)
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div v-if="loading" class="loading">加载中...</div>
  <div v-else-if="!playlist" class="error">歌单不存在</div>
  <div v-else class="detail-page">
    <!-- 歌单头部 -->
    <div class="playlist-header">
      <img :src="playlist.coverImgUrl" :alt="playlist.name" class="cover" />
      <div class="info">
        <h1>{{ playlist.name }}</h1>
        <p class="creator">创建者：{{ playlist.creator?.nickname || '未知' }}</p>
        <button class="btn-play-all" @click="playAll">播放全部</button>
        <p v-if="playlist.description" class="desc">{{ playlist.description }}</p>
      </div>
    </div>

    <!-- 歌曲列表 -->
    <div class="song-list">
      <div class="list-header">
        <span class="col-index">#</span>
        <span class="col-cover"></span>
        <span class="col-title">歌曲标题</span>
        <span class="col-artist">歌手</span>
        <span class="col-duration">时长</span>
      </div>
      <div
        v-for="(track, index) in playlist.tracks"
        :key="track.id"
        class="song-row"
        @click="playSong(track, index)"
      >
        <span class="col-index">{{ index + 1 }}</span>
        <span class="col-cover">
          <img :src="track.al?.picUrl" alt="" class="song-cover" />
        </span>
        <span class="col-title">{{ track.name }}</span>
        <span class="col-artist">{{ track.ar?.map(a => a.name).join(', ') || '未知' }}</span>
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
  font-size: 16px;
}

.detail-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 24px;
}

// Header
.playlist-header {
  display: flex;
  gap: 32px;
  margin-bottom: 32px;
}

.cover {
  width: 220px;
  height: 220px;
  border-radius: 12px;
  object-fit: cover;
  flex-shrink: 0;
}

.info {
  flex: 1;

  h1 {
    font-size: 28px;
    color: #1a1a2e;
    margin: 0 0 8px;
  }

  .creator {
    font-size: 14px;
    color: #888;
    margin: 0 0 16px;
  }

  .btn-play-all {
    padding: 10px 32px;
    border: none;
    border-radius: 24px;
    background: #1db954;
    color: #fff;
    font-size: 15px;
    cursor: pointer;
    transition: background 0.2s;
    margin-bottom: 16px;

    &:hover {
      background: #169c46;
    }
  }

  .desc {
    font-size: 14px;
    color: #666;
    line-height: 1.6;
    margin: 0;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}

// Song List
.song-list {
  border-radius: 12px;
  overflow: hidden;
}

.list-header {
  display: flex;
  align-items: center;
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

  &:hover {
    background: #fafafa;
  }
}

.col-index {
  width: 40px;
  text-align: center;
  color: #999;
}

.col-cover {
  width: 40px;
}

.song-cover {
  width: 32px;
  height: 32px;
  border-radius: 4px;
  object-fit: cover;
}

.col-title {
  flex: 1;
  padding: 0 12px;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.col-artist {
  width: 150px;
  color: #888;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.col-duration {
  width: 60px;
  text-align: right;
  color: #999;
}
</style>
