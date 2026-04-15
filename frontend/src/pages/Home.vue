<template>
  <section class="hero">
    <div>
      <h1 class="hero-title">地道粤菜，味在舌尖。</h1>
      <p class="hero-subtitle">
        从经典烧腊到鲜美海鲜，从早茶点心到老火靓汤，一站式品尝正宗广府味道。
      </p>
      <div class="hero-actions">
        <RouterLink class="button primary" :to="orderEntryLink">立即点单</RouterLink>
        <RouterLink class="button ghost" to="/menu">查看菜单</RouterLink>
      </div>
    </div>

    <div class="hero-carousel" v-if="signatures.length">
      <div class="carousel-viewport">
        <transition name="carousel-fade" mode="out-in">
          <div class="carousel-slide" :key="currentSlide">
            <div class="carousel-body">
              <div class="meta">
                <span class="badge">本店招牌</span>
                <span class="tag">No.{{ currentSlide + 1 }}</span>
              </div>
              <div class="carousel-name">{{ signatures[currentSlide].name }}</div>
              <div class="carousel-desc">
                {{ signatures[currentSlide].description || '大厨精选，口感醇厚，回味十足。' }}
              </div>
              <div class="carousel-info">
                <span class="card-price">¥ {{ Number(signatures[currentSlide].price || 0).toFixed(2) }}</span>
                <span v-if="signatures[currentSlide].flavor" class="carousel-flavor">{{ signatures[currentSlide].flavor }}</span>
                <span class="card-meta">已售 {{ signatures[currentSlide].soldCount || 0 }} 份</span>
              </div>
            </div>
            <img
              v-if="signatures[currentSlide].imageUrl"
              :src="resolveAssetUrl(signatures[currentSlide].imageUrl)"
              :alt="signatures[currentSlide].name"
              class="carousel-img"
            />
            <div v-else class="carousel-img-placeholder">
              <span>{{ signatures[currentSlide].name?.slice(0, 1) }}</span>
            </div>
          </div>
        </transition>
      </div>
      <div class="carousel-controls">
        <button class="carousel-arrow" @click="prevSlide" aria-label="上一张">&lsaquo;</button>
        <div class="carousel-dots">
          <button
            v-for="(_, index) in signatures"
            :key="index"
            class="carousel-dot"
            :class="{ active: index === currentSlide }"
            @click="goSlide(index)"
          ></button>
        </div>
        <button class="carousel-arrow" @click="nextSlide" aria-label="下一张">&rsaquo;</button>
      </div>
    </div>

    <div v-else class="hero-card">
      <div class="meta"><span>本店招牌</span><span class="badge">加载中...</span></div>
    </div>
  </section>

  <section v-if="banners.length" class="section" style="padding-bottom: 30px;">
    <h2 class="section-title">最新活动</h2>
    <p class="section-subtitle">精彩优惠，不容错过。</p>
    <div class="grid">
      <div v-for="banner in banners" :key="banner.id" class="card">
        <img v-if="banner.imageUrl" :src="resolveAssetUrl(banner.imageUrl)" :alt="banner.title" class="card-image" />
        <div class="card-title">{{ banner.title }}</div>
        <div class="card-meta">{{ banner.content }}</div>
      </div>
    </div>
  </section>

  <section v-if="hotDishes.length" class="section" style="padding-bottom: 30px;">
    <div class="section-head">
      <div>
        <h2 class="section-title">热门菜品</h2>
        <p class="section-subtitle">按销量为你挑出当前最受欢迎的菜品。</p>
      </div>
      <RouterLink class="button ghost hot-more-btn" to="/menu?sortBy=sold">查看更多</RouterLink>
    </div>

    <div class="hot-showcase">
      <RouterLink :to="`/menu/${hotDishes[0].id}`" class="hot-feature" style="text-decoration: none;">
        <img
          v-if="hotDishes[0].imageUrl"
          :src="resolveAssetUrl(hotDishes[0].imageUrl)"
          :alt="hotDishes[0].name"
          class="hot-feature-image"
        />
        <div class="hot-feature-content">
          <span class="badge">销量冠军</span>
          <div class="hot-feature-title">{{ hotDishes[0].name }}</div>
          <div class="hot-feature-desc">{{ hotDishes[0].description || '门店热销菜品，点单率持续领先。' }}</div>
          <div class="hot-feature-meta">
            <span class="card-price">¥ {{ Number(hotDishes[0].price || 0).toFixed(2) }}</span>
            <span class="card-meta">已售 {{ hotDishes[0].soldCount || 0 }} 份</span>
          </div>
        </div>
      </RouterLink>

      <div class="hot-list">
        <RouterLink
          v-for="(dish, index) in hotDishes.slice(1, 5)"
          :key="dish.id"
          :to="`/menu/${dish.id}`"
          class="hot-list-item"
          style="text-decoration: none;"
        >
          <div class="hot-rank">0{{ index + 2 }}</div>
          <img v-if="dish.imageUrl" :src="resolveAssetUrl(dish.imageUrl)" :alt="dish.name" class="hot-list-image" />
          <div class="hot-list-info">
            <div class="card-title">{{ dish.name }}</div>
            <div class="card-meta">{{ dish.description || '广受欢迎的人气菜品' }}</div>
          </div>
          <div class="hot-list-side">
            <div class="card-price">¥ {{ Number(dish.price || 0).toFixed(2) }}</div>
            <div class="card-meta">已售 {{ dish.soldCount || 0 }} 份</div>
          </div>
        </RouterLink>
      </div>
    </div>
  </section>

  <section v-if="comboDeals.length" class="section">
    <div class="section-head">
      <div>
        <h2 class="section-title">团购套餐</h2>
      </div>
    </div>

    <div class="combo-tags">
      <button
        v-for="label in comboTypeTabs"
        :key="label"
        type="button"
        class="combo-type-pill combo-type-tab"
        :class="{ active: activeComboType === label }"
        @click="activeComboType = label"
      >
        {{ label }}
      </button>
    </div>

    <div class="grid combo-grid">
      <RouterLink
        v-for="combo in filteredComboDeals"
        :key="combo.id"
        :to="`/combo/${combo.id}`"
        class="card combo-card"
        style="text-decoration: none;"
      >
        <img v-if="combo.imageUrl" :src="resolveAssetUrl(combo.imageUrl)" :alt="combo.name" class="card-image" />
        <div class="combo-badge-row">
          <span class="combo-type-pill strong">{{ combo.comboType }}</span>
          <span class="badge">{{ combo.badge }}</span>
        </div>
        <div class="card-title">{{ combo.name }}</div>
        <div class="card-meta">{{ combo.description }}</div>
        <div class="combo-price-row">
          <span class="card-price">¥ {{ Number(combo.groupPrice).toFixed(2) }}</span>
          <span class="combo-original-price">原价 ¥ {{ Number(combo.originalPrice).toFixed(2) }}</span>
        </div>
        <div class="combo-footer">
          <span class="combo-sold">已售 {{ combo.soldCount }} 份</span>
          <span class="button ghost button-inline">查看套餐</span>
        </div>
      </RouterLink>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { fetchCombos, fetchContent, fetchHotDishes, fetchRecommendDishes, resolveAssetUrl } from '../services/api'

const hotDishes = ref([])
const banners = ref([])
const signatures = ref([])
const comboDeals = ref([])
const rawHotDishes = ref([])
const rawBanners = ref([])
const rawSignatures = ref([])
const rawCombos = ref([])
const currentStoreId = ref(localStorage.getItem('currentStoreId') || '')
const isLoggedIn = ref(!!localStorage.getItem('token'))
const currentSlide = ref(0)
const activeComboType = ref('全部')
let timer = null

const currentOrderLink = computed(() => {
  const currentDishId = signatures.value[currentSlide.value]?.id
  return currentDishId ? `/menu/${currentDishId}` : '/menu'
})

const orderEntryLink = computed(() => (isLoggedIn.value ? currentOrderLink.value : '/login'))

const comboTypeLabels = computed(() => [...new Set(comboDeals.value.map((combo) => combo.comboType).filter(Boolean))])
const comboTypeTabs = computed(() => ['全部', ...comboTypeLabels.value])
const filteredComboDeals = computed(() => {
  if (activeComboType.value === '全部') return comboDeals.value
  return comboDeals.value.filter((combo) => combo.comboType === activeComboType.value)
})

watch(comboTypeTabs, (tabs) => {
  if (!tabs.includes(activeComboType.value)) {
    activeComboType.value = '全部'
  }
})

const STORE_VIEW_CONFIG = {
  default: {
    saleBase: 1.08,
    dishBias: [1.18, 1.06, 1.02, 0.96, 0.91, 0.88],
    activities: [
      {
        title: '老广早茶双人套餐',
        content: '任选虾饺、烧卖、肠粉与凉茶，到店享 88 元限时组合价。'
      },
      {
        title: '招牌烧腊满 99 送糖水',
        content: '总店晚市堂食烧腊与招牌菜组合满 99 元，赠传统糖水 1 份。'
      },
      {
        title: '会员积分双倍日',
        content: '每周三总店到店消费可享双倍积分，适合家庭聚餐与宴请预订。'
      }
    ]
  },
  '1002': {
    saleBase: 0.92,
    dishBias: [0.92, 1.16, 1.1, 0.95, 1.05, 0.9],
    activities: [
      {
        title: '工作日午市快享套餐',
        content: '海珠分店 11:00-14:00 推出单人快享套餐，主食+热汤+饮品一口价 39 元。'
      },
      {
        title: '热销点心第二份 8.8 折',
        content: '分店下午茶时段任点指定点心，同款第二份享 8.8 折，适合上班族简餐聚餐。'
      },
      {
        title: '晚市堂食送凉茶',
        content: '每日 17:30 后分店堂食下单满 68 元，即送本店凉茶或柠檬茶 1 杯。'
      }
    ]
  }
}

const classifyComboType = (combo) => {
  if (combo?.comboType) return combo.comboType
  const comboId = Number(combo?.id || 0)
  const price = Number(combo?.price || 0)

  if ([5001, 5003].includes(comboId)) return '单人餐'
  if (comboId === 5002) return '双人餐'
  if (comboId === 5004) return '多人餐'
  if (price <= 58) return '单人餐'
  if (price <= 128) return '双人餐'
  return '多人餐'
}

const startAutoPlay = () => {
  stopAutoPlay()
  timer = setInterval(() => {
    if (signatures.value.length) {
      currentSlide.value = (currentSlide.value + 1) % signatures.value.length
    }
  }, 4000)
}

const stopAutoPlay = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

const nextSlide = () => {
  if (!signatures.value.length) return
  currentSlide.value = (currentSlide.value + 1) % signatures.value.length
  startAutoPlay()
}

const prevSlide = () => {
  if (!signatures.value.length) return
  currentSlide.value = (currentSlide.value - 1 + signatures.value.length) % signatures.value.length
  startAutoPlay()
}

const goSlide = (index) => {
  currentSlide.value = index
  startAutoPlay()
}

const getStoreConfig = () => STORE_VIEW_CONFIG[currentStoreId.value] || STORE_VIEW_CONFIG.default

const seededFactor = (id, index) => {
  const seed = Number(id || 0) + index * 13
  return 0.96 + (seed % 7) * 0.03
}

const decorateDishList = (list, options = {}) => {
  const cfg = getStoreConfig()
  const mapped = (Array.isArray(list) ? list : []).map((dish, index) => {
    const bias = cfg.dishBias[index] || 1
    const factor = cfg.saleBase * bias * seededFactor(dish?.id, index)
    const baseSold = Number(dish?.soldCount || 0)
    return {
      ...dish,
      soldCount: Math.max(0, Math.round(baseSold * factor))
    }
  })

  if (!options.sortBySold) return mapped
  return [...mapped].sort((a, b) => Number(b.soldCount || 0) - Number(a.soldCount || 0))
}

const decorateBanners = (list) => {
  const cfg = getStoreConfig()
  const baseList = Array.isArray(list) ? list : []
  const fallbackImages = baseList.map((item) => item?.imageUrl).filter(Boolean)

  return cfg.activities.map((activity, index) => {
    const baseItem = baseList[index] || baseList[0] || {}
    return {
      ...baseItem,
      id: `${currentStoreId.value || 'default'}-activity-${index}`,
      imageUrl: baseItem.imageUrl || fallbackImages[index % Math.max(fallbackImages.length, 1)] || '',
      title: activity.title,
      content: activity.content
    }
  })
}

const decorateCombos = (list) => {
  const cfg = getStoreConfig()
  const badges = currentStoreId.value === '1002'
    ? ['分店热卖', '午市优选', '朋友聚餐', '门店招牌']
    : ['单点组合', '下午茶优选', '暖胃热卖', '到店宴请']

  return (Array.isArray(list) ? list : []).map((combo, index) => {
    const bias = cfg.dishBias[index] || 1
    const soldSeed = 160 + index * 45 + (Number(combo?.id || 0) % 37)
    const soldCount = Math.round(soldSeed * cfg.saleBase * bias)
    const groupPrice = Number(combo?.price || 0)
    const originalPrice = Number((groupPrice * (1.22 + index * 0.06)).toFixed(2))
    return {
      ...combo,
      badge: badges[index] || '精选套餐',
      comboType: classifyComboType(combo),
      groupPrice,
      originalPrice,
      soldCount
    }
  })
}

const applyStoreView = () => {
  hotDishes.value = decorateDishList(rawHotDishes.value, { sortBySold: true }).slice(0, 5)
  signatures.value = decorateDishList(rawSignatures.value).slice(0, 5)
  comboDeals.value = decorateCombos(rawCombos.value)

  if (!signatures.value.length && rawHotDishes.value.length) {
    signatures.value = decorateDishList(rawHotDishes.value.slice(0, 5))
  }

  banners.value = decorateBanners(rawBanners.value).slice(0, 4)

  if (currentSlide.value >= signatures.value.length) {
    currentSlide.value = 0
  }
}

const syncCurrentStore = () => {
  currentStoreId.value = localStorage.getItem('currentStoreId') || ''
  applyStoreView()
}

const loadData = async () => {
  try {
    const [hotRes, recRes, contentRes, comboRes] = await Promise.allSettled([
      fetchHotDishes(),
      fetchRecommendDishes(),
      fetchContent({ type: 'BANNER' }),
      fetchCombos({ page: 1, size: 50 })
    ])

    if (hotRes.status === 'fulfilled') {
      const payload = hotRes.value.data.data
      rawHotDishes.value = (Array.isArray(payload) ? payload : payload?.records || []).slice(0, 10)
    }

    if (recRes.status === 'fulfilled') {
      const payload = recRes.value.data.data
      rawSignatures.value = (Array.isArray(payload) ? payload : payload?.records || []).slice(0, 5)
    }

    if (!rawSignatures.value.length && rawHotDishes.value.length) {
      rawSignatures.value = rawHotDishes.value.slice(0, 5)
    }

    if (contentRes.status === 'fulfilled') {
      const payload = contentRes.value.data.data
      rawBanners.value = (Array.isArray(payload) ? payload : payload?.records || []).slice(0, 4)
    }

    if (comboRes.status === 'fulfilled') {
      const payload = comboRes.value.data.data
      rawCombos.value = Array.isArray(payload) ? payload : payload?.records || []
    }

    applyStoreView()
    if (signatures.value.length) startAutoPlay()
  } catch {
    // ignore
  }
}

const handleStoreChanged = async () => {
  syncCurrentStore()
  await loadData()
}

const syncAuthState = () => {
  isLoggedIn.value = !!localStorage.getItem('token')
}

onMounted(() => {
  syncAuthState()
  syncCurrentStore()
  loadData()
  window.addEventListener('auth-changed', syncAuthState)
  window.addEventListener('store-changed', handleStoreChanged)
  window.addEventListener('storage', handleStoreChanged)
  window.addEventListener('storage', syncAuthState)
})

onUnmounted(() => {
  stopAutoPlay()
  window.removeEventListener('auth-changed', syncAuthState)
  window.removeEventListener('store-changed', handleStoreChanged)
  window.removeEventListener('storage', handleStoreChanged)
  window.removeEventListener('storage', syncAuthState)
})
</script>
