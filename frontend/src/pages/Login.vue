<template>
  <section class="section auth-section login-section" :style="loginBgStyle">
    <h2 class="section-title">欢迎回来</h2>
    <p class="section-subtitle">输入账号密码后进入点餐系统。</p>
    <div class="panel auth-panel login-panel" style="max-width: 640px;">
      <input v-model.trim="form.username" class="input" placeholder="用户名 / 手机号" />
      <input v-model="form.password" class="input" type="password" placeholder="密码" />
      <div class="login-meta-row">
        <label class="card-meta">
          <input type="checkbox" v-model="form.remember" />
          记住我
        </label>
        <RouterLink class="card-meta" to="/forgot">忘记密码？</RouterLink>
      </div>
      <div class="hero-actions">
        <button class="button primary" @click="submit">登录</button>
        <RouterLink class="button ghost" to="/register">去注册</RouterLink>
      </div>
      <p class="card-meta" v-if="message">{{ message }}</p>
    </div>
  </section>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { login, resolveAssetUrl } from '../services/api'

const router = useRouter()
const form = reactive({
  username: '',
  password: '',
  remember: true
})
const message = ref('')
const loginBgStyle = computed(() => ({
  backgroundImage: `linear-gradient(180deg, rgba(2, 6, 23, 0.55), rgba(2, 6, 23, 0.35)), url("${resolveAssetUrl('/uploads/background2.jpg')}")`,
  backgroundPosition: 'center',
  backgroundSize: 'cover',
  backgroundRepeat: 'no-repeat'
}))

const submit = async () => {
  message.value = ''
  if (!form.username || !form.password) {
    message.value = '请输入用户名和密码。'
    return
  }
  try {
    const { data } = await login(form)
    const payload = data.data || {}
    localStorage.setItem('token', payload.token)
    localStorage.setItem('nickname', payload.nickname || payload.username || form.username)
    localStorage.setItem('username', payload.username || form.username)
    localStorage.setItem('avatarUrl', resolveAssetUrl(payload.avatarUrl || ''))
    localStorage.setItem('userId', payload.userId || '')
    localStorage.setItem('role', payload.role || '')
    if (payload.storeId) {
      localStorage.setItem('currentStoreId', String(payload.storeId))
    }
    window.dispatchEvent(new Event('auth-changed'))
    router.push('/')
  } catch (error) {
    message.value = error?.response?.data?.message || '登录失败，请检查账号或密码。'
  }
}
</script>
