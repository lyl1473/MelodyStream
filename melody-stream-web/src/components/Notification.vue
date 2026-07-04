<script setup lang="ts">
import { ref, watch } from 'vue'

export interface NotificationItem {
  id: number
  message: string
  type: 'success' | 'error' | 'info'
}

const notifications = ref<NotificationItem[]>([])

let nextId = 0

function show(message: string, type: 'success' | 'error' | 'info' = 'info') {
  const id = nextId++
  notifications.value.push({ id, message, type })
  setTimeout(() => {
    notifications.value = notifications.value.filter(n => n.id !== id)
  }, 3000)
}

watch(notifications, () => {})

defineExpose({ show })
</script>

<template>
  <div class="notification-container">
    <transition-group name="notify">
      <div
        v-for="n in notifications"
        :key="n.id"
        :class="['notification-item', n.type]"
      >
        {{ n.message }}
      </div>
    </transition-group>
  </div>
</template>

<style scoped lang="scss">
.notification-container {
  position: fixed;
  top: 20px;
  right: 20px;
  z-index: 9999;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.notification-item {
  padding: 12px 20px;
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);

  &.success { background: #1db954; }
  &.error { background: #e74c3c; }
  &.info { background: #3498db; }
}

.notify-enter-active { transition: all 0.3s ease; }
.notify-leave-active { transition: all 0.3s ease; }
.notify-enter-from { opacity: 0; transform: translateX(50px); }
.notify-leave-to { opacity: 0; transform: translateX(50px); }
</style>
