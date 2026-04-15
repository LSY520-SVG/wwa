<template>
  <section class="section auth-section">
    <h2 class="section-title">{{ txt.title }}</h2>
    <p class="section-subtitle">{{ txt.subtitle }}</p>
    <div class="panel auth-panel" style="max-width: 520px;">
      <input v-model.trim="form.phone" class="input" :placeholder="txt.phonePlaceholder" />
      <div style="display: flex; gap: 10px; align-items: center;">
        <input v-model.trim="form.code" class="input" :placeholder="txt.codePlaceholder" style="flex: 1;" />
        <button class="button ghost" :disabled="sending || countdown > 0" @click="sendCode">
          {{ countdown > 0 ? `${countdown}s` : txt.sendCode }}
        </button>
      </div>
      <input v-model="form.newPassword" class="input" type="password" :placeholder="txt.newPassword" />
      <input v-model="form.confirm" class="input" type="password" :placeholder="txt.confirmPassword" />
      <div class="hero-actions">
        <button class="button primary" @click="submit">{{ txt.submit }}</button>
        <RouterLink class="button ghost" to="/profile">{{ txt.backProfile }}</RouterLink>
      </div>
      <p class="card-meta" v-if="message">{{ message }}</p>
    </div>
  </section>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { changeMyPassword, fetchProfile } from '../services/api'

const router = useRouter()
const form = reactive({
  phone: '',
  code: '',
  newPassword: '',
  confirm: ''
})

const message = ref('')
const sending = ref(false)
const countdown = ref(0)
const sentCode = ref('')
const currentPhone = ref('')
let timerId = null

const txt = {
  title: '\u4fee\u6539\u5bc6\u7801',
  subtitle: '\u8bf7\u8f93\u5165\u624b\u673a\u53f7\uff0c\u83b7\u53d6\u9a8c\u8bc1\u7801\u540e\u4fee\u6539\u5bc6\u7801\u3002',
  phonePlaceholder: '\u8bf7\u8f93\u5165\u5b8c\u6574\u624b\u673a\u53f7',
  codePlaceholder: '\u8f93\u5165\u9a8c\u8bc1\u7801',
  sendCode: '\u53d1\u9001\u9a8c\u8bc1\u7801',
  newPassword: '\u65b0\u5bc6\u7801\uff08\u81f3\u5c118\u4f4d\uff0c\u5305\u542b\u5b57\u6bcd\u548c\u6570\u5b57\uff09',
  confirmPassword: '\u786e\u8ba4\u65b0\u5bc6\u7801',
  submit: '\u786e\u8ba4\u4fee\u6539',
  backProfile: '\u8fd4\u56de\u4e2a\u4eba\u4e2d\u5fc3',
  back: '\u8fd4\u56de\u4e0a\u4e00\u9875'
}

const startCountdown = () => {
  countdown.value = 60
  if (timerId) clearInterval(timerId)
  timerId = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) {
      clearInterval(timerId)
      timerId = null
    }
  }, 1000)
}

const sendCode = () => {
  message.value = ''
  if (!currentPhone.value) {
    message.value = '\u8bf7\u5148\u5728\u4e2a\u4eba\u4e2d\u5fc3\u7ed1\u5b9a\u624b\u673a\u53f7\u3002'
    return
  }
  const phone = String(form.phone || '').trim()
  if (!/^1\d{10}$/.test(phone)) {
    message.value = '\u624b\u673a\u53f7\u683c\u5f0f\u4e0d\u6b63\u786e\u3002'
    return
  }
  if (phone !== currentPhone.value) {
    message.value = '\u624b\u673a\u53f7\u4e0e\u5f53\u524d\u8d26\u53f7\u7ed1\u5b9a\u4e0d\u4e00\u81f4\u3002'
    return
  }
  sending.value = true
  sentCode.value = String(Math.floor(100000 + Math.random() * 900000))
  startCountdown()
  message.value = `\u9a8c\u8bc1\u7801\u5df2\u53d1\u9001\uff1a${sentCode.value}\uff08\u6a21\u62df\uff09`
  sending.value = false
}

const submit = async () => {
  message.value = ''
  if (!currentPhone.value) {
    message.value = '\u8bf7\u5148\u5728\u4e2a\u4eba\u4e2d\u5fc3\u7ed1\u5b9a\u624b\u673a\u53f7\u3002'
    return
  }
  if (!/^1\d{10}$/.test(String(form.phone || '').trim())) {
    message.value = '\u624b\u673a\u53f7\u683c\u5f0f\u4e0d\u6b63\u786e\u3002'
    return
  }
  if (String(form.phone || '').trim() !== currentPhone.value) {
    message.value = '\u624b\u673a\u53f7\u4e0e\u5f53\u524d\u8d26\u53f7\u7ed1\u5b9a\u4e0d\u4e00\u81f4\u3002'
    return
  }
  if (!form.code) {
    message.value = '\u8bf7\u8f93\u5165\u9a8c\u8bc1\u7801\u3002'
    return
  }
  if (form.code !== sentCode.value) {
    message.value = '\u9a8c\u8bc1\u7801\u4e0d\u6b63\u786e\u3002'
    return
  }
  if (!form.newPassword || form.newPassword.length < 8) {
    message.value = '\u8bf7\u8f93\u5165\u4e0d\u5c11\u4e8e8\u4f4d\u7684\u5bc6\u7801\u3002'
    return
  }
  if (form.newPassword !== form.confirm) {
    message.value = '\u4e24\u6b21\u5bc6\u7801\u8f93\u5165\u4e0d\u4e00\u81f4\u3002'
    return
  }
  try {
    await changeMyPassword({
      phone: form.phone,
      code: form.code,
      newPassword: form.newPassword
    })
    message.value = '\u5bc6\u7801\u5df2\u66f4\u65b0\u3002'
    setTimeout(() => router.push('/profile'), 500)
  } catch (error) {
    message.value = error?.response?.data?.message || '\u4fee\u6539\u5931\u8d25\uff0c\u8bf7\u7a0d\u540e\u91cd\u8bd5\u3002'
  }
}

const loadProfile = async () => {
  try {
    const { data } = await fetchProfile()
    const profile = data.data || {}
    if (profile.phone) {
      form.phone = profile.phone
      currentPhone.value = profile.phone
    }
  } catch {
    // no-op
  }
}

onMounted(loadProfile)
onBeforeUnmount(() => {
  if (timerId) clearInterval(timerId)
})
</script>
