<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { getHistory, clearHistory } from '@/api/discoverApi'
import { usePlayerStore } from '@/stores/playerStore'

const player = usePlayerStore()

interface HistoryItem {
  id: number
  songId: string
  songName: string
  artist: string
  cover: string
  duration: number
  playedAt: string
}

const history = ref<HistoryItem[]>([])
const total = ref(0)
const page = ref(1)
const size = 20
const loading = ref(true)
const showConfirm = ref(false)

const totalPages = computed(() => Math.ceil(total.value / size) || 1)

type GroupKey = '今天' | '昨天' | '更早'

interface Group {
  label: GroupKey
  items: HistoryItem[]
}

const groups = computed<Group[]>(() => {
  const today = new Date()
  const todayStr = today.toLocaleDateString('zh-CN')
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)
  const yesterdayStr = yesterday.toLocaleDateString('zh-CN')

  const map: Record<GroupKey, HistoryItem[]> = { '今天': [], '昨天': [], '更早': [] }

  for (const item of history.value) {
    const d = new Date(item.playedAt)
    const dateStr = d.toLocaleDateString('zh-CN')
    if (dateStr === todayStr) {
      map['今天'].push(item)
    } else if (dateStr === yesterdayStr) {
      map['昨天'].push(item)
    } else {
      map['更早'].push(item)
    }
  }

  return Object.entries(map)
    .filter(([_, items]) => items.length > 0)
    .map(([label, items]) => ({ label: label as GroupKey, items }))
})

function formatDuration(ms: number): string {
  if (!ms) return '00:00'
  const m = Math.floor(ms / 60000)
  const s = Math.floor((ms % 60000) / 1000)
  return `${m}:${s.toString().padStart(2, '0')}`
}

function formatPlayedAt(dateStr: string): string {
  const d = new Date(dateStr)
  const today = new Date()
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)

  const datePart = d.toLocaleDateString('zh-CN')
  const timePart = d.toTimeString().slice(0, 5)

  if (datePart === today.toLocaleDateString('zh-CN')) return timePart
  if (datePart === yesterday.toLocaleDateString('zh-CN')) return `昨天 ${timePart}`
  return `${datePart} ${timePart}`
}

async function doClear() {
  try {
    await clearHistory()
    showConfirm.value = false
    history.value = []
    total.value = 0
  } catch (e) {
    console.error('清空历史失败', e)
  }
}

async function fetchHistory() {
  loading.value = true
  try {
    const res: any = await getHistory(page.value, size)
    history.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('获取播放历史失败', e)
  } finally {
    loading.value = false
  }
}

function playSong(item: HistoryItem) {
  const song = {
    id: item.songId,
    name: item.songName,
    ar: item.artist ? item.artist.split(', ').map((n: string) => ({ name: n })) : [],
    al: { picUrl: item.cover, name: '' },
    dt: item.duration,
  }
  player.play(song)
}

function goPage(p: number) {
  page.value = p
  fetchHistory()
}

onMounted(fetchHistory)
</script>

<template>
  <div class="history-page">
    <div class="page-header">
      <h2>播放历史</h2>
      <button class="btn-clear" @click="showConfirm = true" v-if="total > 0">清空全部</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="history.length === 0" class="empty">还没有播放记录</div>

    <template v-else>
      <div v-for="group in groups" :key="group.label" class="group">
        <div class="group-label">{{ group.label }}</div>
        <div
          v-for="item in group.items"
          :key="item.id"
          class="history-row"
          @click="playSong(item)"
        >
          <img :src="item.cover" alt="" class="song-cover" />
          <div class="song-info">
            <p class="song-name">{{ item.songName }}</p>
            <p class="song-artist">{{ item.artist }}</p>
          </div>
          <span class="song-duration">{{ formatDuration(item.duration) }}</span>
          <span class="played-at">{{ formatPlayedAt(item.playedAt) }}</span>
        </div>
      </div>

      <div class="pagination" v-if="totalPages > 1">
        <button :disabled="page <= 1" @click="goPage(page - 1)">上一页</button>
        <span class="page-info">{{ page }} / {{ totalPages }}</span>
        <button :disabled="page >= totalPages" @click="goPage(page + 1)">下一页</button>
      </div>
    </template>

    <div v-if="showConfirm" class="modal-overlay" @click.self="showConfirm = false">
      <div class="modal-box">
        <p>确定清空所有播放历史吗？</p>
        <div class="modal-actions">
          <button class="btn-cancel" @click="showConfirm = false">取消</button>
          <button class="btn-confirm" @click="doClear">确定清空</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.history-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  h2 { font-size: 22px; color: #1a1a2e; margin: 0; }
}

.btn-clear {
  padding: 6px 16px;
  border: 1px solid #e74c3c;
  border-radius: 16px;
  background: #fff;
  color: #e74c3c;
  font-size: 13px;
  cursor: pointer;
  &:hover { background: #e74c3c; color: #fff; }
}

.loading, .empty {
  text-align: center;
  padding: 60px;
  color: #999;
}

.group {
  margin-bottom: 24px;
}

.group-label {
  font-size: 15px;
  font-weight: 600;
  color: #1db954;
  padding: 8px 0;
  border-bottom: 1px solid #eee;
  margin-bottom: 8px;
}

.history-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.15s;

  &:hover { background: #f5f5f5; }
}

.song-cover {
  width: 44px;
  height: 44px;
  border-radius: 6px;
  object-fit: cover;
}

.song-info {
  flex: 1;
  min-width: 0;
}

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

.played-at {
  font-size: 12px;
  color: #bbb;
  width: 120px;
  text-align: right;
}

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

.btn-cancel {
  padding: 8px 24px;
  border-radius: 20px;
  border: none;
  background: #f0f0f0;
  color: #666;
  font-size: 14px;
  cursor: pointer;
}

.btn-confirm {
  padding: 8px 24px;
  border-radius: 20px;
  border: none;
  background: #e74c3c;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  &:hover { background: #c0392b; }
}
</style>
