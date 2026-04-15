<template>
  <section class="section auth-section">
    <h2 class="section-title">创建账号</h2>
    <p class="section-subtitle">注册后可收藏菜品并查看订单进度。</p>
    <div class="panel auth-panel" style="max-width: 460px;">
      <div style="display: flex; align-items: center; gap: 14px; margin-bottom: 12px;">
        <div style="width: 64px; height: 64px; border-radius: 50%; overflow: hidden; border: 2px solid #efd8c7;">
          <img v-if="avatarPreview" :src="avatarPreview" alt="avatar" style="width: 100%; height: 100%; object-fit: cover;" />
          <div v-else style="width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; background: #f7efe6; color: #8b6d5b;">
            头像
          </div>
        </div>
        <label class="button ghost" style="cursor: pointer;">
          上传头像
          <input type="file" accept="image/*" style="display: none;" @change="onAvatarChange" />
        </label>
      </div>
      <input v-model.trim="form.username" class="input" placeholder="用户名" />
      <input v-model="form.password" class="input" type="password" placeholder="密码（至少8位，包含字母和数字）" />
      <input v-model="form.confirm" class="input" type="password" placeholder="确认密码" />
      <input v-model.trim="form.phone" class="input" placeholder="手机号（可选）" />
      <input v-model.trim="form.email" class="input" placeholder="邮箱（可选）" />
      <div class="hero-actions">
        <button class="button primary" @click="submit">注册</button>
        <RouterLink class="button ghost" to="/login">去登录</RouterLink>
      </div>
      <p class="card-meta" v-if="message">{{ message }}</p>
    </div>
    <div class="page-back-float">
      <button class="button ghost page-back-btn" @click="goBack">返回上一页</button>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { register, resolveAssetUrl } from '../services/api'

const router = useRouter()
const form = reactive({
  username: '',
  password: '',
  confirm: '',
  phone: '',
  email: ''
})
const message = ref('')
const avatarFile = ref(null)
const avatarPreview = ref('')

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
    return
  }
  router.push('/')
}

const onAvatarChange = (event) => {
  const file = event.target.files[0]
  if (!file) return
  avatarFile.value = file
  const reader = new FileReader()
  reader.onload = (e) => {
    avatarPreview.value = e.target.result
  }
  reader.readAsDataURL(file)
}

const submit = async () => {
  message.value = ''
  if (!form.username) {
    message.value = '请输入用户名。'
    return
  }
  if (!form.password) {
    message.value = '请输入密码。'
    return
  }
  if (!form.confirm) {
    message.value = '请确认密码。'
    return
  }
  if (!avatarFile.value) {
    message.value = '请上传头像。'
    return
  }
  if (form.password.length < 8) {
    message.value = '密码长度至少8位。'
    return
  }
  const hasLetter = /[A-Za-z]/.test(form.password)
  const hasDigit = /\d/.test(form.password)
  if (!hasLetter || !hasDigit) {
    message.value = '密码必须包含字母和数字。'
    return
  }
  if (form.password !== form.confirm) {
    message.value = '两次输入的密码不一致。'
    return
  }
  try {
    const formData = new FormData()
    formData.append('username', form.username)
    formData.append('password', form.password)
    formData.append('avatar', avatarFile.value)
    const { data } = await register(formData)
    const payload = data.data || {}
    localStorage.setItem('token', payload.token)
    localStorage.setItem('nickname', payload.nickname || payload.username || form.username)
    localStorage.setItem('username', payload.username || form.username)
    localStorage.setItem('avatarUrl', resolveAssetUrl(payload.avatarUrl || ''))
    localStorage.setItem('userId', payload.userId || '')
    window.dispatchEvent(new Event('auth-changed'))
    router.push('/')
  } catch (error) {
    message.value = error?.response?.data?.message || '注册失败，请检查输入信息。'
  }
}
</script>
