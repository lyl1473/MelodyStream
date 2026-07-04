<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { addFavorite, removeFavorite, getFavorites } from '@/api/discoverApi'

const props = defineProps<{
  songId: string
  songName: string
  artist: string
  cover: string
  duration: number
}>()

const isLiked = ref(false)
const animating = ref(false)

async function checkLiked() {
  try {
    const res: any = await getFavorites(1, 200)
    const list = res.data?.records || []
    isLiked.value = list.some((f: any) => f.songId === props.songId)
  } catch {
    isLiked.value = false
  }
}

async function toggle() {
  animating.value = true
  try {
    if (isLiked.value) {
      await removeFavorite(Number(props.songId))
      isLiked.value = false
    } else {
      await addFavorite({
        songId: props.songId,
        songName: props.songName,
        artist: props.artist,
        cover: props.cover,
        duration: props.duration,
      })
      isLiked.value = true
    }
  } catch (e) {
    console.error('操作收藏失败', e)
  }
  setTimeout(() => { animating.value = false }, 300)
}

onMounted(checkLiked)
watch(() => props.songId, checkLiked)
</script>

<template>
  <button
    class="like-btn"
    :class="{ liked: isLiked, animating }"
    @click.stop="toggle"
    :title="isLiked ? '取消收藏' : '收藏'"
  >
    {{ isLiked ? '♥' : '♡' }}
  </button>
</template>

<style scoped lang="scss">
.like-btn {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  color: #ccc;
  padding: 2px 6px;
  transition: all 0.2s;

  &:hover {
    color: #e74c3c;
    transform: scale(1.2);
  }

  &.liked {
    color: #e74c3c;
  }

  &.animating {
    animation: heartPop 0.3s ease;
  }
}

@keyframes heartPop {
  0% { transform: scale(1); }
  50% { transform: scale(1.4); }
  100% { transform: scale(1); }
}
</style>
