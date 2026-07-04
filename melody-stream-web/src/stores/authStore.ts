import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi } from '@/api/authApi'
import request from '@/api/http'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref<any>(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)

  async function login(credentials: { username: string; password: string }) {
    const res: any = await loginApi(credentials)
    token.value = res.data.token
    user.value = res.data
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('user', JSON.stringify(res.data))
  }

  async function register(data: { username: string; password: string; email?: string }) {
    const res: any = await registerApi(data)
    token.value = res.data.token
    user.value = res.data
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('user', JSON.stringify(res.data))
  }

  async function fetchProfile() {
    const res: any = await request.get('/api/v1/users/profile')
    user.value = res.data
    localStorage.setItem('user', JSON.stringify(res.data))
  }

  function guestLogin(data: any) {
    token.value = data.token
    user.value = data
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(data))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return { token, user, isLoggedIn, login, register, fetchProfile, guestLogin, logout }
})
