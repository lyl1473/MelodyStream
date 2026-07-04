<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getRecommendPlaylists, getCharts, getArtists } from '@/api/discoverApi'

const router = useRouter()

interface Playlist {
  id: number; name: string; coverImgUrl: string; playCount: number; description: string
}

const playlists = ref<Playlist[]>([])
const loading = ref(true)

// ===== Banner 轮播 =====
const banners = [
  { id: 1, title: '发现好音乐', subtitle: '聆听你喜欢的每一首歌', color: 'linear-gradient(135deg, #C20C0C, #8B0000)' },
  { id: 2, title: '热门歌单推荐', subtitle: '精选优质歌单，总有你喜欢的', color: 'linear-gradient(135deg, #E91E63, #9C27B0)' },
  { id: 3, title: '新歌抢先听', subtitle: '最新热门歌曲一网打尽', color: 'linear-gradient(135deg, #2196F3, #00BCD4)' },
]
const currentBanner = ref(0)
let bannerTimer: ReturnType<typeof setInterval> | null = null

function startBanner() {
  bannerTimer = setInterval(() => {
    currentBanner.value = (currentBanner.value + 1) % banners.length
  }, 4000)
}

function setBanner(i: number) {
  currentBanner.value = i
}

// ===== 新碟上架 =====
const newAlbums = [
  { id: 101, name: '最伟大的作品', artist: '周杰伦', picUrl: 'https://picsum.photos/seed/newal1/200' },
  { id: 102, name: '伟大的渺小', artist: '林俊杰', picUrl: 'https://picsum.photos/seed/newal2/200' },
  { id: 103, name: 'C\'mon in~', artist: '陈奕迅', picUrl: 'https://picsum.photos/seed/newal3/200' },
  { id: 104, name: '摩天动物园', artist: '邓紫棋', picUrl: 'https://picsum.photos/seed/newal4/200' },
  { id: 105, name: '年少有为', artist: '李荣浩', picUrl: 'https://picsum.photos/seed/newal5/200' },
]

// ===== 热门歌手（从 API 获取） =====
const hotArtists = ref<any[]>([])

// ===== 热门榜单 =====
const rankings = ref<any[]>([])

function goDetail(id: number) {
  router.push(`/discover/playlist/${id}`)
}

function formatPlayCount(count: number): string {
  if (count >= 10000) return (count / 10000).toFixed(1) + '万'
  return count.toString()
}

onMounted(async () => {
  startBanner()
  try {
    const [plRes, chartRes, artistRes] = await Promise.all([
      getRecommendPlaylists(1, 30),
      getCharts(),
      getArtists(-1, 1, 1, 30)
    ])
    playlists.value = plRes.data?.playlists || []
    rankings.value = (chartRes.data?.list || chartRes.data || []).slice(0, 5)
    hotArtists.value = (artistRes.data?.artists || []).slice(0, 10)
  } catch (e) {
    console.error('获取数据失败', e)
  } finally {
    loading.value = false
  }
})

onUnmounted(() => {
  if (bannerTimer) clearInterval(bannerTimer)
})
</script>

<template>
  <div class="discover-page">
    <!-- Banner 轮播 -->
    <section class="banner-section">
      <div class="banner-track" :style="{ transform: `translateX(-${currentBanner * 100}%)` }">
        <div v-for="banner in banners" :key="banner.id" class="banner-slide" :style="{ background: banner.color }">
          <div class="banner-content">
            <h2>{{ banner.title }}</h2>
            <p>{{ banner.subtitle }}</p>
          </div>
        </div>
      </div>
      <div class="banner-dots">
        <span v-for="(b, i) in banners" :key="i" class="dot" :class="{ active: currentBanner === i }" @click="setBanner(i)"></span>
      </div>
    </section>

    <!-- 推荐歌单 -->
    <section class="section">
      <div class="section-header"><h3>推荐歌单</h3></div>
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else class="playlist-grid">
        <div v-for="pl in playlists" :key="pl.id" class="playlist-card" @click="goDetail(pl.id)">
          <div class="card-cover">
            <img :src="pl.coverImgUrl" :alt="pl.name" loading="lazy" />
            <span class="play-count">{{ formatPlayCount(pl.playCount) }}</span>
          </div>
          <p class="card-name">{{ pl.name }}</p>
        </div>
      </div>
    </section>

    <!-- 新碟上架 -->
    <section class="section">
      <div class="section-header"><h3>新碟上架</h3></div>
      <div class="album-scroll">
        <div v-for="album in newAlbums" :key="album.id" class="album-card" @click="router.push(`/albums/${album.id}`)">
          <img :src="album.picUrl" :alt="album.name" class="album-cover" />
          <p class="album-name">{{ album.name }}</p>
          <p class="album-artist">{{ album.artist }}</p>
        </div>
      </div>
    </section>

    <!-- 热门榜单 -->
    <section class="section">
      <div class="section-header"><h3>热门榜单</h3></div>
      <div class="ranking-grid">
        <div v-for="r in rankings" :key="r.id" class="ranking-card" @click="router.push(`/discover/playlist/${r.id}`)">
          <img :src="r.coverImgUrl" :alt="r.name" class="ranking-cover" />
          <p class="ranking-name">{{ r.name }}</p>
          <span class="ranking-update">{{ r.updateFrequency }}</span>
        </div>
      </div>
    </section>

    <!-- 热门歌手 -->
    <section class="section">
      <div class="section-header"><h3>热门歌手</h3></div>
      <div class="artist-scroll">
        <div v-for="artist in hotArtists" :key="artist.id" class="artist-card" @click="router.push(`/artists/${artist.id}`)">
          <div class="artist-avatar">
            <img :src="artist.img1v1Url || artist.picUrl" :alt="artist.name" class="artist-img" />
          </div>
          <p class="artist-name">{{ artist.name }}</p>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped lang="scss">
.discover-page {
  max-width: 1200px; margin: 0 auto; padding: 24px;
}

// ===== Banner =====
.banner-section {
  position: relative;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 40px;
}

.banner-track {
  display: flex;
  transition: transform 0.6s ease;
}

.banner-slide {
  min-width: 100%;
  padding: 60px 48px;

  .banner-content {
    h2 { font-size: 32px; color: #fff; margin: 0 0 8px; }
    p { font-size: 16px; color: rgba(255,255,255,0.8); margin: 0; }
  }
}

.banner-dots {
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
}

.dot {
  width: 8px; height: 8px;
  border-radius: 50%;
  background: rgba(255,255,255,0.4);
  cursor: pointer;
  transition: all 0.3s;
  &.active { background: #fff; width: 20px; border-radius: 4px; }
}

// ===== Section =====
.section { margin-bottom: 48px; }

.section-header {
  display: flex; align-items: center; margin-bottom: 20px;
  h3 { font-size: 22px; color: var(--color-text); margin: 0; }
}

.loading { text-align: center; padding: 40px; color: var(--color-text-secondary); }

// ===== Playlist Grid =====
.playlist-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
}

.playlist-card { cursor: pointer; transition: transform 0.2s;
  &:hover { transform: translateY(-4px); }
}

.card-cover {
  position: relative; width: 100%; padding-bottom: 100%;
  border-radius: 12px; overflow: hidden; background: var(--color-border);
  img { position: absolute; top: 0; left: 0; width: 100%; height: 100%; object-fit: cover; }
}

.play-count {
  position: absolute; top: 8px; right: 8px;
  font-size: 12px; color: #fff;
  background: rgba(0,0,0,0.5); padding: 2px 8px; border-radius: 10px;
}

.card-name {
  font-size: 14px; color: var(--color-text); margin: 8px 0 0;
  line-height: 1.4; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}

// ===== New Albums =====
.album-scroll {
  display: flex; gap: 20px; overflow-x: auto; padding-bottom: 8px;
  scrollbar-width: thin;
  &::-webkit-scrollbar { height: 4px; }
  &::-webkit-scrollbar-thumb { background: #ddd; border-radius: 2px; }
}

.album-card {
  flex-shrink: 0; width: 150px; cursor: pointer; transition: transform 0.2s;
  &:hover { transform: translateY(-4px); }
}

.album-cover {
  width: 150px; height: 150px; border-radius: 10px; object-fit: cover;
}

.album-name {
  font-size: 14px; color: var(--color-text); margin: 8px 0 2px;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}

.album-artist {
  font-size: 12px; color: var(--color-text-secondary); margin: 0;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}

// ===== Rankings =====
.ranking-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
}

.ranking-card {
  cursor: pointer; transition: transform 0.2s;
  &:hover { transform: translateY(-4px); }
}

.ranking-cover {
  width: 100%; aspect-ratio: 1; object-fit: cover; border-radius: 12px;
}

.ranking-name {
  font-size: 14px; color: var(--color-text); margin: 8px 0 2px;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}

.ranking-update {
  font-size: 12px; color: var(--color-text-secondary);
}

// ===== Artists =====
.artist-scroll {
  display: flex; gap: 24px; overflow-x: auto; padding-bottom: 8px;
  scrollbar-width: thin;
  &::-webkit-scrollbar { height: 4px; }
  &::-webkit-scrollbar-thumb { background: #ddd; border-radius: 2px; }
}

.artist-card {
  flex-shrink: 0; text-align: center; cursor: pointer; transition: transform 0.2s; width: 120px;
  &:hover { transform: translateY(-4px); }
}

.artist-avatar {
  width: 100px; height: 100px; border-radius: 50%; overflow: hidden; margin: 0 auto 8px; background: var(--color-border);
}

.artist-img { width: 100%; height: 100%; object-fit: cover; }

.artist-name { font-size: 14px; color: var(--color-text); margin: 0; }
</style>
