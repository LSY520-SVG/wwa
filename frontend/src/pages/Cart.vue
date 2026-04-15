<template>
  <section class="section">
    <h2 class="section-title">购物车</h2>
    <p class="section-subtitle">确认菜品或套餐后可直接下单。</p>

    <div class="panel">
      <div v-if="!loading && !items.length" class="empty-state">
        <div class="icon">🛒</div>
        <p>购物车还是空的，去菜单看看吧</p>
        <RouterLink class="button primary" to="/menu" style="margin-top: 12px; display: inline-block;">浏览菜单</RouterLink>
      </div>

      <template v-else-if="items.length">
        <div v-for="item in items" :key="item.id" class="cart-item">
          <img :src="resolveAssetUrl(item._detail?.imageUrl)" :alt="item._detail?.name || '商品'" />
          <div class="cart-item-info">
            <div class="name">
              {{ item._detail?.name || '加载中...' }}
              <span class="badge" style="margin-left: 8px;">{{ item.itemType === 'COMBO' ? '套餐' : '菜品' }}</span>
            </div>
            <div class="price">¥ {{ formatPrice(item._detail?.price) }}</div>
          </div>
          <div class="qty-control">
            <button class="qty-btn" @click="changeQty(item, -1)">-</button>
            <span class="qty-value">{{ item.quantity }}</span>
            <button class="qty-btn" @click="changeQty(item, 1)">+</button>
          </div>
          <div class="subtotal">¥ {{ formatPrice((item._detail?.price || 0) * item.quantity) }}</div>
          <button class="button sm danger" @click="removeItem(item)">删除</button>
        </div>

        <div class="cart-footer">
          <div class="cart-total">
            合计：<span class="amount">¥ {{ formatPrice(totalAmount) }}</span>
          </div>
          <div class="hero-actions">
            <button class="button ghost sm" @click="handleClear">清空购物车</button>
            <button class="button primary" @click="openOrderModal">立即下单</button>
          </div>
        </div>
      </template>

      <p v-if="message" class="card-meta" style="margin-top: 12px;">{{ message }}</p>
    </div>

    <div v-if="showOrderModal" class="modal-overlay" @click.self="closeOrderModal">
      <div class="modal-panel order-confirm-panel">
        <h3>确认下单</h3>
        <div class="order-confirm-simple">
          <div class="pay-confirm-list">
            <div v-for="item in items" :key="item.id" class="pay-confirm-row">
              <span class="card-title">{{ item._detail?.name || ((item.itemType === 'COMBO' ? '套餐#' : '菜品#') + item.itemId) }}</span>
              <span class="card-meta">x {{ item.quantity }}</span>
            </div>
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
              placeholder="例如：少辣、不要香菜、先上汤品"
            ></textarea>
          </div>
        </div>

        <div class="hero-actions">
          <button class="button primary" @click="submitOrder">确认下单</button>
          <button class="button ghost" @click="closeOrderModal">取消</button>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import {
  clearCart,
  createOrder,
  deleteCartItem,
  fetchCart,
  fetchCombo,
  fetchDish,
  resolveAssetUrl,
  updateCartItem
} from '../services/api'

const router = useRouter()
const items = ref([])
const loading = ref(true)
const message = ref('')
const showOrderModal = ref(false)
const orderNote = ref('')
const diningType = ref('DINE_IN')

const formatPrice = (value) => Number(value || 0).toFixed(2)

const totalAmount = computed(() =>
  items.value.reduce((sum, item) => sum + Number(item._detail?.price || 0) * Number(item.quantity || 0), 0)
)

const loadCart = async () => {
  loading.value = true
  try {
    const { data } = await fetchCart()
    const cartItems = data.data || []
    await Promise.all(
      cartItems.map(async (item) => {
        try {
          const res = item.itemType === 'COMBO' ? await fetchCombo(item.itemId) : await fetchDish(item.itemId)
          item._detail = res.data.data || {}
        } catch {
          item._detail = {
            name: item.itemType === 'COMBO' ? '未知套餐' : '未知菜品',
            price: 0,
            imageUrl: ''
          }
        }
      })
    )
    items.value = cartItems
  } catch {
    items.value = []
  } finally {
    loading.value = false
  }
}

const changeQty = async (item, delta) => {
  const newQty = item.quantity + delta
  if (newQty < 1) {
    await removeItem(item)
    return
  }
  try {
    await updateCartItem(item.id, { quantity: newQty })
    item.quantity = newQty
  } catch {
    message.value = '修改数量失败'
  }
}

const removeItem = async (item) => {
  try {
    await deleteCartItem(item.id)
    items.value = items.value.filter((current) => current.id !== item.id)
  } catch {
    message.value = '删除失败'
  }
}

const handleClear = async () => {
  if (!confirm('确定要清空购物车吗？')) return
  try {
    await clearCart()
    items.value = []
    message.value = '购物车已清空'
  } catch {
    message.value = '清空失败'
  }
}

const openOrderModal = () => {
  message.value = ''
  if (!items.value.length) return
  showOrderModal.value = true
}

const closeOrderModal = () => {
  showOrderModal.value = false
}

const submitOrder = async () => {
  message.value = ''
  const payload = {
    diningType: diningType.value,
    note: orderNote.value,
    items: items.value.map((item) => ({
      itemType: item.itemType,
      itemId: item.itemId,
      quantity: item.quantity
    }))
  }

  try {
    await createOrder(payload)
    await clearCart()
    items.value = []
    showOrderModal.value = false
    orderNote.value = ''
    diningType.value = 'DINE_IN'
    message.value = '下单成功，正在跳转订单页。'
    await router.push('/orders')
  } catch {
    message.value = '下单失败，请先登录后重试。'
  }
}

onMounted(() => {
  loadCart()
  window.addEventListener('store-changed', loadCart)
})

onUnmounted(() => {
  window.removeEventListener('store-changed', loadCart)
})
</script>
