import { ref } from 'vue'

type NotificationType = 'success' | 'error' | 'info'

interface ToastItem {
  id: number
  message: string
  type: NotificationType
}

const toasts = ref<ToastItem[]>([])
let nextId = 0

export function useNotification() {
  function show(message: string, type: NotificationType = 'info') {
    const id = nextId++
    toasts.value.push({ id, message, type })
    setTimeout(() => {
      toasts.value = toasts.value.filter(t => t.id !== id)
    }, 3000)
  }

  return { show, toasts }
}
