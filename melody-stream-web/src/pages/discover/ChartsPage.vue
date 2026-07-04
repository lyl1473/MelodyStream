<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getCharts, getPlaylistDetail } from '@/api/discoverApi'
import { usePlayerStore } from '@/stores/playerStore'
import LikeButton from '@/components/player/LikeButton.vue'

const player = usePlayerStore()

interface Chart {
  id: number
  name: string
  coverImgUrl: string
  updateFrequency: string
  description: string
}

interface Track {
  id: number
  name: string
  dt: number
  ar: { name: string }[]
  al: { name: string; picUrl: string }
}

const charts = ref<Chart[]>([])
const loading = ref(true)

const selectedChart = ref<Chart | null>(null)
const tracks = ref<Track[]>([])
const detailLoading = ref(false)

function formatDuration(ms: number): string {
  const totalSeconds = Math.floor(ms / 1000)
  const minutes = Math.floor(totalSeconds / 60)
  const seconds = totalSeconds % 60
  return `${minutes}:${seconds.toString().padStart(2, '0')}`
}

async function selectChart(chart: Chart) {
  selectedChart.value = chart
  detailLoading.value = true
  try {
    const res: any = await getPlaylistDetail(chart.id)
    tracks.value = res.data?.playlist?.tracks || []
  } catch (e) {
    console.error('获取榜单详情失败', e)
    tracks.value = []
  } finally {
    detailLoading.value = false
  }
}

onMounted(async () => {
  try {
    const res: any = await getCharts()
    const list: Chart[] = res.data?.list || res.data || []
    charts.value = list.slice(0, 10)
  } catch (e) {
    console.error('获取排行榜失败', e)
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="charts-page">
    <h2 class="page-title">排行榜</h2>

    <div v-if="loading" class="loading">加载中...</div>
    <template v-else>
      <!-- 榜单卡片 -->
      <div class="chart-grid">
        <div
          v-for="chart in charts"
          :key="chart.id"
          class="chart-card"
          :class="{ active: selectedChart?.id === chart.id }"
          @click="selectChart(chart)"
        >
          <img :src="chart.coverImgUrl" :alt="chart.name" class="chart-cover" />
          <div class="chart-info">
            <p class="chart-name">{{ chart.name }}</p>
            <span class="chart-update">{{ chart.updateFrequency || '未知' }}</span>
          </div>
        </div>
      </div>

      <!-- 歌曲列表 -->
      <div v-if="selectedChart" class="song-section">
        <h3 class="song-section-title">{{ selectedChart.name }}</h3>
        <div v-if="detailLoading" class="loading">加载歌曲中...</div>
        <div v-else-if="tracks.length === 0" class="loading">暂无歌曲</div>
        <div v-else class="song-list">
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
  </div>
</template>

<style scoped lang="scss">
.charts-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 24px;
}

.page-title {
  font-size: 24px;
  color: #1a1a2e;
  margin: 0 0 24px;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #999;
  font-size: 15px;
}

// Chart Grid
.chart-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 16px;
  margin-bottom: 32px;
}

.chart-card {
  border-radius: 12px;
  overflow: hidden;
  background: #fff;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border: 2px solid transparent;

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }

  &.active {
    border-color: #1db954;
  }
}

.chart-cover {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
  display: block;
}

.chart-info {
  padding: 10px;
}

.chart-name {
  font-size: 14px;
  color: #333;
  margin: 0 0 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.chart-update {
  font-size: 12px;
  color: #999;
}

// Song Section
.song-section {
  margin-top: 8px;
}

.song-section-title {
  font-size: 18px;
  color: #1a1a2e;
  margin: 0 0 16px;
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

  &:last-child {
    border-bottom: none;
  }
}

.col-index {
  width: 40px;
  color: #999;
}

.col-title {
  flex: 1;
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
