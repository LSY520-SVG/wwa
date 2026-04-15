<template>
  <section class="section">
    <div class="panel combo-detail-shell">
      <div class="combo-detail-media">
        <img
          v-if="combo.imageUrl"
          :src="resolveAssetUrl(combo.imageUrl)"
          :alt="combo.name"
          class="card-image-lg"
        />
        <div v-else class="combo-detail-placeholder">{{ combo.name?.slice(0, 1) || '套' }}</div>
      </div>

      <div class="combo-detail-main">
        <div class="meta">
          <span class="badge">团购套餐</span>
          <span class="status-tag">{{ combo.comboType || '套餐' }}</span>
        </div>

        <h2 class="section-title">{{ combo.name || '套餐详情' }}</h2>
        <p class="section-subtitle">
          {{ combo.description || '精选多道高频菜品组合，适合到店聚餐和团购下单。' }}
        </p>

        <div class="grid combo-detail-stats">
          <div class="card">
            <div class="card-meta">团购价</div>
            <div class="card-title">¥ {{ formatMoney(combo.price) }}</div>
          </div>
          <div class="card">
            <div class="card-meta">原价</div>
            <div class="card-title">¥ {{ formatMoney(combo.originalPrice || combo.price) }}</div>
          </div>
          <div class="card">
            <div class="card-meta">已售</div>
            <div class="card-title">{{ combo.soldCount ?? 0 }} 份</div>
          </div>
          <div class="card">
            <div class="card-meta">适用人数</div>
            <div class="card-title">{{ combo.personCount || 1 }} 人</div>
          </div>
        </div>

        <div class="combo-detail-items">
          <div class="combo-detail-heading">套餐包含</div>
          <div v-if="comboItems.length" class="grid">
            <div v-for="item in comboItems" :key="item.id" class="card combo-item-card">
              <img
                v-if="item.imageUrl"
                :src="resolveAssetUrl(item.imageUrl)"
                :alt="item.dishName"
                class="combo-item-image"
              />
              <div v-else class="combo-item-image combo-item-image-placeholder">
                {{ item.dishName?.slice(0, 1) || '菜' }}
              </div>
              <div class="card-title">{{ item.dishName }}</div>
              <div class="card-meta">{{ item.description }}</div>
              <div class="combo-item-foot">
                <span class="badge">x{{ item.quantity }}</span>
                <RouterLink class="button ghost button-inline" :to="`/menu/${item.dishId}`">查看菜品</RouterLink>
              </div>
            </div>
          </div>
          <div v-else class="card-meta">套餐明细加载中...</div>
        </div>

        <div class="hero-actions">
          <button class="button primary" @click="openOrderModal">立即下单</button>
          <button class="button ghost" @click="addComboToCart">加入购物车</button>
        </div>
        <p v-if="message" class="card-meta">{{ message }}</p>
      </div>
    </div>

    <div class="panel review-section">
      <div class="review-section-head">
        <div>
          <h3 class="section-title review-title">用户评价</h3>
          <p class="section-subtitle review-subtitle">套餐完成后同样可以评分、晒图和跟评。</p>
        </div>
        <div class="review-summary">
          <div class="review-summary-score">{{ reviewAverageText }}</div>
          <div class="star-display lg">
            <span class="star-base">★★★★★</span>
            <span class="star-fill" :style="{ width: `${starPercent(reviewAverage)}%` }">★★★★★</span>
          </div>
          <div class="card-meta">{{ reviews.length }} 条评价</div>
        </div>
      </div>

      <div v-if="reviews.length" class="review-list">
        <article v-for="review in reviews" :key="review.id" class="review-card">
          <div class="review-user">
            <div class="review-avatar">
              <img
                v-if="review.avatarUrl"
                :src="resolveAssetUrl(review.avatarUrl)"
                :alt="review.nickname || review.username"
              />
              <span v-else>{{ (review.nickname || review.username || '客').slice(0, 1) }}</span>
            </div>
            <div class="review-user-info">
              <div class="review-user-name">{{ review.nickname || review.username || '匿名用户' }}</div>
              <div class="review-user-meta">
                <div class="star-display">
                  <span class="star-base">★★★★★</span>
                  <span class="star-fill" :style="{ width: `${starPercent(review.rating)}%` }">★★★★★</span>
                </div>
                <span>{{ formatTime(review.createdAt) }}</span>
              </div>
            </div>
          </div>

          <p class="review-content">{{ review.content || '该用户未填写文字评价。' }}</p>

          <div v-if="review.imageUrls?.length" class="review-image-grid">
            <button
              v-for="(image, index) in review.imageUrls"
              :key="`${review.id}-${index}`"
              type="button"
              class="review-image-btn"
              @click="previewImage(image)"
            >
              <img :src="resolveAssetUrl(image)" alt="评价图片" class="review-image" />
            </button>
          </div>

          <div v-if="review.replyContent || review.replyImageUrls?.length" class="review-followup">
            <div class="review-followup-title">
              跟评
              <span v-if="review.replyAt" class="card-meta">{{ formatTime(review.replyAt) }}</span>
            </div>
            <p v-if="review.replyContent" class="review-content">{{ review.replyContent }}</p>
            <div v-if="review.replyImageUrls?.length" class="review-image-grid">
              <button
                v-for="(image, index) in review.replyImageUrls"
                :key="`${review.id}-reply-${index}`"
                type="button"
                class="review-image-btn"
                @click="previewImage(image)"
              >
                <img :src="resolveAssetUrl(image)" alt="跟评图片" class="review-image" />
              </button>
            </div>
          </div>
        </article>
      </div>

      <div v-else class="empty-state review-empty">
        <div class="icon">评</div>
        <p>暂时还没有套餐评价，完成订单后可以来写第一条。</p>
      </div>
    </div>

    <div v-if="showOrderModal" class="modal-overlay" @click.self="closeOrderModal">
      <div class="modal-panel order-confirm-panel">
        <h3>确认下单</h3>
        <div class="order-confirm-simple">
          <div class="combo-order-preview">
            <img
              v-if="combo.imageUrl"
              :src="resolveAssetUrl(combo.imageUrl)"
              :alt="combo.name"
              class="combo-order-preview-image"
            />
            <div v-else class="combo-order-preview-image combo-order-preview-placeholder">
              {{ combo.name?.slice(0, 1) || '套' }}
            </div>
            <div class="combo-order-preview-info">
              <div class="card-title">{{ combo.name }}</div>
              <div class="card-meta">{{ combo.comboType || '套餐' }} · 适用 {{ combo.personCount || 1 }} 人</div>
            </div>
          </div>

          <div class="pay-confirm-list">
            <div v-for="item in comboItems" :key="item.id" class="pay-confirm-row">
              <span class="card-title">{{ item.dishName }}</span>
              <span class="card-meta">x {{ item.quantity * qty }}</span>
            </div>
          </div>

          <div class="order-confirm-qty">
            <span class="card-meta">数量</span>
            <div class="qty-control">
              <button class="qty-btn" @click="qty > 1 && qty--">-</button>
              <span class="qty-value">{{ qty }}</span>
              <button class="qty-btn" @click="qty++">+</button>
            </div>
            <span class="card-meta">小计：¥ {{ formatMoney(totalPrice) }}</span>
          </div>

          <div class="order-mode-group">
            <div class="form-label">就餐方式</div>
            <div class="order-mode-options">
              <button
                type="button"
                class="order-mode-chip"
                :class="{ active: diningType === 'DINE_IN' }"
                @click="diningType = 'DINE_IN'"
              >
                堂食
              </button>
              <button
                type="button"
                class="order-mode-chip"
                :class="{ active: diningType === 'TAKE_OUT' }"
                @click="diningType = 'TAKE_OUT'"
              >
                外带
              </button>
            </div>
          </div>

          <div>
            <label class="form-label">备注</label>
            <textarea
              v-model.trim="orderNote"
              class="input textarea"
              rows="4"
              placeholder="例如：提前出餐、不需要餐具、打包分开放。"
            />
          </div>
        </div>

        <div class="hero-actions">
          <button class="button primary" @click="confirmOrder">确认下单</button>
          <button class="button ghost" @click="closeOrderModal">取消</button>
        </div>
      </div>
    </div>

    <div v-if="previewUrl" class="modal-overlay" @click.self="previewUrl = ''">
      <div class="modal-panel image-preview-panel">
        <img :src="resolveAssetUrl(previewUrl)" alt="预览图" class="image-preview" />
      </div>
    </div>

    <div class="page-back-float">
      <button class="button ghost page-back-btn" @click="goBack">返回上一页</button>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import {
  addCartItem,
  createOrder,
  fetchCombo,
  fetchComboItems,
  fetchDish,
  fetchReviews,
  resolveAssetUrl
} from '../services/api'

const route = useRoute()
const router = useRouter()
const combo = ref({})
const comboItems = ref([])
const reviews = ref([])
const message = ref('')
const showOrderModal = ref(false)
const diningType = ref('DINE_IN')
const orderNote = ref('')
const qty = ref(1)
const previewUrl = ref('')

const formatMoney = (value) => Number(value || 0).toFixed(2)
const totalPrice = computed(() => Number((Number(combo.value.price || 0) * qty.value).toFixed(2)))
const reviewAverage = computed(() => {
  if (!reviews.value.length) return 0
  const total = reviews.value.reduce((sum, review) => sum + Number(review.rating || 0), 0)
  return Number((total / reviews.value.length).toFixed(1))
})
const reviewAverageText = computed(() => (reviews.value.length ? `${reviewAverage.value} 分` : '暂无评分'))

const formatTime = (value) => {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}`
}

const starPercent = (value) => {
  const rating = Math.max(0, Math.min(5, Number(value || 0)))
  return (rating / 5) * 100
}

const previewImage = (url) => {
  previewUrl.value = url
}

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
    return
  }
  router.push('/')
}

const ensureLogin = () => {
  if (localStorage.getItem('token')) return true
  router.push('/login')
  return false
}

const closeOrderModal = () => {
  showOrderModal.value = false
}

const loadCombo = async () => {
  try {
    const { data } = await fetchCombo(route.params.id)
    combo.value = data.data || {}
  } catch {
    combo.value = { id: route.params.id, name: '套餐加载失败', price: 0, stock: 0 }
  }
}

const loadComboItems = async () => {
  try {
    const { data } = await fetchComboItems(route.params.id)
    const items = Array.isArray(data.data) ? data.data : []
    comboItems.value = await Promise.all(
      items.map(async (item) => {
        try {
          const dishRes = await fetchDish(item.dishId)
          const dish = dishRes.data.data || {}
          return {
            ...item,
            dishName: dish.name || `菜品 #${item.dishId}`,
            description: dish.description || '门店精选搭配菜品',
            imageUrl: dish.imageUrl || ''
          }
        } catch {
          return {
            ...item,
            dishName: `菜品 #${item.dishId}`,
            description: '菜品详情暂不可用',
            imageUrl: ''
          }
        }
      })
    )
  } catch {
    comboItems.value = []
  }
}

const loadReviews = async () => {
  try {
    const { data } = await fetchReviews({ itemId: route.params.id, itemType: 'COMBO' })
    reviews.value = data.data || []
  } catch {
    reviews.value = []
  }
}

const addComboToCart = async () => {
  message.value = ''
  if (!ensureLogin()) return
  try {
    await addCartItem({ itemType: 'COMBO', itemId: combo.value.id, quantity: 1 })
    message.value = '套餐已加入购物车。'
  } catch (error) {
    message.value = error?.response?.data?.message || '加入购物车失败，请稍后重试。'
  }
}

const openOrderModal = () => {
  message.value = ''
  if (!ensureLogin()) return
  showOrderModal.value = true
}

const confirmOrder = async () => {
  message.value = ''
  try {
    await createOrder({
      diningType: diningType.value,
      note: orderNote.value,
      items: [
        {
          itemType: 'COMBO',
          itemId: combo.value.id,
          quantity: qty.value
        }
      ]
    })
    showOrderModal.value = false
    diningType.value = 'DINE_IN'
    orderNote.value = ''
    qty.value = 1
    message.value = '下单成功，正在跳转到订单页。'
    await router.push('/orders')
  } catch (error) {
    message.value = error?.response?.data?.message || '下单失败，请稍后重试。'
  }
}

onMounted(async () => {
  await loadCombo()
  await Promise.all([loadComboItems(), loadReviews()])
})

watch(
  () => route.params.id,
  async () => {
    qty.value = 1
    orderNote.value = ''
    previewUrl.value = ''
    showOrderModal.value = false
    await loadCombo()
    await Promise.all([loadComboItems(), loadReviews()])
  }
)
</script>
