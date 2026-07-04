<script setup lang="ts">
import { useThemeStore } from '@/stores/themeStore'

const themeStore = useThemeStore()

const themeList = themeStore.themes()

function getPreviewStyle(t: typeof themeList[0]) {
  return {
    '--preview-primary': t.color,
    '--preview-bg': t.bg,
  } as any
}
</script>

<template>
  <div class="settings-page">
    <h2 class="page-title">设置</h2>

    <!-- 主题切换 -->
    <section class="section">
      <h3>主题切换</h3>
      <div class="theme-grid">
        <div
          v-for="t in themeList"
          :key="t.name"
          class="theme-card"
          :class="{ active: themeStore.theme === t.name }"
          :style="getPreviewStyle(t)"
          @click="themeStore.setTheme(t.name)"
        >
          <div class="preview-header" :style="{ background: t.color }">
            <span class="preview-dot"></span>
          </div>
          <div class="preview-body" :style="{ background: t.bg }">
            <div class="preview-line" :style="{ background: t.color }"></div>
            <div class="preview-line short" :style="{ background: t.color }"></div>
          </div>
          <div class="theme-label">{{ t.label }}</div>
        </div>
      </div>
      <p class="current-theme">当前：{{ themeList.find(t => t.name === themeStore.theme)?.label }}</p>
    </section>

    <!-- 关于 -->
    <section class="section">
      <h3>关于</h3>
      <div class="about-info">
        <div class="info-row"><span>应用</span><span>MelodyStream</span></div>
        <div class="info-row"><span>版本</span><span>1.0.0</span></div>
        <div class="info-row"><span>数据来源</span><span>网易云音乐 API</span></div>
      </div>
    </section>
  </div>
</template>

<style scoped lang="scss">
.settings-page {
  max-width: 700px;
  margin: 0 auto;
  padding: 24px;
}

.page-title {
  font-size: 22px;
  color: var(--color-text);
  margin: 0 0 24px;
}

.section {
  margin-bottom: 32px;

  h3 {
    font-size: 17px;
    color: var(--color-text);
    margin: 0 0 16px;
  }
}

// Theme Grid
.theme-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.theme-card {
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  border: 3px solid var(--color-border);
  transition: all 0.2s;
  background: var(--color-card-bg);

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }

  &.active {
    border-color: var(--preview-primary);
  }
}

.preview-header {
  height: 40px;
  display: flex;
  align-items: center;
  padding: 0 12px;
}

.preview-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.6);
}

.preview-body {
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.preview-line {
  height: 6px;
  border-radius: 3px;
  opacity: 0.2;

  &.short {
    width: 60%;
  }
}

.theme-label {
  text-align: center;
  padding: 8px 0;
  font-size: 13px;
  color: var(--color-text);
  font-weight: 500;
}

.current-theme {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 12px 0 0;
}

// About
.about-info {
  background: var(--color-card-bg);
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid var(--color-border);
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 12px 16px;
  font-size: 14px;
  color: var(--color-text);
  border-bottom: 1px solid var(--color-border);

  &:last-child { border-bottom: none; }

  span:last-child {
    color: var(--color-text-secondary);
  }
}
</style>
