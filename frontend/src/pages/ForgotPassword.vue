<template>
  <section class="section auth-section">
    <h2 class="section-title">{{ txt.title }}</h2>
    <p class="section-subtitle">{{ txt.subtitle }}</p>
    <div class="panel auth-panel" style="max-width: 520px;">
      <input v-model.trim="form.username" class="input" :placeholder="txt.usernamePlaceholder" />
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
        <RouterLink class="button ghost" to="/login">{{ txt.backLogin }}</RouterLink>
      </div>
      <p class="card-meta" v-if="message">{{ message }}</p>
    </div>
  </section>
</template>

<script setup>
import { onBeforeUnmount, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { forgotPassword, forgotPasswordCheck } from '../services/api'

const txt = {
  title: '\u627e\u56de\u5bc6\u7801',
  subtitle: '\u8f93\u5165\u7528\u6237\u540d\u548c\u624b\u673a\u53f7\u83b7\u53d6\u9a8c\u8bc1\u7801\u540e\u91cd\u7f6e\u5bc6\u7801\u3002',
  usernamePlaceholder: '\u7528\u6237\u540d',
  phonePlaceholder: '\u8bf7\u8f93\u5165\u5b8c\u6574\u624b\u673a\u53f7',
  codePlaceholder: '\u8f93\u5165\u9a8c\u8bc1\u7801',
  sendCode: '\u53d1\u9001\u9a8c\u8bc1\u7801',
  newPassword: '\u65b0\u5bc6\u7801\uff08\u81f3\u5c11\u0038\u4f4d\uff0c\u5305\u542b\u5b57\u6bcd\u548c\u6570\u5b57\uff09',
  confirmPassword: '\u786e\u8ba4\u65b0\u5bc6\u7801',
  submit: '\u91cd\u7f6e\u5bc6\u7801',
  backLogin: '\u8fd4\u56de\u767b\u5f55',
  tipUsername: '\u8bf7\u8f93\u5165\u7528\u6237\u540d\u3002',
  tipPhone: '\u624b\u673a\u53f7\u683c\u5f0f\u4e0d\u6b63\u786e\u3002',
  tipCheckFail: '\u624b\u673a\u53f7\u6216\u7528\u6237\u540d\u6821\u9a8c\u5931\u8d25\u3002',
  tipCodeRequired: '\u8bf7\u8f93\u5165\u9a8c\u8bc1\u7801\u3002',
  tipCodeMismatch: '\u9a8c\u8bc1\u7801\u4e0d\u6b63\u786e\u3002',
  tipPasswordShort: '\u8bf7\u8bbe\u7f6e\u81f3\u5c11\u0038\u4f4d\u7684\u5bc6\u7801\u3002',
  tipPasswordMismatch: '\u4e24\u6b21\u8f93\u5165\u7684\u5bc6\u7801\u4e0d\u4e00\u81f4\u3002',
  tipSent: '\u9a8c\u8bc1\u7801\u5df2\u53d1\u9001\uff1a',
  tipMock: '\uff08\u6a21\u62df\uff09',
  tipSuccess: '\u91cd\u7f6e\u6210\u529f\uff0c\u8bf7\u4f7f\u7528\u65b0\u5bc6\u7801\u767b\u5f55\u3002',
  tipFail: '\u91cd\u7f6e\u5931\u8d25\uff0c\u8bf7\u7a0d\u540e\u91cd\u8bd5\u3002'
}

const form = reactive({
  username: '',
  phone: '',
  code: '',
  newPassword: '',
  confirm: ''
})
const message = ref('')
const sending = ref(false)
const countdown = ref(0)
const sentCode = ref('')
let timerId = null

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

const sendCode = async () => {
  message.value = ''
  if (!form.username) {
    message.value = txt.tipUsername
    return
  }
  const phone = String(form.phone || '').trim()
  if (!/^1\d{10}$/.test(phone)) {
    message.value = txt.tipPhone
    return
  }
  try {
    await forgotPasswordCheck({ username: form.username, phone })
    sending.value = true
    sentCode.value = String(Math.floor(100000 + Math.random() * 900000))
    startCountdown()
    message.value = `${txt.tipSent}${sentCode.value}${txt.tipMock}`
  } catch (error) {
    message.value = error?.response?.data?.message || txt.tipCheckFail
  } finally {
    sending.value = false
  }
}

const submit = async () => {
  message.value = ''
  if (!form.username) {
    message.value = txt.tipUsername
    return
  }
  if (!/^1\d{10}$/.test(String(form.phone || '').trim())) {
    message.value = txt.tipPhone
    return
  }
  if (!form.code) {
    message.value = txt.tipCodeRequired
    return
  }
  if (form.code !== sentCode.value) {
    message.value = txt.tipCodeMismatch
    return
  }
  if (!form.newPassword || form.newPassword.length < 8) {
    message.value = txt.tipPasswordShort
    return
  }
  if (form.newPassword !== form.confirm) {
    message.value = txt.tipPasswordMismatch
    return
  }
  try {
    await forgotPassword({
      username: form.username,
      phone: form.phone,
      code: form.code,
      newPassword: form.newPassword
    })
    message.value = txt.tipSuccess
    form.username = ''
    form.phone = ''
    form.code = ''
    form.newPassword = ''
    form.confirm = ''
  } catch (error) {
    message.value = error?.response?.data?.message || txt.tipFail
  }
}

onBeforeUnmount(() => {
  if (timerId) clearInterval(timerId)
})
</script>
