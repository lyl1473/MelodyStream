<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { guestLogin as guestLoginApi } from '@/api/authApi'

const authStore = useAuthStore()

const emit = defineEmits<{ close: []; success: [] }>()

const activeTab = ref<'login' | 'register'>('login')

const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ username: '', password: '', confirmPassword: '', email: '' })
const errorMsg = ref('')

async function handleLogin() {
  if (!loginForm.username || !loginForm.password) { errorMsg.value = '请填写用户名和密码'; return }
  try {
    errorMsg.value = ''
    await authStore.login(loginForm)
    emit('success')
  } catch (e: any) { errorMsg.value = e.response?.data?.message || '登录失败' }
}

async function handleRegister() {
  if (!registerForm.username || !registerForm.password) { errorMsg.value = '请填写完整信息'; return }
  if (registerForm.password !== registerForm.confirmPassword) { errorMsg.value = '两次密码不一致'; return }
  try {
    errorMsg.value = ''
    await authStore.register({ username: registerForm.username, password: registerForm.password, email: registerForm.email || undefined })
    emit('success')
  } catch (e: any) { errorMsg.value = e.response?.data?.message || '注册失败' }
}

async function handleGuest() {
  try {
    errorMsg.value = ''
    const res: any = await guestLoginApi()
    authStore.guestLogin(res.data)
    emit('success')
  } catch (e: any) { errorMsg.value = e.response?.data?.message || '游客登录失败' }
}

function switchTab(tab: 'login' | 'register') {
  activeTab.value = tab
  errorMsg.value = ''
}
</script>

<template>
  <div class="modal-overlay" @click.self="emit('close')">
    <div class="modal-content">
      <button class="close-btn" @click="emit('close')">✕</button>
      <h2>{{ activeTab === 'login' ? '登录' : '注册' }}</h2>

      <div class="tabs">
        <span :class="{ active: activeTab === 'login' }" @click="switchTab('login')">登录</span>
        <span :class="{ active: activeTab === 'register' }" @click="switchTab('register')">注册</span>
      </div>

      <form v-if="activeTab === 'login'" @submit.prevent="handleLogin">
        <input v-model="loginForm.username" type="text" placeholder="用户名" />
        <input v-model="loginForm.password" type="password" placeholder="密码" />
        <p v-if="errorMsg" class="error">{{ errorMsg }}</p>
        <button type="submit" class="submit-btn">登录</button>
        <button type="button" class="guest-btn" @click="handleGuest">游客登录</button>
      </form>

      <form v-if="activeTab === 'register'" @submit.prevent="handleRegister">
        <input v-model="registerForm.username" type="text" placeholder="用户名" />
        <input v-model="registerForm.password" type="password" placeholder="密码" />
        <input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" />
        <input v-model="registerForm.email" type="email" placeholder="邮箱（选填）" />
        <p v-if="errorMsg" class="error">{{ errorMsg }}</p>
        <button type="submit" class="submit-btn">注册</button>
      </form>
    </div>
  </div>
</template>

<style scoped lang="scss">
.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.5);
  display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal-content {
  background: var(--color-card-bg); border-radius: 12px; padding: 32px;
  width: 400px; max-width: 90%; position: relative;
}
.close-btn { position: absolute; top: 12px; right: 16px; background: none; font-size: 20px; color: var(--color-text-secondary); }
h2 { text-align: center; margin-bottom: 20px; color: var(--color-text); }
.tabs {
  display: flex; justify-content: center; gap: 20px; margin-bottom: 24px;
  span {
    cursor: pointer; color: var(--color-text-secondary); font-size: 16px;
    padding-bottom: 4px; border-bottom: 2px solid transparent;
    &.active { color: var(--color-primary); border-bottom-color: var(--color-primary); }
  }
}
form { display: flex; flex-direction: column; gap: 14px; }
input {
  padding: 10px 14px; border: 1px solid var(--color-border); border-radius: 8px;
  font-size: 14px; outline: none; background: var(--color-card-bg); color: var(--color-text);
  &:focus { border-color: var(--color-primary); }
}
.submit-btn {
  padding: 12px; border-radius: 8px; background: var(--color-primary);
  color: #fff; font-size: 16px; border: none;
  &:hover { background: var(--color-primary-hover); }
}
.guest-btn {
  padding: 10px; border-radius: 8px; background: transparent;
  color: var(--color-primary); font-size: 14px; border: 1px solid var(--color-primary);
  transition: all 0.2s;
  &:hover { background: var(--color-primary); color: #fff; }
}
.error { color: #e74c3c; font-size: 13px; text-align: center; }
</style>
