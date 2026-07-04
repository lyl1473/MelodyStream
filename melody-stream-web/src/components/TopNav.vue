<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { search } from '@/api/discoverApi'

const router = useRouter()
const route = useRoute()

const keyword = ref('')
const showSuggest = ref(false)
const suggestData = ref<any>(null)
let suggestTimer: ReturnType<typeof setTimeout> | null = null

function handleSearch() {
  const kw = keyword.value.trim()
  if (!kw) return
  showSuggest.value = false
  router.push({ path: '/search', query: { keyword: kw } })
}

function onInput() {
  const kw = keyword.value.trim()
  if (kw.length === 0) {
    showSuggest.value = false
    suggestData.value = null
    return
  }
  showSuggest.value = true
  if (suggestTimer) clearTimeout(suggestTimer)
  suggestTimer = setTimeout(() => {
    search(kw, 1, 1, 5).then((res: any) => {
      suggestData.value = res.data?.result || null
    }).catch(() => {})
  }, 300)
}

function goItem(type: number, item: any) {
  showSuggest.value = false
  keyword.value = item.name
  if (type === 100) {
    router.push(`/artists/${item.id}`)
  } else if (type === 10) {
    router.push(`/albums/${item.id}`)
  } else {
    router.push({ path: '/search', query: { keyword: item.name } })
  }
}
</script>

<template>
  <header class="top-bar">
    <div class="top-inner">
      <div class="search-area" style="position:relative">
        <input
          v-model="keyword"
          type="text"
          class="search-input"
          placeholder="搜索歌曲、歌手、专辑..."
          @keyup.enter="handleSearch"
          @input="onInput"
          @focus="keyword.trim() && (showSuggest = true)"
          @blur="setTimeout(() => showSuggest = false, 200)"
        />
        <button class="btn-search" @click="handleSearch">🔍</button>

        <div v-if="showSuggest && suggestData" class="suggest-dropdown">
          <div v-if="suggestData.songs?.length" class="suggest-group">
            <div class="suggest-title">单曲</div>
            <div v-for="s in suggestData.songs" :key="s.id" class="suggest-item" @mousedown.prevent="goItem(1, s)">
              <span>{{ s.name }}</span>
              <span class="suggest-desc">{{ s.artists?.[0]?.name || s.ar?.[0]?.name }}</span>
            </div>
          </div>
          <div v-if="suggestData.artists?.length" class="suggest-group">
            <div class="suggest-title">歌手</div>
            <div v-for="a in suggestData.artists" :key="a.id" class="suggest-item" @mousedown.prevent="goItem(100, a)">
              <span>{{ a.name }}</span>
            </div>
          </div>
          <div v-if="suggestData.albums?.length" class="suggest-group">
            <div class="suggest-title">专辑</div>
            <div v-for="a in suggestData.albums" :key="a.id" class="suggest-item" @mousedown.prevent="goItem(10, a)">
              <span>{{ a.name }}</span>
            </div>
          </div>
        </div>
      </div>
      <div class="top-actions">
        <router-link to="/settings" class="top-link" :class="{ active: route.path === '/settings' }">设置</router-link>
        <router-link to="/profile" class="top-link" :class="{ active: route.path === '/profile' }">个人中心</router-link>
      </div>
    </div>
  </header>
</template>

<style scoped lang="scss">
.top-bar {
  position: fixed;
  top: 0;
  left: 200px;
  right: 0;
  height: 50px;
  background: var(--color-card-bg);
  border-bottom: 1px solid var(--player-border);
  z-index: 90;
  display: flex;
  align-items: center;
}

.top-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  padding: 0 24px;
}

.search-area {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  max-width: 500px;
}

.search-input {
  flex: 1;
  padding: 8px 16px;
  border: 2px solid var(--color-border);
  border-radius: 24px;
  background: var(--color-bg);
  color: var(--color-text);
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s;

  &:focus { border-color: var(--color-primary); }
  &::placeholder { color: var(--color-text-secondary); }
}

.btn-search {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  padding: 4px 8px;
}

// 搜索建议
.suggest-dropdown {
  position: absolute;
  top: 40px;
  left: 0;
  right: 40px;
  background: var(--color-card-bg);
  border: 1px solid var(--color-border);
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  z-index: 200;
  padding: 8px 0;
  max-height: 350px;
  overflow-y: auto;
}

.suggest-group { padding: 4px 0; }
.suggest-title { font-size: 12px; color: var(--color-text-secondary); padding: 4px 16px; }
.suggest-item {
  display: flex; justify-content: space-between;
  padding: 7px 16px; cursor: pointer; font-size: 14px; color: var(--color-text);
  &:hover { background: rgba(194,12,12,0.05); }
}
.suggest-desc { font-size: 12px; color: var(--color-text-secondary); }

.top-actions {
  display: flex;
  gap: 16px;

  .top-link {
    font-size: 13px;
    color: var(--color-text-secondary);
    text-decoration: none;
    transition: color 0.2s;

    &:hover, &.active {
      color: var(--color-primary);
    }
  }
}
</style>
