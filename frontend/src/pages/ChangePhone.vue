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
import { changeMyPhone, fetchProfile } from '../services/api'

const router = useRouter()
const form = reactive({
  phone: '',
  code: ''
})

const message = ref('')
const sending = ref(false)
const countdown = ref(0)
const sentCode = ref('')
const currentPhone = ref('')
let timerId = null

const txt = {
  title: '\u66f4\u6539\u624b\u673a\u53f7',
  subtitle: '\u8bf7\u8f93\u5165\u65b0\u624b\u673a\u53f7\uff0c\u83b7\u53d6\u9a8c\u8bc1\u7801\u540e\u66f4\u6362\u3002',
  phonePlaceholder: '\u8bf7\u8f93\u5165\u65b0\u624b\u673a\u53f7',
  codePlaceholder: '\u8f93\u5165\u9a8c\u8bc1\u7801',
  sendCode: '\u53d1\u9001\u9a8c\u8bc1\u7801',
  submit: '\u786e\u8ba4\u66f4\u6362',
  backProfile: '\u8fd4\u56de\u4e2a\u4eba\u4e2d\u5fc3'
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
  const phone = String(form.phone || '').trim()
  if (!/^1\d{10}$/.test(phone)) {
    message.value = '\u624b\u673a\u53f7\u683c\u5f0f\u4e0d\u6b63\u786e\u3002'
    return
  }
  if (currentPhone.value && phone === currentPhone.value) {
    message.value = '\u65b0\u624b\u673a\u53f7\u4e0d\u80fd\u4e0e\u5f53\u524d\u624b\u673a\u53f7\u76f8\u540c\u3002'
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
  const phone = String(form.phone || '').trim()
  if (!/^1\d{10}$/.test(phone)) {
    message.value = '\u624b\u673a\u53f7\u683c\u5f0f\u4e0d\u6b63\u786e\u3002'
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
  try {
    await changeMyPhone({
      phone,
      code: form.code
    })
    message.value = '\u624b\u673a\u53f7\u5df2\u66f4\u65b0\u3002'
    setTimeout(() => router.push('/profile'), 500)
  } catch (error) {
    message.value = error?.response?.data?.message || '\u66f4\u6362\u5931\u8d25\uff0c\u8bf7\u7a0d\u540e\u91cd\u8bd5\u3002'
  }
}

const loadProfile = async () => {
  try {
    const { data } = await fetchProfile()
    const profile = data.data || {}
    currentPhone.value = profile.phone || ''
  } catch {
    // no-op
  }
}

onMounted(loadProfile)
onBeforeUnmount(() => {
  if (timerId) clearInterval(timerId)
})
</script>
