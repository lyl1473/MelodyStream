<script setup lang="ts">
import SideBar from '@/components/SideBar.vue'
import TopNav from '@/components/TopNav.vue'
import PlayerBar from '@/components/player/PlayerBar.vue'
</script>

<template>
  <div class="app-layout">
    <SideBar />
    <TopNav />
    <main class="main-content">
      <router-view v-slot="{ Component, route }">
        <transition :name="route.meta.transition || 'fade'" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
    <PlayerBar />
  </div>
</template>

<style scoped lang="scss">
.app-layout {
  min-height: 100vh;
  background: var(--color-bg);
}

.main-content {
  margin-left: 200px;
  margin-top: 50px;
  margin-bottom: 60px;
  min-height: calc(100vh - 110px);
}
</style>

<style lang="scss">
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-enter-active,
.slide-leave-active {
  transition: all 0.3s ease;
}
.slide-enter-from {
  transform: translateX(20px);
  opacity: 0;
}
.slide-leave-to {
  transform: translateX(-20px);
  opacity: 0;
}
</style>
