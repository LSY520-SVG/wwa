<template>
  <div>
    <h2 class="section-title">{{ txt.title }}</h2>
    <p class="section-subtitle">{{ txt.subtitle }}</p>

    <div v-if="!isAdmin" class="panel" style="padding: 16px;">
      <p class="card-meta">{{ txt.noAccess }}</p>
    </div>

    <div v-else class="panel" style="margin-bottom: 16px;">
      <div class="ops-panel-head" style="margin-bottom: 12px;">
        <h3>{{ editing ? txt.editTitle : txt.createTitle }}</h3>
        <button class="button sm ghost" @click="resetForm">{{ txt.reset }}</button>
      </div>
      <div class="form-grid" style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px;">
        <input v-model.trim="form.name" class="input" :placeholder="txt.name" />
        <input v-model.trim="form.phone" class="input" :placeholder="txt.phone" />
        <input v-model.trim="form.address" class="input" :placeholder="txt.address" style="grid-column: 1 / -1;" />
        <input v-model.trim="form.openHours" class="input" :placeholder="txt.openHours" />
        <select v-model="form.status" class="input">
          <option value="ACTIVE">{{ txt.statusActive }}</option>
          <option value="INACTIVE">{{ txt.statusInactive }}</option>
        </select>
      </div>
      <div style="margin-top: 12px; display: flex; gap: 10px; align-items: center;">
        <button class="button primary" @click="save">{{ editing ? txt.update : txt.create }}</button>
        <span class="card-meta" v-if="message">{{ message }}</span>
      </div>
    </div>

    <div v-if="isAdmin" class="panel">
      <table class="table">
        <thead>
          <tr>
            <th>{{ txt.colName }}</th>
            <th>{{ txt.colAddress }}</th>
            <th>{{ txt.colPhone }}</th>
            <th>{{ txt.colHours }}</th>
            <th>{{ txt.colStatus }}</th>
            <th>{{ txt.colActions }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="store in stores" :key="store.id">
            <td>{{ store.name }}</td>
            <td>{{ store.address }}</td>
            <td>{{ store.phone || '-' }}</td>
            <td>{{ store.openHours || '-' }}</td>
            <td>
              <span class="status-tag" :class="store.status === 'ACTIVE' ? 'status-on' : 'status-off'">
                {{ store.status === 'ACTIVE' ? txt.statusActive : txt.statusInactive }}
              </span>
            </td>
            <td>
              <button class="button sm" @click="editStore(store)">{{ txt.edit }}</button>
              <button class="button sm danger" style="margin-left: 8px;" @click="removeStore(store)">{{ txt.delete }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div class="pagination">
        <button class="button sm ghost" :disabled="page <= 1" @click="page--;loadStores()">{{ txt.prev }}</button>
        <span class="card-meta">{{ txt.pageLabel }} {{ page }} / {{ totalPages }}</span>
        <button class="button sm ghost" :disabled="page >= totalPages" @click="page++;loadStores()">{{ txt.next }}</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { adminCreateStore, adminDeleteStore, adminStores, adminUpdateStore } from '../../services/api'

const txt = {
  title: '门店管理',
  subtitle: '管理门店基础信息，仅超级管理员可见。',
  noAccess: '当前账号无门店管理权限。',
  createTitle: '新增门店',
  editTitle: '编辑门店',
  reset: '重置',
  name: '门店名称',
  address: '门店地址',
  phone: '联系电话',
  openHours: '营业时间',
  statusActive: '正常',
  statusInactive: '停用',
  create: '创建门店',
  update: '保存修改',
  colName: '名称',
  colAddress: '地址',
  colPhone: '电话',
  colHours: '营业时间',
  colStatus: '状态',
  colActions: '操作',
  edit: '编辑',
  delete: '删除',
  prev: '上一页',
  next: '下一页',
  pageLabel: '第'
}

const isAdmin = computed(() => localStorage.getItem('role') === 'ADMIN')
const stores = ref([])
const page = ref(1)
const size = 8
const total = ref(0)
const message = ref('')

const form = reactive({
  id: null,
  name: '',
  address: '',
  phone: '',
  openHours: '',
  status: 'ACTIVE'
})

const editing = computed(() => !!form.id)
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / size)))

const loadStores = async () => {
  if (!isAdmin.value) return
  try {
    const { data } = await adminStores({ page: page.value, size })
    stores.value = data.data?.records || []
    total.value = data.data?.total || 0
  } catch {
    stores.value = []
    total.value = 0
  }
}

const resetForm = () => {
  form.id = null
  form.name = ''
  form.address = ''
  form.phone = ''
  form.openHours = ''
  form.status = 'ACTIVE'
  message.value = ''
}

const editStore = (store) => {
  form.id = store.id
  form.name = store.name || ''
  form.address = store.address || ''
  form.phone = store.phone || ''
  form.openHours = store.openHours || ''
  form.status = store.status || 'ACTIVE'
  message.value = ''
}

const save = async () => {
  message.value = ''
  if (!form.name || !form.address) {
    message.value = '请填写门店名称和地址。'
    return
  }
  try {
    if (editing.value) {
      await adminUpdateStore(form.id, {
        name: form.name,
        address: form.address,
        phone: form.phone,
        openHours: form.openHours,
        status: form.status
      })
      message.value = '已保存门店修改。'
    } else {
      await adminCreateStore({
        name: form.name,
        address: form.address,
        phone: form.phone,
        openHours: form.openHours,
        status: form.status
      })
      message.value = '门店已创建。'
    }
    await loadStores()
    resetForm()
  } catch {
    message.value = '操作失败，请稍后重试。'
  }
}

const removeStore = async (store) => {
  if (!confirm(`确定删除门店"${store.name}"吗？`)) return
  try {
    await adminDeleteStore(store.id)
    await loadStores()
  } catch {
    message.value = '删除失败，请稍后重试。'
  }
}

onMounted(loadStores)
</script>
