<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getArtists } from '@/api/discoverApi'

const router = useRouter()

interface Artist {
  id: number
  name: string
  img1v1Url: string
  albumSize: number
  musicSize: number
}

const categories = [
  { label: '全部', area: -1, type: 1 },
  { label: '华语男', area: 7, type: 1 },
  { label: '华语女', area: 7, type: 2 },
  { label: '华语组合', area: 7, type: 3 },
  { label: '欧美男', area: 96, type: 1 },
  { label: '欧美女', area: 96, type: 2 },
  { label: '日本男', area: 8, type: 1 },
  { label: '日本女', area: 8, type: 2 },
  { label: '韩国男', area: 16, type: 1 },
  { label: '韩国女', area: 16, type: 2 },
]

const alphabet = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('')

const activeArea = ref(-1)
const activeType = ref(1)
const activeLetter = ref('')
const artists = ref<Artist[]>([])
const loading = ref(true)

async function fetchArtists() {
  loading.value = true
  try {
    const res: any = await getArtists(activeArea.value, activeType.value, 1, 50)
    const list = res.data?.artists || []
    if (activeLetter.value) {
      artists.value = list.filter((a: Artist) =>
        a.name.startsWith(activeLetter.value)
      )
    } else {
      artists.value = list
    }
  } catch (e) {
    console.error('获取歌手失败', e)
    artists.value = []
  } finally {
    loading.value = false
  }
}

function setCategory(area: number, type: number) {
  activeArea.value = area
  activeType.value = type
  fetchArtists()
}

function setLetter(letter: string) {
  activeLetter.value = activeLetter.value === letter ? '' : letter
  fetchArtists()
}

function isActive(area: number, type: number): boolean {
  return activeArea.value === area && activeType.value === type
}

onMounted(fetchArtists)
</script>

<template>
  <div class="artists-page">
    <h2 class="page-title">歌手</h2>

    <!-- 分类 -->
    <div class="category-tabs">
      <button
        v-for="cat in categories"
        :key="`${cat.area}-${cat.type}`"
        class="cat-btn"
        :class="{ active: isActive(cat.area, cat.type) }"
        @click="setCategory(cat.area, cat.type)"
      >
        {{ cat.label }}
      </button>
    </div>

    <!-- 字母索引 -->
    <div class="alphabet-bar">
      <button
        v-for="letter in alphabet"
        :key="letter"
        class="letter-btn"
        :class="{ active: activeLetter === letter }"
        @click="setLetter(letter)"
      >
        {{ letter }}
      </button>
    </div>

    <!-- 歌手列表 -->
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="artists.length === 0" class="loading">暂无歌手</div>
    <div v-else class="artist-grid">
      <div
        v-for="artist in artists"
        :key="artist.id"
        class="artist-card"
        @click="router.push(`/artists/${artist.id}`)"
      >
        <div class="artist-avatar">
          <img
            v-if="artist.img1v1Url"
            :src="artist.img1v1Url"
            :alt="artist.name"
          />
          <div v-else class="avatar-placeholder">{{ artist.name.charAt(0) }}</div>
        </div>
        <p class="artist-name">{{ artist.name }}</p>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.artists-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 24px;
}

.page-title {
  font-size: 24px;
  color: var(--color-text);
  margin: 0 0 20px;
}

.category-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.cat-btn {
  padding: 6px 16px;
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

.alphabet-bar {
  display: flex;
  gap: 4px;
  margin-bottom: 24px;
  overflow-x: auto;
  padding-bottom: 4px;
  &::-webkit-scrollbar { height: 3px; }
  &::-webkit-scrollbar-thumb { background: #ddd; border-radius: 2px; }
}

.letter-btn {
  flex-shrink: 0;
  width: 32px; height: 32px;
  border-radius: 50%;
  border: none;
  background: transparent;
  color: var(--color-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  &:hover { color: var(--color-primary); font-weight: bold; }
  &.active { background: var(--color-primary); color: #fff; font-weight: bold; }
}

.loading { text-align: center; padding: 60px; color: var(--color-text-secondary); }

.artist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(130px, 1fr));
  gap: 20px;
}

.artist-card {
  text-align: center;
  cursor: pointer;
  transition: transform 0.2s;
  &:hover { transform: translateY(-3px); }
}

.artist-avatar {
  width: 110px; height: 110px;
  border-radius: 50%;
  overflow: hidden;
  margin: 0 auto 8px;
  background: var(--color-border);
  img { width: 100%; height: 100%; object-fit: cover; }
}

.avatar-placeholder {
  width: 100%; height: 100%;
  display: flex; align-items: center; justify-content: center;
  font-size: 32px; color: #fff;
  background: linear-gradient(135deg, var(--color-primary), #191414);
}

.artist-name {
  font-size: 14px; color: var(--color-text); margin: 0;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
</style>
