<script setup lang="ts">
import { onMounted, ref, reactive } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import request from '@/api/http'
import { useNotification } from '@/composables/useNotification'

const authStore = useAuthStore()
const { show: showNotify, toasts } = useNotification()
const loading = ref(true)
const editing = ref(false)
const showPwdModal = ref(false)

const editForm = reactive({
  nickname: '',
  email: '',
  signature: '',
  avatar: '',
})

const pwdForm = ref({ oldPassword: '', newPassword: '', confirmNewPassword: '' })

onMounted(async () => {
  try {
    if (authStore.isLoggedIn) {
      await authStore.fetchProfile()
      // 填充编辑表单
      editForm.nickname = authStore.user?.nickname || ''
      editForm.email = authStore.user?.email || ''
      editForm.signature = authStore.user?.signature || ''
      editForm.avatar = authStore.user?.avatar || ''
    }
  } finally { loading.value = false }
})

function startEdit() {
  editForm.nickname = authStore.user?.nickname || ''
  editForm.email = authStore.user?.email || ''
  editForm.signature = authStore.user?.signature || ''
  editForm.avatar = authStore.user?.avatar || ''
  editing.value = true
}

async function saveProfile() {
  try {
    await request.put('/api/v1/users/profile', {
      nickname: editForm.nickname,
      email: editForm.email,
      signature: editForm.signature,
    })
    // 如果填了头像URL也更新
    if (editForm.avatar && editForm.avatar !== authStore.user?.avatar) {
      await request.put('/api/v1/users/profile', { avatar: editForm.avatar })
    }
    await authStore.fetchProfile()
    editing.value = false
    showNotify('保存成功', 'success')
  } catch (e: any) {
    showNotify(e.response?.data?.message || '保存失败', 'error')
  }
}

async function handleChangePassword() {
  if (pwdForm.value.newPassword !== pwdForm.value.confirmNewPassword) {
    showNotify('两次密码不一致', 'error'); return
  }
  try {
    await request.put('/api/v1/users/password', {
      oldPassword: pwdForm.value.oldPassword,
      newPassword: pwdForm.value.newPassword,
    })
    showNotify('密码修改成功', 'success')
    showPwdModal.value = false
    pwdForm.value = { oldPassword: '', newPassword: '', confirmNewPassword: '' }
  } catch (e: any) { showNotify(e.response?.data?.message || '修改失败', 'error') }
}

function formatDate(dateStr: string): string {
  if (!dateStr) return '-'
  return dateStr.split('T')[0]
}
</script>

<template>
  <div class="profile-page">
    <div v-if="loading" class="loading">加载中...</div>

    <div v-else class="profile-card">
      <!-- 头像 -->
      <div class="avatar" @click="editing = true">
        <img :src="authStore.user?.avatar || 'https://picsum.photos/seed/default/200'" alt="头像" />
        <div class="avatar-overlay" v-if="!editing">更换头像</div>
      </div>

      <!-- 查看模式 -->
      <template v-if="!editing">
        <h2>{{ authStore.user?.nickname || '未设置昵称' }}</h2>
        <p class="username">@{{ authStore.user?.username }}</p>
        <p class="signature">{{ authStore.user?.signature || '这个人很懒，什么都没写' }}</p>

        <div class="info-grid">
          <div class="info-item">
            <span class="label">邮箱</span>
            <span class="value">{{ authStore.user?.email || '未设置' }}</span>
          </div>
          <div class="info-item">
            <span class="label">注册时间</span>
            <span class="value">{{ formatDate(authStore.user?.createTime) }}</span>
          </div>
        </div>

        <div class="btn-group">
          <button class="btn-primary" @click="startEdit">编辑资料</button>
          <button class="btn-outline" @click="showPwdModal = true">修改密码</button>
        </div>
      </template>

      <!-- 编辑模式 -->
      <template v-else>
        <h2>编辑资料</h2>
        <div class="edit-form">
          <div class="field">
            <label>头像链接</label>
            <input v-model="editForm.avatar" type="text" placeholder="输入头像图片URL" />
          </div>
          <div class="field">
            <label>昵称</label>
            <input v-model="editForm.nickname" type="text" placeholder="输入昵称" />
          </div>
          <div class="field">
            <label>邮箱</label>
            <input v-model="editForm.email" type="email" placeholder="输入邮箱" />
          </div>
          <div class="field">
            <label>个性签名</label>
            <textarea v-model="editForm.signature" placeholder="写一句话介绍自己" rows="3" />
          </div>
          <div class="btn-group">
            <button class="btn-primary" @click="saveProfile">保存</button>
            <button class="btn-outline" @click="editing = false">取消</button>
          </div>
        </div>
      </template>
    </div>

    <!-- 修改密码弹窗 -->
    <div v-if="showPwdModal" class="modal-overlay" @click.self="showPwdModal = false">
      <div class="modal-content">
        <h3>修改密码</h3>
        <form @submit.prevent="handleChangePassword">
          <input v-model="pwdForm.oldPassword" type="password" placeholder="原密码" />
          <input v-model="pwdForm.newPassword" type="password" placeholder="新密码" />
          <input v-model="pwdForm.confirmNewPassword" type="password" placeholder="确认新密码" />
          <button type="submit" class="submit-btn">确认修改</button>
          <button type="button" class="cancel-btn" @click="showPwdModal = false">取消</button>
        </form>
      </div>
    </div>

    <div class="toast-container">
      <div v-for="t in toasts" :key="t.id" :class="['toast-item', t.type]">{{ t.message }}</div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.profile-page { display: flex; justify-content: center; padding-top: 40px; }
.loading { text-align: center; color: var(--color-text-secondary); padding-top: 100px; }

.profile-card {
  background: var(--color-card-bg); border-radius: 12px; padding: 40px;
  width: 500px; max-width: 100%; text-align: center; box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.avatar {
  position: relative; width: 100px; height: 100px; border-radius: 50%;
  overflow: hidden; margin: 0 auto 16px; cursor: pointer;

  img { width: 100%; height: 100%; object-fit: cover; }

  .avatar-overlay {
    position: absolute; inset: 0; background: rgba(0,0,0,0.5);
    color: #fff; display: flex; align-items: center; justify-content: center;
    font-size: 13px; opacity: 0; transition: opacity 0.2s;
  }
  &:hover .avatar-overlay { opacity: 1; }
}

h2 { font-size: 22px; color: var(--color-text); margin-bottom: 4px; }
.username { color: var(--color-text-secondary); font-size: 14px; margin-bottom: 8px; }
.signature { color: var(--color-text-secondary); font-size: 14px; margin-bottom: 24px; }

.info-grid { text-align: left; border-top: 1px solid var(--color-border); padding-top: 20px; }
.info-item {
  display: flex; justify-content: space-between; padding: 10px 0;
  .label { color: var(--color-text-secondary); }
  .value { color: var(--color-text); }
}

.btn-group { display: flex; gap: 12px; justify-content: center; margin-top: 16px; }

.btn-primary {
  padding: 10px 24px; border-radius: 20px; background: var(--color-primary);
  color: #fff; border: none; font-size: 14px;
  &:hover { background: var(--color-primary-hover); }
}

.btn-outline {
  padding: 10px 24px; border-radius: 20px; background: transparent;
  color: var(--color-primary); border: 1px solid var(--color-primary); font-size: 14px;
}

// 编辑表单
.edit-form { text-align: left; }

.field {
  margin-bottom: 16px;
  label { display: block; font-size: 13px; color: var(--color-text-secondary); margin-bottom: 4px; }
  input, textarea {
    width: 100%; padding: 10px 14px; border: 1px solid var(--color-border);
    border-radius: 8px; font-size: 14px; outline: none;
    background: var(--color-card-bg); color: var(--color-text); box-sizing: border-box;
    &:focus { border-color: var(--color-primary); }
  }
  textarea { resize: vertical; }
}

// 修改密码弹窗
.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.5);
  display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal-content {
  background: var(--color-card-bg); border-radius: 12px; padding: 32px; width: 380px; max-width: 90%;
  h3 { text-align: center; margin-bottom: 20px; color: var(--color-text); }
  form { display: flex; flex-direction: column; gap: 12px; }
  input {
    padding: 10px 14px; border: 1px solid var(--color-border); border-radius: 8px;
    font-size: 14px; outline: none; background: var(--color-card-bg); color: var(--color-text);
    &:focus { border-color: var(--color-primary); }
  }
  .submit-btn { padding: 10px; border-radius: 8px; background: var(--color-primary); color: #fff; font-size: 15px; border: none; }
  .cancel-btn { padding: 10px; border-radius: 8px; background: transparent; color: var(--color-text-secondary); font-size: 15px; border: none; }
}

// 通知
.toast-container {
  position: fixed; top: 20px; right: 20px; z-index: 9999; display: flex; flex-direction: column; gap: 8px;
}
.toast-item {
  padding: 12px 20px; border-radius: 8px; color: #fff; font-size: 14px; box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  &.success { background: var(--color-primary); }
  &.error { background: #e74c3c; }
}
</style>
