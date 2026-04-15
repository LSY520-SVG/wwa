<template>
  <section class="section">
    <h2 class="section-title">我的订单</h2>
    <p class="section-subtitle">支付后等待后台完成订单，完成后可直接评价。</p>

    <div v-if="!orders.length" class="empty-state">
      <div class="icon">订单</div>
      <p>暂时没有订单记录。</p>
      <RouterLink class="button primary" to="/menu" style="margin-top: 12px; display: inline-block;">
        去点餐
      </RouterLink>
    </div>

    <div v-else class="grid" style="grid-template-columns: 1fr;">
      <article
        v-for="order in orders"
        :key="order.id"
        class="card order-card"
        @click="toggleDetail(order)"
      >
        <div class="order-card-head">
          <div>
            <div class="card-title">订单号 #{{ order.orderNo }}</div>
            <div class="card-meta">
              {{ formatTime(order.createdAt || order.createTime) }} · {{ diningTypeMap[order.diningType] || order.diningType }}
            </div>
          </div>
          <div class="order-card-summary">
            <span class="status-tag" :class="statusClass(order.status)">{{ statusMap[order.status] || order.status }}</span>
            <div class="card-price">¥ {{ formatMoney(order.amount) }}</div>
            <button
              v-if="order.status === 'COMPLETED' && hasPendingReview(order)"
              class="button sm order-review-shortcut order-review-pending"
              @click.stop="openOrderReview(order)"
            >
              去评价
            </button>
            <span
              v-else-if="order.status === 'COMPLETED' && order._itemsLoaded"
              class="button sm order-review-shortcut order-review-done"
            >
              已评价
            </span>
          </div>
        </div>

        <div class="action-btns" @click.stop>
          <template v-if="order.status === 'CREATED'">
            <button class="button sm success" @click="openPayModal(order)">去支付</button>
            <button class="button sm danger" @click="handleCancel(order)">取消订单</button>
          </template>
        </div>

        <div v-if="order._expanded" class="order-detail" @click.stop>
          <div class="order-item-list">
            <div v-for="item in order._items" :key="item.id" class="order-item-card">
              <div class="order-item-media">
                <img
                  v-if="item._imageUrl"
                  :src="resolveAssetUrl(item._imageUrl)"
                  :alt="item.itemName || defaultItemName(item)"
                  class="order-item-thumb"
                />
                <div v-else class="order-item-thumb order-item-thumb-empty">
                  {{ item.itemType === 'COMBO' ? '套餐' : '菜品' }}
                </div>
              </div>

              <div class="order-item-content">
                <div class="order-item-main">
                  <div class="order-item-info">
                    <div class="card-title">{{ item.itemName || defaultItemName(item) }}</div>
                    <div class="card-meta">{{ item.itemType === 'COMBO' ? '套餐' : '菜品' }}</div>
                  </div>
                  <div class="order-item-side">
                    <span>单价 ¥ {{ formatMoney(item.itemPrice ?? item.price) }}</span>
                    <span>数量 x {{ item.quantity }}</span>
                    <strong>小计 ¥ {{ formatMoney(Number(item.itemPrice ?? item.price ?? 0) * Number(item.quantity || 0)) }}</strong>
                  </div>
                </div>

                <div v-if="order.status === 'COMPLETED'" class="review-action-cell order-item-review">
                  <button
                    v-if="!findReview(order, item)"
                    class="button sm ghost"
                    @click="openReviewModal(order, item)"
                  >
                    去评价
                  </button>
                </div>
              </div>
            </div>
          </div>

          <div v-if="order.note" class="card-meta order-note-line">备注：{{ order.note }}</div>
        </div>
      </article>
    </div>

    <div v-if="showPayModal && activeOrder" class="modal-overlay" @click.self="closePayModal">
      <div class="modal-panel order-confirm-panel">
        <h3>确认支付</h3>
        <div class="order-confirm-simple">
          <div class="card-meta">订单号 #{{ activeOrder.orderNo }}</div>
          <div class="pay-confirm-list">
            <div
              v-for="item in activeOrder._items"
              :key="item.id || `${item.itemId}-${item.quantity}`"
              class="pay-confirm-row pay-confirm-row-media"
            >
              <div class="pay-confirm-media">
                <img
                  v-if="item._imageUrl"
                  :src="resolveAssetUrl(item._imageUrl)"
                  :alt="item.itemName || defaultItemName(item)"
                  class="pay-confirm-thumb"
                />
                <div v-else class="pay-confirm-thumb order-item-thumb-empty">
                  {{ item.itemType === 'COMBO' ? '套餐' : '菜品' }}
                </div>
              </div>
              <div class="pay-confirm-info">
                <span class="card-title">{{ item.itemName || defaultItemName(item) }}</span>
                <span class="card-meta">{{ item.itemType === 'COMBO' ? '套餐' : '菜品' }} · x {{ item.quantity }}</span>
              </div>
            </div>
            <div v-if="!activeOrder._items.length" class="card-meta">暂无商品明细。</div>
          </div>
          <div class="pay-confirm-note">
            <div class="form-label">备注</div>
            <div class="card-meta">{{ activeOrder.note || '无备注' }}</div>
          </div>
        </div>
        <div class="hero-actions">
          <button class="button primary" @click="confirmPay">确认支付</button>
          <button class="button ghost" @click="closePayModal">取消</button>
        </div>
      </div>
    </div>

    <div v-if="showReviewModal && reviewTarget" class="modal-overlay" @click.self="closeReviewModal">
      <div class="modal-panel review-form-modal">
        <h3>提交评价</h3>
        <div class="review-form-card">
          <div class="review-form-head">
            <div>
              <div class="card-title">{{ reviewTarget.item.itemName || defaultItemName(reviewTarget.item) }}</div>
              <div class="card-meta">订单号 #{{ reviewTarget.order.orderNo }}</div>
            </div>
            <div class="rating-picker">
              <button
                v-for="star in 5"
                :key="star"
                type="button"
                class="rating-star-btn"
              >
                <span class="rating-star-base">★</span>
                <span class="rating-star-fill" :style="{ width: `${starFillPercent(star)}%` }">★</span>
                <span class="rating-hit left" @click="setRating(star - 0.5)"></span>
                <span class="rating-hit right" @click="setRating(star)"></span>
              </button>
            </div>
          </div>

          <p class="card-meta">当前评分：{{ reviewForm.rating.toFixed(1) }} 星</p>

          <label class="form-label">评价内容</label>
          <textarea
            v-model.trim="reviewForm.content"
            class="input textarea"
            rows="4"
            placeholder="写下口味、分量、包装或服务体验。"
          />

          <div class="review-upload-row">
            <label class="button ghost review-upload-btn">
              上传图片
              <input type="file" accept="image/*" multiple style="display: none;" @change="handleReviewUpload" />
            </label>
            <span class="card-meta">支持上传多张评价图片。</span>
          </div>

          <div v-if="reviewForm.imageUrls.length" class="review-image-grid">
            <div
              v-for="(image, index) in reviewForm.imageUrls"
              :key="`${index}-${image}`"
              class="review-upload-item"
            >
              <img :src="resolveAssetUrl(image)" alt="评价图片" class="review-image" />
              <button type="button" class="review-remove-btn" @click="removeReviewImage(index)">×</button>
            </div>
          </div>

          <p v-if="reviewMessage" class="card-meta">{{ reviewMessage }}</p>
        </div>

        <div class="hero-actions">
          <button class="button primary" @click="submitReview">提交评价</button>
          <button class="button ghost" @click="closeReviewModal">取消</button>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import {
  cancelOrder,
  createReview,
  fetchCombo,
  fetchDish,
  fetchMyReviews,
  fetchOrderDetail,
  fetchOrders,
  payOrder,
  resolveAssetUrl,
  uploadReviewImage
} from '../services/api'

const orders = ref([])
const reviewMap = ref({})
const showPayModal = ref(false)
const activeOrder = ref(null)
const showReviewModal = ref(false)
const reviewTarget = ref(null)
const reviewMessage = ref('')
const itemImageCache = new Map()

const reviewForm = ref({
  rating: 5,
  content: '',
  imageUrls: []
})

const statusMap = {
  CREATED: '待支付',
  PAID: '已支付',
  COOKING: '制作中',
  DELIVERING: '配送中',
  COMPLETED: '已完成',
  CANCELLED: '已取消'
}

const diningTypeMap = {
  DINE_IN: '堂食',
  TAKE_OUT: '外带',
  DELIVERY: '外卖'
}

const statusClass = (status) => `status-${String(status || '').toLowerCase()}`
const formatMoney = (value) => Number(value || 0).toFixed(2)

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

const reviewKey = (orderId, itemType, itemId) => `${orderId}-${itemType}-${itemId}`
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

const enrichOrderItems = async (items = []) => {
  await Promise.all(
    items.map(async (item) => {
      item._imageUrl = await loadItemImage(item)
    })
  )
  return items
}

const loadReviews = async () => {
  try {
    const { data } = await fetchMyReviews()
    const map = {}
    ;(data.data || []).forEach((review) => {
      map[reviewKey(review.orderId, review.itemType, review.itemId)] = review
    })
    reviewMap.value = map
  } catch {
    reviewMap.value = {}
  }
}

const loadOrders = async () => {
  try {
    const { data } = await fetchOrders()
    orders.value = (data.data || []).map((order) => ({
      ...order,
      _expanded: false,
      _itemsLoaded: false,
      _items: []
    }))
  } catch {
    orders.value = []
  }
}

const loadOrderItems = async (order) => {
  if (order._itemsLoaded) return
  try {
    const { data } = await fetchOrderDetail(order.id)
    const items = data.data?.items || data.data?.orderItems || []
    order._items = await enrichOrderItems(items)
  } catch {
    order._items = []
  } finally {
    order._itemsLoaded = true
  }
}

const getPendingReviewItem = (order) => {
  if (!order._items?.length) return null
  return order._items.find((item) => !findReview(order, item)) || null
}

const hasPendingReview = (order) => {
  if (order.status !== 'COMPLETED') return false
  if (!order._itemsLoaded) return true
  return Boolean(getPendingReviewItem(order))
}

const openOrderReview = async (order) => {
  await loadOrderItems(order)
  const pendingReview = getPendingReviewItem(order)
  if (pendingReview) {
    openReviewModal(order, pendingReview)
    return
  }
  alert('这张订单里的商品都已经评价完成。')
}

const toggleDetail = async (order) => {
  if (order._expanded) {
    order._expanded = false
    return
  }
  await loadOrderItems(order)
  order._expanded = true
}

const openPayModal = async (order) => {
  await loadOrderItems(order)
  activeOrder.value = order
  showPayModal.value = true
}

const closePayModal = () => {
  showPayModal.value = false
  activeOrder.value = null
}

const confirmPay = async () => {
  if (!activeOrder.value) return
  try {
    const { data } = await payOrder(activeOrder.value.id)
    activeOrder.value.status = data.data?.status || 'PAID'
    closePayModal()
  } catch (error) {
    alert(error?.response?.data?.message || '支付失败，请稍后重试。')
  }
}

const handleCancel = async (order) => {
  if (!confirm('确定取消该订单吗？')) return
  try {
    const { data } = await cancelOrder(order.id)
    order.status = data.data?.status || 'CANCELLED'
  } catch (error) {
    alert(error?.response?.data?.message || '取消失败，请稍后重试。')
  }
}

const findReview = (order, item) => reviewMap.value[reviewKey(order.id, item.itemType, item.itemId)] || null

const resetReviewForm = () => {
  reviewForm.value = {
    rating: 5,
    content: '',
    imageUrls: []
  }
  reviewMessage.value = ''
}

const openReviewModal = (order, item) => {
  reviewTarget.value = { order, item }
  resetReviewForm()
  showReviewModal.value = true
}

const closeReviewModal = () => {
  showReviewModal.value = false
  reviewTarget.value = null
  resetReviewForm()
}

const setRating = (value) => {
  reviewForm.value.rating = value
}

const starFillPercent = (star) => {
  const rating = Number(reviewForm.value.rating || 0)
  if (rating >= star) return 100
  if (rating >= star - 0.5) return 50
  return 0
}

const handleReviewUpload = async (event) => {
  const files = Array.from(event.target.files || [])
  if (!files.length) return
  reviewMessage.value = '图片上传中...'
  try {
    for (const file of files) {
      const formData = new FormData()
      formData.append('file', file)
      const { data } = await uploadReviewImage(formData)
      const url = data.data?.url
      if (url) {
        reviewForm.value.imageUrls.push(url)
      }
    }
    reviewMessage.value = '图片上传完成。'
  } catch (error) {
    reviewMessage.value = error?.response?.data?.message || '图片上传失败，请稍后重试。'
  } finally {
    event.target.value = ''
  }
}

const removeReviewImage = (index) => {
  reviewForm.value.imageUrls.splice(index, 1)
}

const submitReview = async () => {
  if (!reviewTarget.value) return
  reviewMessage.value = ''
  try {
    await createReview({
      orderId: reviewTarget.value.order.id,
      itemType: reviewTarget.value.item.itemType,
      itemId: reviewTarget.value.item.itemId,
      rating: reviewForm.value.rating,
      content: reviewForm.value.content,
      imageUrls: reviewForm.value.imageUrls.join(',')
    })
    await loadReviews()
    closeReviewModal()
  } catch (error) {
    reviewMessage.value = error?.response?.data?.message || '提交失败，请稍后重试。'
  }
}

const reloadPageData = async () => {
  await Promise.all([loadOrders(), loadReviews()])
}

onMounted(async () => {
  await reloadPageData()
  window.addEventListener('store-changed', reloadPageData)
})

onUnmounted(() => {
  window.removeEventListener('store-changed', reloadPageData)
})
</script>
