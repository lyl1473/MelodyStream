<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { getFavorites, removeFavorite, batchRemoveFavorites } from '@/api/discoverApi'
import { usePlayerStore } from '@/stores/playerStore'

const player = usePlayerStore()

interface FavoriteItem {
  id: number
  songId: string
  songName: string
  artist: string
  cover: string
  duration: number
  createTime: string
}

const favorites = ref<FavoriteItem[]>([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(true)
const selectedIds = ref<Set<number>>(new Set())
const showConfirm = ref(false)

const totalPages = computed(() => Math.ceil(total.value / size) || 1)

function formatDuration(ms: number): string {
  if (!ms) return '00:00'
  const m = Math.floor(ms / 60000)
  const s = Math.floor((ms % 60000) / 1000)
  return `${m}:${s.toString().padStart(2, '0')}`
}

function toggleSelect(id: number) {
  const s = new Set(selectedIds.value)
  if (s.has(id)) s.delete(id)
  else s.add(id)
  selectedIds.value = s
}

function toggleSelectAll() {
  if (selectedIds.value.size === favorites.value.length) {
    selectedIds.value = new Set()
  } else {
    selectedIds.value = new Set(favorites.value.map(f => f.id))
  }
}

async function doRemove(songId: string) {
  try {
    await removeFavorite(Number(songId))
    await fetchFavorites()
  } catch (e) {
    console.error('取消收藏失败', e)
  }
}

async function doBatchRemove() {
  try {
    await batchRemoveFavorites(Array.from(selectedIds.value))
    selectedIds.value = new Set()
    showConfirm.value = false
    await fetchFavorites()
  } catch (e) {
    console.error('批量取消收藏失败', e)
  }
}

async function fetchFavorites() {
  loading.value = true
  try {
    const res: any = await getFavorites(page.value, size)
    favorites.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('获取收藏列表失败', e)
    favorites.value = []
  } finally {
    loading.value = false
  }
}

function goPage(p: number) {
  page.value = p
  selectedIds.value = new Set()
  fetchFavorites()
}

function playAll() {
  if (favorites.value.length === 0) return
  const songs = favorites.value.map(f => ({
    id: f.songId,
    name: f.songName,
    ar: f.artist ? [{ name: f.artist }] : [],
    al: { picUrl: f.cover, name: '' },
    dt: f.duration,
  }))
  player.setPlaylist(songs, 0)
}

onMounted(fetchFavorites)
</script>

<template>
  <div class="favorites-page">
    <div class="page-header">
      <h2>我的收藏</h2>
      <span class="total">共 {{ total }} 首</span>
      <button class="btn-play-all" @click="playAll" v-if="favorites.length > 0">播放全部</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="favorites.length === 0" class="empty">
      还没有收藏歌曲，去发现页找找吧
    </div>
    <template v-else>
      <!-- 批量操作栏 -->
      <div class="batch-bar">
        <label class="select-all">
          <input type="checkbox" :checked="selectedIds.size === favorites.length && favorites.length > 0" @change="toggleSelectAll" />
          全选
        </label>
        <button
          class="btn-batch-remove"
          :disabled="selectedIds.size === 0"
          @click="showConfirm = true"
        >
          批量取消 ({{ selectedIds.size }})
        </button>
      </div>

      <!-- 歌曲列表 -->
      <div class="song-list">
        <div
          v-for="item in favorites"
          :key="item.id"
          class="song-row"
        >
          <input type="checkbox" :checked="selectedIds.has(item.id)" @change="toggleSelect(item.id)" class="row-checkbox" />
          <img :src="item.cover" alt="" class="song-cover" />
          <div class="song-info">
            <p class="song-name">{{ item.songName }}</p>
            <p class="song-artist">{{ item.artist }}</p>
          </div>
          <span class="song-duration">{{ formatDuration(item.duration) }}</span>
          <button class="btn-remove" @click="doRemove(item.songId)">♡ 取消收藏</button>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination" v-if="totalPages > 1">
        <button :disabled="page <= 1" @click="goPage(page - 1)">上一页</button>
        <span class="page-info">{{ page }} / {{ totalPages }}</span>
        <button :disabled="page >= totalPages" @click="goPage(page + 1)">下一页</button>
      </div>
    </template>

    <!-- 确认弹窗 -->
    <div v-if="showConfirm" class="modal-overlay" @click.self="showConfirm = false">
      <div class="modal-box">
        <p>确定取消选中的 {{ selectedIds.size }} 首收藏吗？</p>
        <div class="modal-actions">
          <button class="btn-cancel" @click="showConfirm = false">取消</button>
          <button class="btn-confirm" @click="doBatchRemove">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.favorites-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;

  h2 { font-size: 22px; color: #1a1a2e; margin: 0; }
  .total { font-size: 14px; color: #888; }
}

.btn-play-all {
  margin-left: auto;
  padding: 8px 20px;
  border: none;
  border-radius: 20px;
  background: #1db954;
  color: #fff;
  cursor: pointer;
  font-size: 14px;
  &:hover { background: #169c46; }
}

.loading, .empty {
  text-align: center;
  padding: 60px;
  color: #999;
}

// Batch bar
.batch-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 10px 0;
  margin-bottom: 8px;
}

.select-all {
  font-size: 14px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.btn-batch-remove {
  padding: 6px 14px;
  border: 1px solid #e74c3c;
  border-radius: 16px;
  background: #fff;
  color: #e74c3c;
  font-size: 13px;
  cursor: pointer;
  &:disabled { opacity: 0.4; cursor: default; }
  &:not(:disabled):hover { background: #e74c3c; color: #fff; }
}

// Song list
.song-list {
  border-radius: 12px;
  overflow: hidden;
}

.song-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.15s;
  &:hover { background: #fafafa; }
}

.row-checkbox { cursor: pointer; }

.song-cover {
  width: 44px;
  height: 44px;
  border-radius: 6px;
  object-fit: cover;
}

.song-info { flex: 1; min-width: 0; }

.song-name {
  font-size: 14px;
  color: #333;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-artist {
  font-size: 13px;
  color: #888;
  margin: 2px 0 0;
}

.song-duration {
  font-size: 13px;
  color: #999;
  width: 50px;
  text-align: right;
}

.btn-remove {
  background: none;
  border: none;
  color: #e74c3c;
  font-size: 13px;
  cursor: pointer;
  white-space: nowrap;
  &:hover { text-decoration: underline; }
}

// Pagination
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 24px;

  button {
    padding: 6px 16px;
    border: 1px solid #ddd;
    border-radius: 16px;
    background: #fff;
    color: #333;
    cursor: pointer;
    &:disabled { opacity: 0.4; cursor: default; }
    &:not(:disabled):hover { border-color: #1db954; color: #1db954; }
  }

  .page-info { font-size: 14px; color: #666; }
}

// Modal
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-box {
  background: #fff;
  border-radius: 16px;
  padding: 24px 32px;
  text-align: center;

  p { font-size: 16px; color: #333; margin: 0 0 20px; }
}

.modal-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.btn-cancel, .btn-confirm {
  padding: 8px 24px;
  border-radius: 20px;
  border: none;
  font-size: 14px;
  cursor: pointer;
}

.btn-cancel {
  background: #f0f0f0;
  color: #666;
}

.btn-confirm {
  background: #e74c3c;
  color: #fff;
  &:hover { background: #c0392b; }
}
</style>
