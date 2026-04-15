<template>
  <section class="section">
    <div class="panel dish-detail-shell">
      <div class="dish-detail-media">
        <img
          v-if="dish.imageUrl"
          :src="resolveAssetUrl(dish.imageUrl)"
          :alt="dish.name"
          class="dish-detail-image"
        />
        <div v-else class="dish-detail-image dish-detail-placeholder">
          {{ dish.name?.slice(0, 1) || '菜' }}
        </div>
      </div>

      <div class="dish-detail-main">
        <div class="meta">
          <span class="badge">菜品详情</span>
          <span v-if="discountText" class="status-tag discount-tag">{{ discountText }}</span>
        </div>

        <h2 class="section-title">{{ dish.name || '菜品详情' }}</h2>
        <p class="section-subtitle">
          {{ dish.description || '精选食材现点现做，保留广府菜的鲜香与锅气。' }}
        </p>

        <div class="dish-price-line">
          <span class="dish-current-price">¥ {{ formatMoney(finalPrice) }}</span>
          <span v-if="hasDiscount" class="dish-original-price">¥ {{ formatMoney(dish.price) }}</span>
        </div>

        <div class="dish-detail-stats">
          <div class="card">
            <div class="card-meta">口味</div>
            <div class="card-title">{{ dish.flavor || '标准口味' }}</div>
          </div>
          <div class="card">
            <div class="card-meta">库存</div>
            <div class="card-title">{{ dish.stock ?? 0 }}</div>
          </div>
          <div class="card">
            <div class="card-meta">销量</div>
            <div class="card-title">{{ dish.soldCount ?? 0 }} 份</div>
          </div>
          <div class="card">
            <div class="card-meta">评分</div>
            <div class="card-title">{{ reviewAverageText }}</div>
          </div>
        </div>

        <div class="dish-qty-row">
          <span class="card-meta">数量</span>
          <div class="qty-control">
            <button class="qty-btn" @click="qty > 1 && qty--">-</button>
            <span class="qty-value">{{ qty }}</span>
            <button class="qty-btn" @click="qty++">+</button>
          </div>
        </div>

        <div class="hero-actions">
          <button class="button primary" @click="buyNow">立即下单</button>
          <button class="button ghost" @click="addToCart">加入购物车</button>
        </div>
        <p v-if="message" class="card-meta">{{ message }}</p>
      </div>
    </div>

    <div class="panel review-section">
      <div class="review-section-head">
        <div>
          <h3 class="section-title review-title">用户评价</h3>
          <p class="section-subtitle review-subtitle">订单完成后可评价，支持半星评分、晒图与跟评。</p>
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
        <p>暂时还没有评价，完成订单后可以来写第一条。</p>
      </div>
    </div>

    <div v-if="showOrderModal" class="modal-overlay" @click.self="showOrderModal = false">
      <div class="modal-panel order-confirm-panel">
        <h3>确认下单</h3>
        <div class="order-confirm-simple">
          <div class="combo-order-preview">
            <img
              v-if="dish.imageUrl"
              :src="resolveAssetUrl(dish.imageUrl)"
              :alt="dish.name"
              class="combo-order-preview-image"
            />
            <div v-else class="combo-order-preview-image combo-order-preview-placeholder">
              {{ dish.name?.slice(0, 1) || '菜' }}
            </div>
            <div class="combo-order-preview-info">
              <div class="card-title">{{ dish.name }}</div>
              <div class="card-meta">{{ dish.flavor || '标准口味' }}</div>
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
            <label class="form-label">备注要求</label>
            <textarea
              v-model.trim="orderNote"
              class="input textarea"
              rows="4"
              placeholder="例如：少辣、不放香菜、先上汤。"
            />
          </div>
        </div>

        <div class="hero-actions">
          <button class="button primary" @click="confirmOrder">确认下单</button>
          <button class="button ghost" @click="showOrderModal = false">取消</button>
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
import { useRoute, useRouter } from 'vue-router'
import { addCartItem, createOrder, fetchDish, fetchReviews, resolveAssetUrl } from '../services/api'

const route = useRoute()
const router = useRouter()
const dish = ref({})
const reviews = ref([])
const message = ref('')
const qty = ref(1)
const showOrderModal = ref(false)
const orderNote = ref('')
const diningType = ref('DINE_IN')
const previewUrl = ref('')

const hasDiscount = computed(() => Number(dish.value.discount ?? 1) > 0 && Number(dish.value.discount ?? 1) < 1)
const finalPrice = computed(() => {
  const price = Number(dish.value.price || 0)
  const discount = Number(dish.value.discount ?? 1)
  return Number((price * discount).toFixed(2))
})
const totalPrice = computed(() => Number((finalPrice.value * qty.value).toFixed(2)))
const discountText = computed(() => {
  if (!hasDiscount.value) return ''
  return `${(Number(dish.value.discount || 1) * 10).toFixed(1)} 折`
})
const reviewAverage = computed(() => {
  if (!reviews.value.length) return 0
  const total = reviews.value.reduce((sum, review) => sum + Number(review.rating || 0), 0)
  return Number((total / reviews.value.length).toFixed(1))
})
const reviewAverageText = computed(() => (reviews.value.length ? `${reviewAverage.value} 分` : '暂无评分'))

const formatMoney = (value) => Number(value || 0).toFixed(2)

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
  router.push('/menu')
}

const loadDish = async () => {
  try {
    const { data } = await fetchDish(route.params.id)
    dish.value = data.data || {}
  } catch {
    dish.value = { id: route.params.id, name: '菜品加载失败', price: '0.00', discount: 1 }
  }
}

const loadReviews = async () => {
  try {
    const { data } = await fetchReviews({ itemId: route.params.id, itemType: 'DISH' })
    reviews.value = data.data || []
  } catch {
    reviews.value = []
  }
}

const addToCart = async () => {
  message.value = ''
  try {
    await addCartItem({ itemType: 'DISH', itemId: dish.value.id, quantity: qty.value })
    message.value = `已将 ${qty.value} 份加入购物车。`
  } catch (error) {
    message.value = error?.response?.data?.message || '请先登录后再加入购物车。'
  }
}

const buyNow = () => {
  message.value = ''
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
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
          itemType: 'DISH',
          itemId: dish.value.id,
          quantity: qty.value
        }
      ]
    })
    showOrderModal.value = false
    orderNote.value = ''
    diningType.value = 'DINE_IN'
    message.value = '下单成功，正在跳转到订单页。'
    await router.push('/orders')
  } catch (error) {
    message.value = error?.response?.data?.message || '下单失败，请稍后重试。'
  }
}

onMounted(async () => {
  await loadDish()
  await loadReviews()
})

watch(
  () => route.params.id,
  async () => {
    qty.value = 1
    orderNote.value = ''
    showOrderModal.value = false
    previewUrl.value = ''
    await loadDish()
    await loadReviews()
  }
)
</script>
