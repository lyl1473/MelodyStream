import { defineStore } from 'pinia'
import { ref } from 'vue'

export type ThemeName = 'aurora' | 'dark' | 'sakura'

const THEME_KEY = 'app_theme'

export const useThemeStore = defineStore('theme', () => {
  const saved = (localStorage.getItem(THEME_KEY) || 'aurora') as ThemeName
  const theme = ref<ThemeName>(saved)

  // 初始化时应用主题
  document.documentElement.dataset.theme = saved

  function themes(): { name: ThemeName; label: string; color: string; bg: string }[] {
    return [
      { name: 'aurora', label: '极光蓝', color: '#1db954', bg: '#f5f5f5' },
      { name: 'dark', label: '暗夜黑', color: '#1db954', bg: '#121212' },
      { name: 'sakura', label: '樱花粉', color: '#e91e63', bg: '#fff5f7' },
    ]
  }

  function setTheme(name: ThemeName) {
    theme.value = name
    localStorage.setItem(THEME_KEY, name)
    document.documentElement.dataset.theme = name
  }

  return { theme, themes, setTheme }
})
