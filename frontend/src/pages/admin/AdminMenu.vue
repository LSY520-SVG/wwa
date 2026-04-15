<template>
  <div>
    <h2 class="section-title">菜单管理</h2>
    <p class="section-subtitle">按门店维护菜品、价格、折扣和库存。</p>

    <div class="toolbar">
      <select class="input" v-model="storeId" @change="search">
        <option value="">请选择门店</option>
        <option v-for="store in stores" :key="store.id" :value="String(store.id)">{{ store.name }}</option>
      </select>
      <input class="input" v-model="keyword" placeholder="搜索菜品名称..." @keyup.enter="search" />
      <select class="input" v-model="categoryFilter" @change="search">
        <option value="">全部分类</option>
        <option v-for="category in categories" :key="category.id" :value="category.id">{{ category.name }}</option>
      </select>
      <button class="button primary sm" @click="search">搜索</button>
      <button class="button success sm" :disabled="!storeId" @click="openCreate">新增菜品</button>
    </div>

    <div class="panel">
      <table class="table">
        <thead>
          <tr>
            <th>名称</th>
            <th>分类</th>
            <th>价格</th>
            <th>折扣</th>
            <th>库存</th>
            <th>销量</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="dish in dishes" :key="dish.id">
            <td>
              <div class="admin-name-cell">
                <img
                  v-if="dish.imageUrl"
                  :src="resolveAssetUrl(dish.imageUrl)"
                  :alt="dish.name"
                  class="admin-table-thumb"
                />
                <div v-else class="admin-table-thumb admin-table-thumb-empty">菜品</div>
                <span>{{ dish.name }}</span>
              </div>
            </td>
            <td>{{ dish.categoryName || '-' }}</td>
            <td>¥ {{ Number(dish.price || 0).toFixed(2) }}</td>
            <td>{{ formatDiscount(dish.discount) }}</td>
            <td>{{ dish.stock }}</td>
            <td>{{ dish.soldCount || 0 }}</td>
            <td>
              <span class="status-tag" :class="dish.status === 'ON_SALE' ? 'status-on' : 'status-off'">
                {{ dish.status === 'ON_SALE' ? '在售' : '下架' }}
              </span>
            </td>
            <td>
              <div class="action-btns">
                <button class="button sm ghost" @click="openEdit(dish)">编辑</button>
                <button class="button sm danger" @click="handleDelete(dish)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <div class="pagination">
        <button class="button sm ghost" :disabled="page <= 1" @click="page--; loadDishes()">上一页</button>
        <span class="card-meta">第 {{ page }} / {{ totalPages }} 页</span>
        <button class="button sm ghost" :disabled="page >= totalPages" @click="page++; loadDishes()">下一页</button>
      </div>
    </div>

    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-panel">
        <h3>{{ editing ? '编辑菜品' : '新增菜品' }}</h3>

        <label class="form-label">所属门店</label>
        <select class="input" v-model="form.storeId">
          <option value="">请选择门店</option>
          <option v-for="store in stores" :key="store.id" :value="String(store.id)">{{ store.name }}</option>
        </select>

        <label class="form-label">菜品名称</label>
        <input class="input" v-model.trim="form.name" placeholder="请输入菜品名称" />

        <div class="form-row" style="margin-bottom: 14px;">
          <div>
            <label class="form-label">分类</label>
            <select class="input" v-model="form.categoryId">
              <option value="">请选择分类</option>
              <option v-for="category in categories" :key="category.id" :value="category.id">{{ category.name }}</option>
            </select>
          </div>
          <div>
            <label class="form-label">价格</label>
            <input class="input" v-model="form.price" type="number" step="0.01" placeholder="如 28.00" />
          </div>
        </div>

        <div class="form-row" style="margin-bottom: 14px;">
          <div>
            <label class="form-label">库存</label>
            <input class="input" v-model="form.stock" type="number" placeholder="库存数量" />
          </div>
          <div>
            <label class="form-label">口味</label>
            <input class="input" v-model.trim="form.flavor" placeholder="如：微辣、鲜香" />
          </div>
        </div>

        <div class="form-row" style="margin-bottom: 14px;">
          <div>
            <label class="form-label">折扣</label>
            <input class="input" v-model="form.discount" type="number" min="0.1" max="1" step="0.05" placeholder="1 表示不打折" />
          </div>
          <div>
            <label class="form-label">状态</label>
            <select class="input" v-model="form.status">
              <option value="ON_SALE">在售</option>
              <option value="OFF_SALE">下架</option>
            </select>
          </div>
        </div>

        <label class="form-label">图片 URL</label>
        <input class="input" v-model.trim="form.imageUrl" placeholder="请输入图片地址" />

        <label class="form-label">描述</label>
        <textarea class="input textarea" v-model.trim="form.description" placeholder="请输入菜品描述"></textarea>

        <div class="form-row" style="margin-bottom: 14px;">
          <div>
            <label class="form-label">推荐位</label>
            <select class="input" v-model="form.recommendFlag">
              <option :value="1">是</option>
              <option :value="0">否</option>
            </select>
          </div>
        </div>

        <div class="hero-actions">
          <button class="button primary" @click="handleSave">保存</button>
          <button class="button ghost" @click="showModal = false">取消</button>
        </div>
        <p v-if="modalMsg" class="card-meta" style="margin-top: 8px;">{{ modalMsg }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  adminCategories,
  adminCreateDish,
  adminDeleteDish,
  adminDishes,
  adminStores,
  adminUpdateDish,
  resolveAssetUrl
} from '../../services/api'

const dishes = ref([])
const stores = ref([])
const categories = ref([])
const storeId = ref(localStorage.getItem('currentStoreId') || '1001')
const keyword = ref('')
const categoryFilter = ref('')
const page = ref(1)
const size = 10
const total = ref(0)
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / size)))

const showModal = ref(false)
const editing = ref(false)
const editId = ref(null)
const modalMsg = ref('')

const emptyForm = () => ({
  storeId: storeId.value || '',
  name: '',
  categoryId: '',
  price: '',
  stock: 100,
  flavor: '',
  discount: 1,
  imageUrl: '',
  description: '',
  recommendFlag: 0,
  status: 'ON_SALE'
})

const form = ref(emptyForm())

const formatDiscount = (discount) => {
  const value = Number(discount ?? 1)
  if (value >= 1) return '无'
  return `${(value * 10).toFixed(1)} 折`
}

const loadStores = async () => {
  try {
    const { data } = await adminStores()
    stores.value = data.data?.records || data.data || []
  } catch {
    stores.value = []
  }
}

const loadCategories = async () => {
  try {
    const { data } = await adminCategories()
    categories.value = data.data || []
  } catch {
    categories.value = []
  }
}

const loadDishes = async () => {
  try {
    const params = { page: page.value, size, storeId: Number(storeId.value) }
    if (keyword.value) params.keyword = keyword.value
    if (categoryFilter.value) params.categoryId = categoryFilter.value
    const { data } = await adminDishes(params)
    dishes.value = data.data?.records || []
    total.value = data.data?.total || 0
  } catch {
    dishes.value = []
    total.value = 0
  }
}

const search = () => {
  page.value = 1
  loadDishes()
}

const openCreate = () => {
  editing.value = false
  editId.value = null
  form.value = emptyForm()
  modalMsg.value = ''
  showModal.value = true
}

const openEdit = (dish) => {
  editing.value = true
  editId.value = dish.id
  form.value = {
    storeId: String(dish.storeId || storeId.value || ''),
    name: dish.name,
    categoryId: dish.categoryId || '',
    price: dish.price,
    stock: dish.stock,
    flavor: dish.flavor || '',
    discount: dish.discount ?? 1,
    imageUrl: dish.imageUrl || '',
    description: dish.description || '',
    recommendFlag: dish.recommendFlag ?? 0,
    status: dish.status
  }
  modalMsg.value = ''
  showModal.value = true
}

const handleSave = async () => {
  modalMsg.value = ''
  try {
    const payload = {
      ...form.value,
      storeId: Number(form.value.storeId),
      categoryId: Number(form.value.categoryId),
      price: Number(form.value.price),
      stock: Number(form.value.stock),
      discount: Number(form.value.discount || 1),
      recommendFlag: Number(form.value.recommendFlag || 0)
    }
    if (editing.value) {
      await adminUpdateDish(editId.value, payload)
    } else {
      await adminCreateDish(payload)
    }
    showModal.value = false
    await loadDishes()
  } catch (error) {
    modalMsg.value = error?.response?.data?.message || '保存失败'
  }
}

const handleDelete = async (dish) => {
  if (!confirm(`确定删除菜品“${dish.name}”吗？`)) return
  try {
    await adminDeleteDish(dish.id)
    await loadDishes()
  } catch (error) {
    alert(error?.response?.data?.message || '删除失败')
  }
}

onMounted(async () => {
  await Promise.all([loadStores(), loadCategories()])
  await loadDishes()
})
</script>
