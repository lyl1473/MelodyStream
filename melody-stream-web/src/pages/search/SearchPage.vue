<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { search } from '@/api/discoverApi'
import LikeButton from '@/components/player/LikeButton.vue'
import { usePlayerStore } from '@/stores/playerStore'

const route = useRoute()
const router = useRouter()
const player = usePlayerStore()

const HISTORY_KEY = 'search_history'
const MAX_HISTORY = 8

const keyword = ref('')
const activeType = ref(1)
const results = ref<any>(null)
const loading = ref(false)
const hasSearched = ref(false)
const searchHistory = ref<string[]>([])

const typeTabs = [
  { label: '单曲', value: 1 },
  { label: '歌手', value: 100 },
  { label: '专辑', value: 10 },
]

function loadHistory() {
  try {
    const raw = localStorage.getItem(HISTORY_KEY)
    searchHistory.value = raw ? JSON.parse(raw) : []
  } catch { searchHistory.value = [] }
}

function saveHistory(kw: string) {
  const list = searchHistory.value.filter(h => h !== kw)
  list.unshift(kw)
  if (list.length > MAX_HISTORY) list.pop()
  searchHistory.value = list
  localStorage.setItem(HISTORY_KEY, JSON.stringify(list))
}

function clearHistory() {
  searchHistory.value = []
  localStorage.removeItem(HISTORY_KEY)
}

function doSearch() {
  const kw = keyword.value.trim()
  if (!kw) return
  hasSearched.value = true
  saveHistory(kw)
  loading.value = true
  search(kw, activeType.value)
    .then((res: any) => { results.value = res.data })
    .catch(() => { results.value = null })
    .finally(() => { loading.value = false })
}

function searchByHistory(kw: string) {
  keyword.value = kw
  doSearch()
}

function switchType(type: number) {
  activeType.value = type
  if (hasSearched.value) doSearch()
}

function formatDuration(ms: number): string {
  if (!ms) return '00:00'
  const total = Math.floor(ms / 1000)
  const m = Math.floor(total / 60)
  const s = total % 60
  return `${m}:${s.toString().padStart(2, '0')}`
}

onMounted(() => {
  loadHistory()
  const q = route.query.keyword as string
  if (q) {
    keyword.value = q
    doSearch()
  }
})

watch(() => route.query.keyword, (val) => {
  if (val && typeof val === 'string' && val !== keyword.value) {
    keyword.value = val
    doSearch()
  }
})
</script>

<template>
  <div class="search-page">
    <!-- 搜索历史 -->
    <div v-if="!hasSearched && searchHistory.length > 0" class="history-section">
      <div class="history-header">
        <h3>搜索历史</h3>
        <button class="btn-clear" @click="clearHistory">清空</button>
      </div>
      <div class="history-tags">
        <span v-for="h in searchHistory" :key="h" class="history-tag" @click="searchByHistory(h)">{{ h }}</span>
      </div>
    </div>

    <!-- 结果 -->
    <div v-if="hasSearched && !loading && !results" class="empty-state">搜索 "{{ keyword }}" 暂无结果</div>

    <div v-if="hasSearched && results" class="result-section">
      <div class="type-tabs">
        <button v-for="tab in typeTabs" :key="tab.value" class="type-btn" :class="{ active: activeType === tab.value }" @click="switchType(tab.value)">{{ tab.label }}</button>
      </div>

      <div v-if="loading" class="loading">搜索中...</div>

      <div v-else-if="activeType === 1 && results.result?.songs" class="song-list">
        <div class="list-header">
          <span class="col-title">标题</span>
          <span class="col-artist">歌手</span>
          <span class="col-album">专辑</span>
          <span class="col-duration">时长</span>
        </div>
        <div v-for="track in results.result.songs" :key="track.id" class="song-row" @click="player.setPlaylist(results.result.songs, results.result.songs.indexOf(track))">
          <span class="col-title">{{ track.name }}</span>
          <span class="col-artist">{{ track.artists?.map((a: any) => a.name).join(', ') || track.ar?.map((a: any) => a.name).join(', ') }}</span>
          <span class="col-album">{{ track.album?.name || track.al?.name }}</span>
          <span class="col-duration">{{ formatDuration(track.duration || track.dt) }}</span>
          <LikeButton :song-id="String(track.id)" :song-name="track.name" :artist="track.artists?.map((a: any) => a.name).join(', ') || ''" :cover="track.album?.picUrl || track.al?.picUrl || ''" :duration="track.duration || track.dt || 0" />
        </div>
      </div>

      <div v-else-if="activeType === 100 && results.result?.artists" class="artist-grid">
        <div v-for="artist in results.result.artists" :key="artist.id" class="artist-card" @click="router.push(`/artists/${artist.id}`)">
          <img :src="artist.img1v1Url" :alt="artist.name" class="artist-avatar" />
          <p>{{ artist.name }}</p>
        </div>
      </div>

      <div v-else-if="activeType === 10 && results.result?.albums" class="album-grid">
        <div v-for="album in results.result.albums" :key="album.id" class="album-card" @click="router.push(`/albums/${album.id}`)">
          <img :src="album.picUrl" :alt="album.name" class="album-cover" />
          <p class="album-name">{{ album.name }}</p>
          <p class="album-artist">{{ album.artist?.name }}</p>
        </div>
      </div>

      <div v-else class="empty-state">未找到相关结果</div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.search-page { max-width: 800px; margin: 0 auto; padding: 24px; }

.search-bar {
  display: flex; gap: 10px; margin-bottom: 24px;
  input {
    flex: 1; padding: 10px 16px; border: 2px solid var(--color-border);
    border-radius: 24px; font-size: 15px; outline: none; background: var(--color-card-bg); color: var(--color-text);
    transition: border-color 0.2s;
    &:focus { border-color: var(--color-primary); }
  }
  .btn-search {
    padding: 10px 28px; border: none; border-radius: 24px;
    background: var(--color-primary); color: #fff; font-size: 15px; cursor: pointer;
    &:hover { background: var(--color-primary-hover); }
  }
}

// 搜索建议
.suggest-dropdown {
  position: absolute; top: 44px; left: 0; right: 80px;
  background: var(--color-card-bg); border: 1px solid var(--color-border);
  border-radius: 12px; box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  z-index: 200; padding: 8px 0; max-height: 400px; overflow-y: auto;
}

.suggest-group { padding: 4px 0; }
.suggest-title { font-size: 12px; color: var(--color-text-secondary); padding: 4px 16px; }
.suggest-item {
  display: flex; justify-content: space-between; padding: 8px 16px;
  cursor: pointer; font-size: 14px; color: var(--color-text);
  &:hover { background: rgba(194,12,12,0.05); }
}
.suggest-desc { font-size: 12px; color: var(--color-text-secondary); }

.history-section { margin-bottom: 24px; }
.history-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;
  h3 { font-size: 16px; color: var(--color-text); margin: 0; }
  .btn-clear { background: none; border: none; color: var(--color-text-secondary); font-size: 13px; cursor: pointer;
    &:hover { color: #e74c3c; } }
}
.history-tags { display: flex; flex-wrap: wrap; gap: 8px; }
.history-tag {
  padding: 5px 14px; border-radius: 16px; background: var(--color-border);
  color: var(--color-text-secondary); font-size: 13px; cursor: pointer;
  &:hover { background: var(--color-primary); color: #fff; }
}

.type-tabs { display: flex; border-bottom: 2px solid var(--color-border); margin-bottom: 16px; }
.type-btn {
  padding: 8px 18px; border: none; background: none; font-size: 15px;
  color: var(--color-text-secondary); cursor: pointer;
  border-bottom: 2px solid transparent; margin-bottom: -2px; transition: all 0.2s;
  &:hover { color: var(--color-primary); }
  &.active { color: var(--color-primary); font-weight: 600; border-bottom-color: var(--color-primary); }
}

.loading, .empty-state { text-align: center; padding: 40px; color: var(--color-text-secondary); }

.song-list { border-radius: 12px; overflow: hidden; }
.list-header {
  display: flex; padding: 12px 16px; background: var(--color-border);
  font-size: 13px; color: var(--color-text-secondary); font-weight: 600; border-bottom: 1px solid var(--color-border);
}
.song-row {
  display: flex; align-items: center; padding: 10px 16px;
  font-size: 14px; border-bottom: 1px solid var(--color-border); transition: background 0.15s;
  cursor: pointer; &:hover { background: rgba(194,12,12,0.03); }
}
.col-title { flex: 1; color: var(--color-text); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.col-artist { width: 130px; color: var(--color-text-secondary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.col-album { width: 130px; color: var(--color-text-secondary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.col-duration { width: 60px; text-align: right; color: var(--color-text-secondary); }

.artist-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(120px, 1fr)); gap: 20px; }
.artist-card { text-align: center; cursor: pointer;
  &:hover { transform: translateY(-3px); }
  p { font-size: 14px; color: var(--color-text); margin: 8px 0 0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
}
.artist-avatar { width: 100px; height: 100px; border-radius: 50%; object-fit: cover; }

.album-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)); gap: 20px; }
.album-card { cursor: pointer; &:hover { transform: translateY(-3px); } }
.album-cover { width: 100%; aspect-ratio: 1; object-fit: cover; border-radius: 10px; }
.album-name { font-size: 14px; color: var(--color-text); margin: 8px 0 2px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.album-artist { font-size: 13px; color: var(--color-text-secondary); margin: 0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
</style>
