<template>
  <section class="section">
    <div class="section-head">
      <div>
        <h2 class="section-title">个人中心</h2>
        <p class="section-subtitle">维护头像与联系方式。</p>
      </div>
    </div>

    <div class="profile-shell">
      <aside class="panel profile-side-card">
        <div class="profile-side-glow"></div>

        <div class="profile-avatar-card">
          <div class="profile-avatar">
            <img v-if="form.avatarUrl" :src="form.avatarUrl" alt="avatar" />
            <div v-else class="profile-avatar-empty">{{ avatarFallback }}</div>
          </div>

          <div class="profile-user-block">
            <h3>{{ displayName }}</h3>
            <p>@{{ form.username || 'guest' }}</p>
          </div>

          <div class="profile-tag-row">
            <span class="profile-chip strong">{{ roleLabel }}</span>
            <span class="profile-chip" :class="{ muted: form.status !== 'ACTIVE' }">{{ statusLabel }}</span>
          </div>
        </div>

        <label class="button primary profile-upload-btn">
          上传新头像
          <input type="file" accept="image/*" style="display: none" @change="onAvatarChange" />
        </label>

        <div class="profile-quick-grid">
          <div class="profile-quick-item">
            <span>用户名</span>
            <strong>{{ displayName }}</strong>
          </div>
          <div class="profile-quick-item">
            <span>手机号</span>
            <strong>{{ maskedPhone }}</strong>
          </div>
          <div class="profile-quick-item">
            <span>邮箱</span>
            <strong>{{ form.email || '未填写' }}</strong>
          </div>
        </div>

        <p
          v-if="message"
          class="profile-message"
          :class="{ error: messageType === 'error', success: messageType === 'success' }"
        >
          {{ message }}
        </p>
      </aside>

      <div class="profile-main">
        <div class="panel profile-panel">
          <div class="profile-panel-head">
            <div>
              <h3>账户信息</h3>
              <p>账号基础信息展示。</p>
            </div>
            <span class="profile-chip">已同步登录信息</span>
          </div>

          <div class="profile-info-grid">
            <div class="profile-info-item">
              <span>用户名</span>
              <strong>{{ form.username || '未登录' }}</strong>
            </div>
            <div class="profile-info-item">
              <span>角色</span>
              <strong>{{ roleLabel }}</strong>
            </div>
            <div class="profile-info-item">
              <span>账号状态</span>
              <strong>{{ statusLabel }}</strong>
            </div>
            <div class="profile-info-item">
              <span>资料完整度</span>
              <strong>{{ profileCompletion }}</strong>
            </div>
          </div>
        </div>

        <div class="panel profile-panel">
          <div class="profile-panel-head">
            <div>
              <h3>资料维护</h3>
              <p>保存后会同步更新展示信息。</p>
            </div>
          </div>

          <div class="profile-form-grid">
            <div>
              <label class="form-label">用户名</label>
              <input v-model.trim="form.username" class="input" placeholder="请输入用户名" />
            </div>
            <div>
              <label class="form-label">手机号</label>
              <div style="display: flex; gap: 10px; align-items: center;">
                <input :value="maskedPhone" class="input" placeholder="手机号" readonly style="flex: 1;" />
                <button class="button sm ghost" @click="goChangePhone">更改手机号</button>
              </div>
            </div>
            <div>
              <label class="form-label">邮箱</label>
              <input v-model.trim="form.email" class="input" placeholder="请输入邮箱" />
            </div>
          </div>

          <div class="profile-save-bar">
            <p>建议保持手机号可用，便于后续订单联系。</p>
            <div style="display: flex; gap: 10px; align-items: center;">
              <button class="button ghost" @click="goChangePassword">修改密码</button>
              <button class="button primary" @click="save">保存更改</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { fetchProfile, updateProfile, uploadAvatar, resolveAssetUrl } from '../services/api'

const form = reactive({
  username: '',
  role: '',
  status: '',
  avatarUrl: '',
  phone: '',
  email: ''
})

const message = ref('')
const messageType = ref('success')
const router = useRouter()

const roleMap = {
  ADMIN: '\u7ba1\u7406\u5458',
  STORE_ADMIN: '\u95e8\u5e97\u7ba1\u7406\u5458',
  CUSTOMER: '\u666e\u901a\u7528\u6237'
}

const statusMap = {
  ACTIVE: '正常',
  DISABLED: '已停用'
}

const displayName = computed(() => form.username || '未设置用户名')
const roleLabel = computed(() => roleMap[form.role] || '普通用户')
const statusLabel = computed(() => statusMap[form.status] || '待确认')
const avatarFallback = computed(() => (displayName.value || '用').slice(0, 1))
const maskedPhone = computed(() => {
  const phone = String(form.phone || '').trim()
  if (!phone) return '未填写'
  if (phone.length <= 7) return phone
  return `${phone.slice(0, 3)}***${phone.slice(-4)}`
})

const profileCompletion = computed(() => {
  const fields = [displayName.value, form.phone, form.email]
  const filled = fields.filter((item) => item && String(item).trim()).length
  return `${Math.round((filled / fields.length) * 100)}%`
})

const syncProfile = (profile = {}) => {
  Object.assign(form, profile)
  form.avatarUrl = resolveAssetUrl(profile.avatarUrl || '')
  localStorage.setItem('nickname', form.username || '用户')
  localStorage.setItem('username', form.username || '')
  localStorage.setItem('avatarUrl', form.avatarUrl || '')
  window.dispatchEvent(new Event('auth-changed'))
}

const setMessage = (text, type = 'success') => {
  message.value = text
  messageType.value = type
}

const onAvatarChange = async (event) => {
  const file = event.target.files?.[0]
  if (!file) return
  const formData = new FormData()
  formData.append('avatar', file)

  try {
    const { data } = await uploadAvatar(formData)
    syncProfile(data.data || {})
    setMessage('头像已更新。')
  } catch (error) {
    setMessage(error?.response?.data?.message || '头像上传失败，请重试。', 'error')
  } finally {
    event.target.value = ''
  }
}

const loadProfile = async () => {
  try {
    const { data } = await fetchProfile()
    const profile = data.data || {}
    syncProfile(profile)
  } catch (error) {
    setMessage('请先登录后查看个人信息。', 'error')
  }
}

const save = async () => {
  try {
    const payload = {
      username: form.username || '',
      email: form.email || ''
    }
    const { data } = await updateProfile(payload)
    syncProfile(data.data || { ...form, ...payload })
    setMessage('资料已保存。')
  } catch (error) {
    setMessage(error?.response?.data?.message || '保存失败，请稍后重试。', 'error')
  }
}

onMounted(loadProfile)

const goChangePassword = () => {
  router.push('/change-password')
}

const goChangePhone = () => {
  router.push('/change-phone')
}
</script>
