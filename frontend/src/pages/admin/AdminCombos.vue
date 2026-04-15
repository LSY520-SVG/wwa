<template>
  <div>
    <h2 class="section-title">套餐管理</h2>
    <p class="section-subtitle">按门店维护单人餐、双人餐和多人餐套餐。</p>

    <div class="toolbar">
      <select class="input" v-model="storeId" @change="search">
        <option value="">请选择门店</option>
        <option v-for="store in stores" :key="store.id" :value="String(store.id)">{{ store.name }}</option>
      </select>
      <button class="button success sm" :disabled="!storeId" @click="openCreate">新增套餐</button>
    </div>

    <div class="panel">
      <table class="table">
        <thead>
          <tr>
            <th>套餐名称</th>
            <th>类型</th>
            <th>适用人数</th>
            <th>团购价</th>
            <th>原价</th>
            <th>已售</th>
            <th>库存</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="combo in combos" :key="combo.id">
            <td>
              <div class="admin-name-cell">
                <img
                  v-if="combo.imageUrl"
                  :src="resolveAssetUrl(combo.imageUrl)"
                  :alt="combo.name"
                  class="admin-table-thumb"
                />
                <div v-else class="admin-table-thumb admin-table-thumb-empty">套餐</div>
                <span>{{ combo.name }}</span>
              </div>
            </td>
            <td>{{ combo.comboType }}</td>
            <td>{{ combo.personCount || '-' }}</td>
            <td>¥ {{ Number(combo.price || 0).toFixed(2) }}</td>
            <td>¥ {{ Number(combo.originalPrice || combo.price || 0).toFixed(2) }}</td>
            <td>{{ combo.soldCount || 0 }}</td>
            <td>{{ combo.stock }}</td>
            <td>
              <span class="status-tag" :class="combo.status === 'ON_SALE' ? 'status-on' : 'status-off'">
                {{ combo.status === 'ON_SALE' ? '在售' : '下架' }}
              </span>
            </td>
            <td>
              <div class="action-btns">
                <button class="button sm ghost" @click="openEdit(combo)">编辑</button>
                <button class="button sm danger" @click="handleDelete(combo)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <div class="pagination">
        <button class="button sm ghost" :disabled="page <= 1" @click="page--; loadCombos()">上一页</button>
        <span class="card-meta">第 {{ page }} / {{ totalPages }} 页</span>
        <button class="button sm ghost" :disabled="page >= totalPages" @click="page++; loadCombos()">下一页</button>
      </div>
    </div>

    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-panel combo-admin-modal">
        <h3>{{ editing ? '编辑套餐' : '新增套餐' }}</h3>

        <label class="form-label">所属门店</label>
        <select v-model="form.storeId" class="input" @change="loadDishOptions">
          <option value="">请选择门店</option>
          <option v-for="store in stores" :key="store.id" :value="String(store.id)">{{ store.name }}</option>
        </select>

        <div class="form-row">
          <div>
            <label class="form-label">套餐名称</label>
            <input v-model.trim="form.name" class="input" placeholder="请输入套餐名称" />
          </div>
          <div>
            <label class="form-label">套餐类型</label>
            <select v-model="form.comboType" class="input">
              <option value="单人餐">单人餐</option>
              <option value="双人餐">双人餐</option>
              <option value="多人餐">多人餐</option>
            </select>
          </div>
        </div>

        <div class="form-row">
          <div>
            <label class="form-label">适用人数</label>
            <input v-model="form.personCount" class="input" type="number" min="1" />
          </div>
          <div>
            <label class="form-label">状态</label>
            <select v-model="form.status" class="input">
              <option value="ON_SALE">在售</option>
              <option value="OFF_SALE">下架</option>
            </select>
          </div>
        </div>

        <div class="form-row">
          <div>
            <label class="form-label">团购价</label>
            <input v-model="form.price" class="input" type="number" min="0" step="0.01" />
          </div>
          <div>
            <label class="form-label">原价</label>
            <input v-model="form.originalPrice" class="input" type="number" min="0" step="0.01" />
          </div>
        </div>

        <div class="form-row">
          <div>
            <label class="form-label">已售数量</label>
            <input v-model="form.soldCount" class="input" type="number" min="0" />
          </div>
          <div>
            <label class="form-label">库存</label>
            <input v-model="form.stock" class="input" type="number" min="0" />
          </div>
        </div>

        <label class="form-label">图片地址</label>
        <input v-model.trim="form.imageUrl" class="input" placeholder="/uploads/combos/combo_xxx.jpg" />

        <label class="form-label">套餐描述</label>
        <textarea v-model.trim="form.description" class="input textarea" rows="4" placeholder="请输入套餐描述"></textarea>

        <div class="combo-item-editor">
          <div class="combo-item-editor-head">
            <div class="form-label" style="margin: 0;">套餐包含菜品</div>
            <button class="button ghost sm" @click="addComboItem">添加菜品</button>
          </div>

          <div v-if="form.items.length" class="combo-item-editor-list">
            <div v-for="(item, index) in form.items" :key="index" class="combo-item-editor-row">
              <select v-model="item.dishId" class="input">
                <option value="">请选择菜品</option>
                <option v-for="dish in dishOptions" :key="dish.id" :value="dish.id">{{ dish.name }}</option>
              </select>
              <input v-model="item.quantity" class="input" type="number" min="1" />
              <button class="button danger sm" @click="removeComboItem(index)">删除</button>
            </div>
          </div>
          <div v-else class="card-meta">暂未添加菜品</div>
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
  adminComboItems,
  adminCombos,
  adminCreateCombo,
  adminDeleteCombo,
  adminDishes,
  adminReplaceComboItems,
  adminStores,
  adminUpdateCombo,
  resolveAssetUrl
} from '../../services/api'

const combos = ref([])
const dishOptions = ref([])
const stores = ref([])
const storeId = ref(localStorage.getItem('currentStoreId') || '1001')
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
  comboType: '单人餐',
  personCount: 1,
  price: '',
  originalPrice: '',
  soldCount: 0,
  stock: 100,
  imageUrl: '',
  description: '',
  status: 'ON_SALE',
  items: []
})

const form = ref(emptyForm())

const loadStores = async () => {
  try {
    const { data } = await adminStores()
    stores.value = data.data?.records || data.data || []
  } catch {
    stores.value = []
  }
}

const loadCombos = async () => {
  try {
    const { data } = await adminCombos({ page: page.value, size, storeId: Number(storeId.value) })
    combos.value = data.data?.records || []
    total.value = data.data?.total || 0
  } catch {
    combos.value = []
    total.value = 0
  }
}

const loadDishOptions = async () => {
  if (!form.value.storeId && !storeId.value) {
    dishOptions.value = []
    return
  }
  try {
    const { data } = await adminDishes({
      page: 1,
      size: 1000,
      storeId: Number(form.value.storeId || storeId.value)
    })
    dishOptions.value = data.data?.records || []
  } catch {
    dishOptions.value = []
  }
}

const addComboItem = () => {
  form.value.items.push({ dishId: '', quantity: 1 })
}

const removeComboItem = (index) => {
  form.value.items.splice(index, 1)
}

const openCreate = async () => {
  editing.value = false
  editId.value = null
  modalMsg.value = ''
  form.value = emptyForm()
  await loadDishOptions()
  showModal.value = true
}

const openEdit = async (combo) => {
  editing.value = true
  editId.value = combo.id
  modalMsg.value = ''
  form.value = {
    storeId: String(combo.storeId || storeId.value || ''),
    name: combo.name || '',
    comboType: combo.comboType || '单人餐',
    personCount: combo.personCount || 1,
    price: combo.price ?? '',
    originalPrice: combo.originalPrice ?? combo.price ?? '',
    soldCount: combo.soldCount ?? 0,
    stock: combo.stock ?? 0,
    imageUrl: combo.imageUrl || '',
    description: combo.description || '',
    status: combo.status || 'ON_SALE',
    items: []
  }
  await loadDishOptions()
  try {
    const { data } = await adminComboItems(combo.id)
    form.value.items = (data.data || []).map((item) => ({
      dishId: item.dishId,
      quantity: item.quantity || 1
    }))
  } catch {
    form.value.items = []
  }
  showModal.value = true
}

const normalizeItems = () =>
  form.value.items
    .filter((item) => item.dishId)
    .map((item) => ({
      dishId: Number(item.dishId),
      quantity: Number(item.quantity || 1)
    }))

const handleSave = async () => {
  modalMsg.value = ''
  try {
    const payload = {
      storeId: Number(form.value.storeId),
      name: form.value.name,
      comboType: form.value.comboType,
      personCount: Number(form.value.personCount || 1),
      price: Number(form.value.price || 0),
      originalPrice: Number(form.value.originalPrice || form.value.price || 0),
      soldCount: Number(form.value.soldCount || 0),
      stock: Number(form.value.stock || 0),
      imageUrl: form.value.imageUrl,
      description: form.value.description,
      status: form.value.status
    }

    let comboId = editId.value
    if (editing.value) {
      await adminUpdateCombo(comboId, payload)
    } else {
      const { data } = await adminCreateCombo(payload)
      comboId = data.data?.id
    }

    if (comboId) {
      await adminReplaceComboItems(comboId, normalizeItems())
    }

    showModal.value = false
    await loadCombos()
  } catch (error) {
    modalMsg.value = error?.response?.data?.message || '保存失败'
  }
}

const handleDelete = async (combo) => {
  if (!confirm(`确定删除套餐“${combo.name}”吗？`)) return
  try {
    await adminDeleteCombo(combo.id)
    await loadCombos()
  } catch (error) {
    alert(error?.response?.data?.message || '删除失败')
  }
}

const search = () => {
  page.value = 1
  loadCombos()
}

onMounted(async () => {
  await loadStores()
  await loadCombos()
})
</script>
