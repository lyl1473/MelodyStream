<script setup lang="ts">
import { ref } from 'vue'
import { generateAiPlaylist } from '@/api/discoverApi'
import { usePlayerStore } from '@/stores/playerStore'

const player = usePlayerStore()

const mood = ref('')
const loading = ref(false)
const result = ref<any>(null)

const scenes = ['运动', '学习', '睡前', '旅行', '雨天', '放松', '工作', '恋爱']

async function generate() {
  if (!mood.value.trim()) return
  loading.value = true
  result.value = null
  try {
    const res: any = await generateAiPlaylist(mood.value.trim())
    result.value = res.data
  } catch (e) {
    console.error('生成失败', e)
  } finally {
    loading.value = false
  }
}

function selectScene(scene: string) {
  mood.value = scene
  // 自动生成
  loading.value = true
  result.value = null
  generateAiPlaylist(scene).then((res: any) => {
    result.value = res.data
  }).catch(() => {}).finally(() => { loading.value = false })
}

function playAll() {
  if (!result.value?.songs?.length) return
  const tracks = result.value.songs.map((s: any, i: number) => ({
    id: 100000 + i,
    name: s.name,
    ar: [{ name: s.artist }],
    al: { picUrl: 'https://picsum.photos/seed/ai' + i + '/200', name: '' },
    dt: 240000,
  }))
  player.setPlaylist(tracks, 0)
}
</script>

<template>
  <div class="ai-page">
    <h2 class="page-title">AI 智能歌单</h2>
    <p class="page-desc">输入场景描述或选择预设标签，AI 为你生成专属歌单</p>

    <!-- 场景预设 -->
    <div class="scene-tags">
      <button
        v-for="scene in scenes"
        :key="scene"
        class="scene-tag"
        :class="{ active: mood === scene }"
        @click="selectScene(scene)"
      >{{ scene }}</button>
    </div>

    <!-- 输入框 -->
    <div class="input-area">
      <input
        v-model="mood"
        type="text"
        placeholder="输入场景描述，如：晚上跑步、雨天看书、周末下午茶..."
        @keyup.enter="generate"
      />
      <button class="btn-generate" :disabled="loading || !mood.trim()" @click="generate">
        {{ loading ? '生成中...' : '生成歌单' }}
      </button>
    </div>

    <!-- 加载中 -->
    <div v-if="loading" class="loading">AI 正在思考中...</div>

    <!-- 生成结果 -->
    <div v-if="result" class="result-section">
      <div class="result-header">
        <h3>{{ result.name }}</h3>
        <p class="reason">{{ result.reason }}</p>
        <button class="btn-play-all" @click="playAll">播放全部</button>
      </div>

      <div class="song-list">
        <div v-for="(song, index) in result.songs" :key="index" class="song-item">
          <span class="song-index">{{ index + 1 }}</span>
          <img :src="'https://picsum.photos/seed/ai' + index + '/60'" alt="" class="song-cover" />
          <div class="song-info">
            <p class="song-name">{{ song.name }}</p>
            <p class="song-artist">{{ song.artist }}</p>
          </div>
          <span class="song-reason">{{ song.reason }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.ai-page {
  max-width: 700px;
  margin: 0 auto;
  padding: 24px;
}

.page-title {
  font-size: 24px;
  color: var(--color-text);
  margin: 0 0 8px;
}

.page-desc {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0 0 24px;
}

// 场景标签
.scene-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 20px;
}

.scene-tag {
  padding: 8px 22px;
  border-radius: 20px;
  border: 1px solid var(--color-border);
  background: var(--color-card-bg);
  color: var(--color-text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover { border-color: var(--color-primary); color: var(--color-primary); }
  &.active { background: var(--color-primary); color: #fff; border-color: var(--color-primary); }
}

// 输入
.input-area {
  display: flex;
  gap: 10px;
  margin-bottom: 24px;

  input {
    flex: 1;
    padding: 12px 16px;
    border: 2px solid var(--color-border);
    border-radius: 24px;
    font-size: 15px;
    outline: none;
    background: var(--color-card-bg);
    color: var(--color-text);
    transition: border-color 0.2s;
    &:focus { border-color: var(--color-primary); }
  }

  .btn-generate {
    padding: 12px 28px;
    border: none;
    border-radius: 24px;
    background: var(--color-primary);
    color: #fff;
    font-size: 15px;
    cursor: pointer;
    white-space: nowrap;
    &:disabled { opacity: 0.5; cursor: default; }
    &:not(:disabled):hover { background: var(--color-primary-hover); }
  }
}

.loading {
  text-align: center;
  padding: 60px;
  color: var(--color-text-secondary);
  font-size: 16px;
}

// 结果
.result-section {
  margin-top: 8px;
}

.result-header {
  margin-bottom: 20px;

  h3 {
    font-size: 20px;
    color: var(--color-text);
    margin: 0 0 8px;
  }

  .reason {
    font-size: 14px;
    color: var(--color-text-secondary);
    margin: 0 0 16px;
    line-height: 1.5;
  }
}

.btn-play-all {
  padding: 8px 24px;
  border: none;
  border-radius: 20px;
  background: var(--color-primary);
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  &:hover { background: var(--color-primary-hover); }
}

.song-list {
  border-radius: 12px;
  overflow: hidden;
}

.song-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-bottom: 1px solid var(--color-border);
  transition: background 0.15s;

  &:hover { background: rgba(194, 12, 12, 0.03); }
}

.song-index {
  width: 24px;
  text-align: center;
  color: var(--color-text-secondary);
  font-size: 14px;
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
  color: var(--color-text);
  margin: 0;
}

.song-artist {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin: 2px 0 0;
}

.song-reason {
  font-size: 12px;
  color: var(--color-text-secondary);
  max-width: 150px;
  text-align: right;
}
</style>
