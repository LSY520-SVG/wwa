<template>
  <div>
    <h2 class="section-title">{{ txt.title }}</h2>
    <p class="section-subtitle">{{ txt.subtitle }}</p>

    <div v-if="!isAdmin" class="panel" style="padding: 16px;">
      <p class="card-meta">{{ txt.noAccess }}</p>
    </div>

    <div v-else class="panel" style="margin-bottom: 16px;">
      <div class="ops-panel-head" style="margin-bottom: 12px;">
        <h3>{{ txt.createTitle }}</h3>
        <button class="button sm ghost" @click="resetForm">{{ txt.reset }}</button>
      </div>
      <div class="form-grid" style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px;">
        <input v-model.trim="form.username" class="input" :placeholder="txt.username" />
        <input v-model.trim="form.password" class="input" type="password" :placeholder="txt.password" />
        <select v-model="form.storeId" class="input" style="grid-column: 1 / -1;">
          <option value="">{{ txt.selectStore }}</option>
          <option v-for="store in stores" :key="store.id" :value="String(store.id)">
            {{ store.name }}
          </option>
        </select>
      </div>
      <div style="margin-top: 12px; display: flex; gap: 10px; align-items: center;">
        <button class="button primary" @click="createStoreAdmin">{{ txt.create }}</button>
        <span class="card-meta" v-if="message">{{ message }}</span>
      </div>
    </div>

    <div v-if="isAdmin" class="panel">
      <table class="table">
        <thead>
          <tr>
            <th>{{ txt.colUsername }}</th>
            <th>{{ txt.colNickname }}</th>
            <th>{{ txt.colRole }}</th>
            <th>{{ txt.colStore }}</th>
            <th>{{ txt.colStatus }}</th>
            <th>{{ txt.colActions }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.username }}</td>
            <td>{{ user.nickname || '-' }}</td>
            <td>{{ roleMap[user.role] || user.role }}</td>
            <td>{{ storeName(user.storeId) }}</td>
            <td>
              <span class="status-tag" :class="user.status === 'ACTIVE' ? 'status-on' : 'status-off'">
                {{ user.status === 'ACTIVE' ? txt.statusActive : txt.statusInactive }}
              </span>
            </td>
            <td>
              <button
                class="button sm"
                :class="user.status === 'ACTIVE' ? 'danger' : 'success'"
                @click="toggleStatus(user)"
              >
                {{ user.status === 'ACTIVE' ? txt.disable : txt.enable }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>

      <div class="pagination">
        <button class="button sm ghost" :disabled="page <= 1" @click="page--;loadUsers()">{{ txt.prev }}</button>
        <span class="card-meta">{{ txt.pageLabel }} {{ page }} / {{ totalPages }}</span>
        <button class="button sm ghost" :disabled="page >= totalPages" @click="page++;loadUsers()">{{ txt.next }}</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { adminCreateStoreAdmin, adminStores, adminUpdateUserStatus, adminUsers } from '../../services/api'

const txt = {
  title: '\u7528\u6237\u7ba1\u7406',
  subtitle: '\u7ba1\u7406\u5e10\u53f7\u89d2\u8272\uff0c\u4ec5\u7ba1\u7406\u5458\u53ef\u521b\u5efa\u95e8\u5e97\u7ba1\u7406\u5458\u3002',
  noAccess: '\u5f53\u524d\u8d26\u53f7\u65e0\u6743\u9650\u8bbf\u95ee\u7528\u6237\u7ba1\u7406\u3002',
  createTitle: '\u65b0\u5efa\u95e8\u5e97\u7ba1\u7406\u5458',
  reset: '\u91cd\u7f6e',
  username: '\u7528\u6237\u540d',
  password: '\u767b\u5f55\u5bc6\u7801',
  selectStore: '\u9009\u62e9\u95e8\u5e97',
  create: '\u521b\u5efa\u8d26\u53f7',
  colUsername: '\u7528\u6237\u540d',
  colNickname: '\u6635\u79f0',
  colRole: '\u89d2\u8272',
  colStore: '\u6240\u5c5e\u95e8\u5e97',
  colStatus: '\u72b6\u6001',
  colActions: '\u64cd\u4f5c',
  statusActive: '\u6b63\u5e38',
  statusInactive: '\u7981\u7528',
  disable: '\u7981\u7528',
  enable: '\u542f\u7528',
  prev: '\u4e0a\u4e00\u9875',
  next: '\u4e0b\u4e00\u9875',
  pageLabel: '\u7b2c'
}

const isAdmin = computed(() => localStorage.getItem('role') === 'ADMIN')
const users = ref([])
const stores = ref([])
const page = ref(1)
const size = 10
const total = ref(0)
const message = ref('')

const form = reactive({
  username: '',
  password: '',
  storeId: ''
})

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / size)))

const roleMap = {
  CUSTOMER: '\u666e\u901a\u7528\u6237',
  ADMIN: '\u7ba1\u7406\u5458',
  STORE_ADMIN: '\u95e8\u5e97\u7ba1\u7406\u5458'
}

const storeName = (id) => {
  if (!id) return '-'
  const store = stores.value.find((item) => String(item.id) === String(id))
  return store ? store.name : `#${id}`
}

const loadStores = async () => {
  if (!isAdmin.value) return
  try {
    const { data } = await adminStores({ page: 1, size: 200 })
    stores.value = data.data?.records || []
  } catch {
    stores.value = []
  }
}

const loadUsers = async () => {
  if (!isAdmin.value) return
  try {
    const { data } = await adminUsers({ page: page.value, size })
    users.value = data.data?.records || []
    total.value = data.data?.total || 0
  } catch {
    users.value = []
    total.value = 0
  }
}

const resetForm = () => {
  form.username = ''
  form.password = ''
  form.storeId = ''
  message.value = ''
}

const createStoreAdmin = async () => {
  message.value = ''
  if (!form.username || !form.password || !form.storeId) {
    message.value = '\u8bf7\u586b\u5199\u7528\u6237\u540d\u3001\u5bc6\u7801\u5e76\u9009\u62e9\u95e8\u5e97\u3002'
    return
  }
  try {
    await adminCreateStoreAdmin({
      username: form.username,
      password: form.password,
      storeId: Number(form.storeId)
    })
    message.value = '\u95e8\u5e97\u7ba1\u7406\u5458\u5df2\u521b\u5efa\u3002'
    resetForm()
    await loadUsers()
  } catch {
    message.value = '\u521b\u5efa\u5931\u8d25\uff0c\u8bf7\u7a0d\u540e\u91cd\u8bd5\u3002'
  }
}

const toggleStatus = async (user) => {
  const newStatus = user.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  const label = newStatus === 'ACTIVE' ? txt.enable : txt.disable
  if (!confirm(`\u786e\u5b9a${label}\u7528\u6237"${user.username}"\u5417\uff1f`)) return
  try {
    await adminUpdateUserStatus(user.id, { status: newStatus })
    user.status = newStatus
  } catch {
    alert('\u64cd\u4f5c\u5931\u8d25')
  }
}

onMounted(async () => {
  await loadStores()
  await loadUsers()
})
</script>
