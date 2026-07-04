<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import AuthModal from './AuthModal.vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const showAuthModal = ref(false)

const navItems = [
  { name: '推荐', path: '/discover', icon: '🎵' },
  { name: '排行榜', path: '/discover/charts', icon: '📊' },
  { name: '歌手', path: '/artists', icon: '🎤' },
  { name: '收藏', path: '/favorites', icon: '♥' },
  { name: '历史', path: '/history', icon: '🕐' },
  { name: 'AI 歌单', path: '/ai/playlist', icon: '🤖' },
]
</script>

<template>
  <aside class="sidebar">
    <div class="logo" @click="router.push('/')">
      <span class="logo-icon">🎵</span>
      <span class="logo-text">音乐流</span>
    </div>

    <nav class="nav-list">
      <router-link
        v-for="item in navItems"
        :key="item.path"
        :to="item.path"
        class="nav-item"
        :class="{ active: route.path === item.path }"
      >
        <span class="nav-icon">{{ item.icon }}</span>
        <span class="nav-label">{{ item.name }}</span>
      </router-link>
    </nav>

    <div class="sidebar-footer">
      <template v-if="authStore.isLoggedIn">
        <div class="user-info" @click="router.push('/profile')">
          <span class="user-avatar">{{ authStore.user?.nickname?.charAt(0) || 'U' }}</span>
          <span class="user-name">{{ authStore.user?.nickname || '用户' }}</span>
        </div>
        <button class="btn-logout" @click="authStore.logout(); router.push('/')">退出登录</button>
      </template>
      <template v-else>
        <button class="btn-login" @click="showAuthModal = true">登录 / 注册</button>
      </template>
    </div>

    <AuthModal
      v-if="showAuthModal"
      @close="showAuthModal = false"
      @success="showAuthModal = false"
    />
  </aside>
</template>

<style scoped lang="scss">
.sidebar {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 60px;
  width: 200px;
  background: var(--sidebar-bg);
  border-right: 1px solid var(--player-border);
  display: flex;
  flex-direction: column;
  z-index: 100;
  overflow-y: auto;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 18px 20px;
  cursor: pointer;
  border-bottom: 1px solid var(--player-border);

  .logo-icon { font-size: 24px; }
  .logo-text {
    font-size: 18px;
    font-weight: bold;
    color: var(--color-primary);
  }
}

.nav-list {
  flex: 1;
  padding: 12px 0;

  .nav-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 12px 20px;
    text-decoration: none;
    color: var(--color-text);
    font-size: 14px;
    transition: all 0.2s;
    border-left: 3px solid transparent;

    &:hover {
      background: rgba(194, 12, 12, 0.05);
      color: var(--color-primary);
    }

    &.active {
      background: rgba(194, 12, 12, 0.08);
      color: var(--color-primary);
      border-left-color: var(--color-primary);
      font-weight: 600;
    }
  }

  .nav-icon { font-size: 16px; width: 24px; text-align: center; }
}

.sidebar-footer {
  padding: 12px 16px;
  border-top: 1px solid var(--player-border);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px;
  border-radius: 8px;
  transition: background 0.2s;

  &:hover { background: rgba(194, 12, 12, 0.05); }
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--color-primary);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
}

.user-name {
  font-size: 13px;
  color: var(--color-text);
}

.btn-logout {
  width: 100%;
  padding: 6px;
  border-radius: 16px;
  border: 1px solid var(--color-text-secondary);
  background: transparent;
  color: var(--color-text-secondary);
  font-size: 12px;
  margin-top: 6px;
  cursor: pointer;
  transition: all 0.2s;
  &:hover { border-color: var(--color-primary); color: var(--color-primary); }
}

.btn-login {
  width: 100%;
  padding: 8px;
  border-radius: 20px;
  border: 1px solid var(--color-primary);
  background: transparent;
  color: var(--color-primary);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    background: var(--color-primary);
    color: #fff;
  }
}
</style>
