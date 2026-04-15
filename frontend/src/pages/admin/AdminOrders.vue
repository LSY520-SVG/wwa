<template>
  <div>
    <h2 class="section-title">订单管理</h2>
    <p class="section-subtitle">查看订单详情，更新订单状态。</p>

    <div class="toolbar">
      <select class="input" v-model="statusFilter" @change="search">
        <option value="">全部状态</option>
        <option value="CREATED">待支付</option>
        <option value="PAID">已支付</option>
        <option value="COOKING">制作中</option>
        <option value="DELIVERING">配送中</option>
        <option value="COMPLETED">已完成</option>
        <option value="CANCELLED">已取消</option>
      </select>
    </div>

    <div class="panel">
      <table class="table">
        <thead>
          <tr>
            <th>订单号</th>
            <th>金额</th>
            <th>状态</th>
            <th>就餐方式</th>
            <th>下单时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="order in orders" :key="order.id">
            <td>{{ order.orderNo }}</td>
            <td>¥ {{ Number(order.amount || 0).toFixed(2) }}</td>
            <td>
              <span class="status-tag" :class="statusClass(order.status)">
                {{ statusMap[order.status] || order.status }}
              </span>
            </td>
            <td>{{ diningMap[order.diningType] || order.diningType }}</td>
            <td>{{ formatTime(order.createTime || order.createdAt) }}</td>
            <td>
              <div class="action-btns">
                <button class="button sm ghost" @click="viewDetail(order)">详情</button>
                <button v-if="order.status === 'PAID'" class="button sm warn" @click="updateStatus(order, 'COOKING')">开始制作</button>
                <button v-if="order.status === 'COOKING'" class="button sm success" @click="updateStatus(order, 'DELIVERING')">配送中</button>
                <button v-if="order.status === 'DELIVERING'" class="button sm primary" @click="updateStatus(order, 'COMPLETED')">完成</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <div class="pagination">
        <button class="button sm ghost" :disabled="page <= 1" @click="page--; loadOrders()">上一页</button>
        <span class="card-meta">第 {{ page }} / {{ totalPages }} 页</span>
        <button class="button sm ghost" :disabled="page >= totalPages" @click="page++; loadOrders()">下一页</button>
      </div>
    </div>

    <div v-if="showDetail" class="modal-overlay" @click.self="showDetail = false">
      <div class="modal-panel admin-order-detail-panel">
        <h3>订单详情 #{{ detailOrder.orderNo }}</h3>
        <div class="card-meta admin-order-detail-meta">
          状态：{{ statusMap[detailOrder.status] || detailOrder.status }}
          · {{ diningMap[detailOrder.diningType] || detailOrder.diningType }}
          · {{ formatTime(detailOrder.createTime || detailOrder.createdAt) }}
        </div>

        <div class="admin-order-item-list">
          <div v-for="item in detailItems" :key="item.id" class="admin-order-item-card">
            <div class="admin-order-item-media">
              <img
                v-if="item._imageUrl"
                :src="resolveAssetUrl(item._imageUrl)"
                :alt="item.itemName || defaultItemName(item)"
                class="admin-order-item-thumb"
              />
              <div v-else class="admin-order-item-thumb order-item-thumb-empty">
                {{ item.itemType === 'COMBO' ? '套餐' : '菜品' }}
              </div>
            </div>

            <div class="admin-order-item-content">
              <div class="admin-order-item-main">
                <div class="admin-order-item-info">
                  <div class="card-title">{{ item.itemName || defaultItemName(item) }}</div>
                  <div class="card-meta">{{ item.itemType === 'COMBO' ? '套餐' : '菜品' }}</div>
                </div>
                <div class="admin-order-item-stats">
                  <span>单价 ¥ {{ Number(item.itemPrice ?? item.price ?? 0).toFixed(2) }}</span>
                  <span>数量 x {{ item.quantity }}</span>
                  <strong>小计 ¥ {{ (Number(item.itemPrice ?? item.price ?? 0) * Number(item.quantity || 0)).toFixed(2) }}</strong>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="card-price admin-order-total">合计：¥ {{ Number(detailOrder.amount || 0).toFixed(2) }}</div>
        <div v-if="detailOrder.note" class="card-meta">备注：{{ detailOrder.note }}</div>

        <div class="hero-actions" style="margin-top: 16px;">
          <button class="button ghost" @click="showDetail = false">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { adminOrders, adminOrderDetail, adminUpdateOrderStatus, fetchCombo, fetchDish, resolveAssetUrl } from '../../services/api'

const orders = ref([])
const statusFilter = ref('')
const page = ref(1)
const size = 10
const total = ref(0)
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / size)))

const showDetail = ref(false)
const detailOrder = ref({})
const detailItems = ref([])
const itemImageCache = new Map()

const statusMap = {
  CREATED: '待支付',
  PAID: '已支付',
  COOKING: '制作中',
  DELIVERING: '配送中',
  COMPLETED: '已完成',
  CANCELLED: '已取消'
}

const diningMap = {
  DINE_IN: '堂食',
  TAKE_OUT: '外带',
  DELIVERY: '外卖'
}

const statusClass = (status) => `status-${String(status || '').toLowerCase()}`

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  if (Number.isNaN(date.getTime())) return time
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}`
}

const defaultItemName = (item) => `${item.itemType === 'COMBO' ? '套餐' : '菜品'} #${item.itemId}`
const getItemCacheKey = (item) => `${item.itemType}-${item.itemId}`

const loadItemImage = async (item) => {
  const cacheKey = getItemCacheKey(item)
  if (itemImageCache.has(cacheKey)) {
    return itemImageCache.get(cacheKey)
  }
  try {
    const fetcher = item.itemType === 'COMBO' ? fetchCombo : fetchDish
    const { data } = await fetcher(item.itemId)
    const imageUrl = data.data?.imageUrl || ''
    itemImageCache.set(cacheKey, imageUrl)
    return imageUrl
  } catch {
    itemImageCache.set(cacheKey, '')
    return ''
  }
}

const enrichItems = async (items = []) => {
  await Promise.all(
    items.map(async (item) => {
      item._imageUrl = await loadItemImage(item)
    })
  )
  return items
}

const loadOrders = async () => {
  try {
    const params = { page: page.value, size }
    if (statusFilter.value) params.status = statusFilter.value
    const { data } = await adminOrders(params)
    orders.value = data.data?.records || []
    total.value = data.data?.total || 0
  } catch {
    orders.value = []
    total.value = 0
  }
}

const search = () => {
  page.value = 1
  loadOrders()
}

const viewDetail = async (order) => {
  detailOrder.value = order
  try {
    const { data } = await adminOrderDetail(order.id)
    const items = data.data?.items || data.data?.orderItems || []
    detailItems.value = await enrichItems(items)
  } catch {
    detailItems.value = []
  }
  showDetail.value = true
}

const updateStatus = async (order, newStatus) => {
  try {
    await adminUpdateOrderStatus(order.id, { status: newStatus })
    order.status = newStatus
    if (detailOrder.value?.id === order.id) {
      detailOrder.value = { ...detailOrder.value, status: newStatus }
    }
  } catch {
    alert('状态更新失败。')
  }
}

onMounted(loadOrders)
</script>
