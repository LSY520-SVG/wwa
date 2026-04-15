<template>
  <div>
    <h2 class="section-title">内容管理</h2>
    <p class="section-subtitle">管理轮播图、公告和推广内容。</p>

    <div class="toolbar">
      <button class="button success sm" @click="openCreate">新增内容</button>
    </div>

    <div class="panel">
      <table class="table">
        <thead>
          <tr>
            <th>标题</th>
            <th>类型</th>
            <th>排序</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in content" :key="item.id">
            <td>{{ item.title }}</td>
            <td>{{ typeMap[item.type] || item.type }}</td>
            <td>{{ item.sortOrder ?? 0 }}</td>
            <td>
              <span class="status-tag" :class="item.status === 'ACTIVE' ? 'status-on' : 'status-off'">
                {{ item.status === 'ACTIVE' ? '启用' : '禁用' }}
              </span>
            </td>
            <td>
              <div class="action-btns">
                <button class="button sm ghost" @click="openEdit(item)">编辑</button>
                <button class="button sm danger" @click="handleDelete(item)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <div class="pagination">
        <button class="button sm ghost" :disabled="page <= 1" @click="page--;loadContent()">上一页</button>
        <span class="card-meta">第 {{ page }} / {{ totalPages }} 页</span>
        <button class="button sm ghost" :disabled="page >= totalPages" @click="page++;loadContent()">下一页</button>
      </div>
    </div>

    <!-- 新增/编辑模态框 -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-panel">
        <h3>{{ editing ? '编辑内容' : '新增内容' }}</h3>

        <label class="form-label">类型</label>
        <select class="input" v-model="form.type">
          <option value="BANNER">轮播图</option>
          <option value="ANNOUNCEMENT">公告</option>
          <option value="PROMOTION">推广</option>
        </select>

        <label class="form-label">标题</label>
        <input class="input" v-model="form.title" placeholder="标题" />

        <label class="form-label">图片URL</label>
        <input class="input" v-model="form.imageUrl" placeholder="图片地址" />

        <label class="form-label">正文</label>
        <textarea class="input" v-model="form.content" placeholder="内容正文"></textarea>

        <div class="form-row" style="margin-bottom:14px;">
          <div>
            <label class="form-label">排序</label>
            <input class="input" v-model="form.sortOrder" type="number" placeholder="排序权重" />
          </div>
          <div>
            <label class="form-label">状态</label>
            <select class="input" v-model="form.status">
              <option value="ACTIVE">启用</option>
              <option value="INACTIVE">禁用</option>
            </select>
          </div>
        </div>

        <div class="form-row" style="margin-bottom:14px;">
          <div>
            <label class="form-label">开始时间</label>
            <input class="input" v-model="form.startTime" type="datetime-local" />
          </div>
          <div>
            <label class="form-label">结束时间</label>
            <input class="input" v-model="form.endTime" type="datetime-local" />
          </div>
        </div>

        <div class="hero-actions">
          <button class="button primary" @click="handleSave">保存</button>
          <button class="button ghost" @click="showModal = false">取消</button>
        </div>
        <p v-if="modalMsg" class="card-meta" style="margin-top:8px;">{{ modalMsg }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue'
import { adminContent, adminCreateContent, adminUpdateContent, adminDeleteContent } from '../../services/api'

const content = ref([])
const page = ref(1)
const size = 10
const total = ref(0)
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / size)))

const showModal = ref(false)
const editing = ref(false)
const editId = ref(null)
const modalMsg = ref('')

const typeMap = { BANNER: '轮播图', ANNOUNCEMENT: '公告', PROMOTION: '推广' }

const emptyForm = () => ({ type: 'BANNER', title: '', imageUrl: '', content: '', sortOrder: 0, status: 'ACTIVE', startTime: '', endTime: '' })
const form = ref(emptyForm())

const loadContent = async () => {
  try {
    const { data } = await adminContent({ page: page.value, size })
    content.value = data.data?.records || []
    total.value = data.data?.total || 0
  } catch {
    content.value = []
  }
}

const openCreate = () => {
  editing.value = false
  editId.value = null
  form.value = emptyForm()
  modalMsg.value = ''
  showModal.value = true
}

const openEdit = (item) => {
  editing.value = true
  editId.value = item.id
  form.value = {
    type: item.type || 'BANNER',
    title: item.title || '',
    imageUrl: item.imageUrl || '',
    content: item.content || '',
    sortOrder: item.sortOrder ?? 0,
    status: item.status || 'ACTIVE',
    startTime: item.startTime ? item.startTime.slice(0, 16) : '',
    endTime: item.endTime ? item.endTime.slice(0, 16) : ''
  }
  modalMsg.value = ''
  showModal.value = true
}

const handleSave = async () => {
  modalMsg.value = ''
  try {
    if (editing.value) {
      await adminUpdateContent(editId.value, form.value)
    } else {
      await adminCreateContent(form.value)
    }
    showModal.value = false
    loadContent()
  } catch (e) {
    modalMsg.value = e.response?.data?.message || '保存失败'
  }
}

const handleDelete = async (item) => {
  if (!confirm(`确定删除"${item.title}"吗？`)) return
  try {
    await adminDeleteContent(item.id)
    loadContent()
  } catch {
    alert('删除失败')
  }
}

onMounted(loadContent)
</script>
