<template>
  <div>
    <h2 class="section-title">销售统计</h2>
    <p class="section-subtitle">按门店查看销售趋势、订单状态和销售结构。</p>

    <div class="toolbar">
      <select class="input" v-model="storeId" @change="loadStats">
        <option value="">全部门店</option>
        <option v-for="store in stores" :key="store.id" :value="String(store.id)">
          {{ store.name }}
        </option>
      </select>
      <select class="input" v-model="days" @change="loadStats">
        <option :value="7">近 7 天</option>
        <option :value="15">近 15 天</option>
        <option :value="30">近 30 天</option>
        <option :value="60">近 60 天</option>
      </select>
      <button class="button primary sm" @click="loadStats">刷新统计</button>
    </div>

    <p v-if="loadError" class="profile-message error" style="margin-bottom: 14px;">
      {{ loadError }}
    </p>

    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-label">销售额</div>
        <div class="stat-value">¥ {{ money(stats.totalRevenue) }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">有效订单数</div>
        <div class="stat-value">{{ stats.paidOrderCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">客单价</div>
        <div class="stat-value">¥ {{ money(stats.averageOrderAmount) }}</div>
      </div>
    </div>

    <div class="sales-grid">
      <div class="panel sales-panel">
        <div class="sales-panel-head">
          <h3>订单状态分布</h3>
          <span class="card-meta">饼图</span>
        </div>
        <div class="sales-pie-wrap">
          <div class="sales-pie" :style="statusPieStyle"></div>
          <div class="sales-legend">
            <div v-for="item in stats.statusDistribution" :key="`status-${item.name}`" class="sales-legend-item">
              <span class="sales-legend-dot" :style="{ background: statusColor(item.name) }"></span>
              <span>{{ item.name }}</span>
              <strong>{{ item.value }}</strong>
            </div>
            <div v-if="!stats.statusDistribution.length" class="card-meta">暂无订单状态数据</div>
          </div>
        </div>
      </div>

      <div class="panel sales-panel">
        <div class="sales-panel-head">
          <h3>品类销售额占比</h3>
          <span class="card-meta">饼图</span>
        </div>
        <div class="sales-pie-wrap">
          <div class="sales-pie sales-pie-category" :style="categoryPieStyle"></div>
          <div class="sales-legend">
            <div v-for="item in stats.categorySales" :key="`category-${item.name}`" class="sales-legend-item">
              <span class="sales-legend-dot" :style="{ background: categoryColor(item.name) }"></span>
              <span>{{ item.name }}</span>
              <strong>¥ {{ money(item.amount) }}</strong>
            </div>
            <div v-if="!stats.categorySales.length" class="card-meta">暂无品类销售数据</div>
          </div>
        </div>
      </div>

      <div class="panel sales-panel sales-panel-wide">
        <div class="sales-panel-head">
          <h3>销售额趋势（近 {{ days }} 天）</h3>
          <span class="card-meta">柱状图</span>
        </div>
        <div class="sales-trend">
          <div
            v-for="point in stats.revenueTrend"
            :key="`trend-${point.date}`"
            class="sales-trend-col"
            :title="`${point.date} 销售额 ¥${money(point.revenue)}，订单 ${point.orders}`"
          >
            <div class="sales-trend-bar-wrap">
              <div class="sales-trend-bar" :style="{ height: trendBarHeight(point.revenue) }"></div>
            </div>
            <div class="sales-trend-label">{{ point.date }}</div>
          </div>
        </div>
      </div>

      <div class="panel sales-panel sales-panel-wide">
        <div class="sales-panel-head">
          <h3>商品销售 Top10</h3>
          <div class="sales-rank-head-actions">
            <span class="card-meta">排行榜</span>
            <select v-model="rankSortBy" class="input sales-rank-sort">
              <option value="amount">按销售额</option>
              <option value="quantity">按销量</option>
            </select>
          </div>
        </div>

        <div v-if="rankedTopItems.length" class="sales-top3">
          <article
            v-for="(item, index) in topThreeItems"
            :key="`top3-${item.name}-${index}`"
            class="sales-top3-card"
            :class="`rank-${index + 1}`"
          >
            <div class="sales-top3-rank">TOP {{ index + 1 }}</div>
            <img v-if="item.imageUrl" :src="resolveAssetUrl(item.imageUrl)" :alt="item.name" class="sales-top3-cover" />
            <div v-else class="sales-top3-cover sales-rank-cover-empty">{{ item.itemType || '商品' }}</div>
            <div class="sales-top3-body">
              <div class="sales-top3-name">{{ item.name }}</div>
              <div class="sales-rank-meta">
                <span class="badge">{{ item.itemType || '商品' }}</span>
                <span class="card-meta">销量 {{ item.quantity }}</span>
              </div>
              <div class="sales-top3-amount">¥ {{ money(item.amount) }}</div>
            </div>
          </article>
        </div>

        <div class="sales-rank-list">
          <div
            v-for="(item, index) in otherTopItems"
            :key="`rank-${item.name}-${index}`"
            class="sales-rank-item sales-rank-item-media"
          >
            <div class="sales-rank-no">{{ index + 4 }}</div>
            <div class="sales-rank-cover-wrap">
              <img
                v-if="item.imageUrl"
                :src="resolveAssetUrl(item.imageUrl)"
                :alt="item.name"
                class="sales-rank-cover"
              />
              <div v-else class="sales-rank-cover sales-rank-cover-empty">
                {{ item.itemType || '商品' }}
              </div>
            </div>

            <div class="sales-rank-main">
              <div class="sales-rank-row">
                <span class="sales-rank-name">{{ item.name }}</span>
                <span class="sales-rank-amount">
                  {{ rankSortBy === 'quantity' ? `销量 ${item.quantity}` : `¥ ${money(item.amount)}` }}
                </span>
              </div>
              <div class="sales-rank-meta">
                <span class="badge">{{ item.itemType || '商品' }}</span>
                <span class="card-meta">销量 {{ item.quantity }}</span>
                <span class="card-meta">销售额 ¥ {{ money(item.amount) }}</span>
              </div>
              <div class="sales-rank-progress">
                <div class="sales-rank-progress-bar" :style="{ width: rankBarWidth(item) }"></div>
              </div>
            </div>
          </div>

          <div v-if="!rankedTopItems.length" class="empty-state" style="padding: 24px;">
            <p>当前暂无可展示的销售数据。</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { adminSalesStats, adminStores, resolveAssetUrl } from '../../services/api'

const stores = ref([])
const storeId = ref(localStorage.getItem('currentStoreId') || '')
const days = ref(30)
const loadError = ref('')
const rankSortBy = ref('amount')

const stats = reactive({
  totalRevenue: 0,
  paidOrderCount: 0,
  averageOrderAmount: 0,
  statusDistribution: [],
  diningTypeDistribution: [],
  categorySales: [],
  itemSalesTop: [],
  revenueTrend: []
})

const statusColors = ['#3b82f6', '#60a5fa', '#22c55e', '#f59e0b', '#14b8a6', '#f43f5e', '#a855f7']
const categoryColors = ['#2563eb', '#0ea5e9', '#10b981', '#f59e0b', '#fb7185', '#8b5cf6', '#84cc16', '#f97316']

const money = (value) => Number(value || 0).toFixed(2)

const pieStyle = (list, colorGetter) => {
  const total = list.reduce((sum, item) => sum + Number(item.value || item.amount || 0), 0)
  if (!total) return { background: 'conic-gradient(#e2e8f0 0 100%)' }
  let cursor = 0
  const segments = list.map((item) => {
    const value = Number(item.value || item.amount || 0)
    const ratio = value / total
    const start = cursor * 360
    const end = (cursor + ratio) * 360
    cursor += ratio
    return `${colorGetter(item.name)} ${start}deg ${end}deg`
  })
  return { background: `conic-gradient(${segments.join(',')})` }
}

const hashCode = (text) => {
  let hash = 0
  const value = String(text || '')
  for (let i = 0; i < value.length; i += 1) {
    hash = (hash << 5) - hash + value.charCodeAt(i)
    hash |= 0
  }
  return hash
}

const statusColor = (name) => statusColors[Math.abs(hashCode(name)) % statusColors.length]
const categoryColor = (name) => categoryColors[Math.abs(hashCode(name)) % categoryColors.length]

const statusPieStyle = computed(() => pieStyle(stats.statusDistribution, statusColor))
const categoryPieStyle = computed(() => pieStyle(stats.categorySales, categoryColor))

const trendMaxRevenue = computed(() => {
  const max = Math.max(...stats.revenueTrend.map((item) => Number(item.revenue || 0)), 0)
  return max || 1
})

const trendBarHeight = (revenue) => {
  const ratio = Number(revenue || 0) / trendMaxRevenue.value
  return `${Math.max(6, Math.round(ratio * 160))}px`
}

const rankedTopItems = computed(() => {
  const list = [...(stats.itemSalesTop || [])]
  if (rankSortBy.value === 'quantity') {
    return list.sort((a, b) => {
      const qty = Number(b.quantity || 0) - Number(a.quantity || 0)
      if (qty !== 0) return qty
      const amount = Number(b.amount || 0) - Number(a.amount || 0)
      if (amount !== 0) return amount
      return String(a.name || '').localeCompare(String(b.name || ''))
    })
  }
  return list.sort((a, b) => {
    const amount = Number(b.amount || 0) - Number(a.amount || 0)
    if (amount !== 0) return amount
    const qty = Number(b.quantity || 0) - Number(a.quantity || 0)
    if (qty !== 0) return qty
    return String(a.name || '').localeCompare(String(b.name || ''))
  })
})

const topThreeItems = computed(() => rankedTopItems.value.slice(0, 3))
const otherTopItems = computed(() => rankedTopItems.value.slice(3))

const topMaxMetric = computed(() => {
  const metricList =
    rankSortBy.value === 'quantity'
      ? rankedTopItems.value.map((item) => Number(item.quantity || 0))
      : rankedTopItems.value.map((item) => Number(item.amount || 0))
  const max = Math.max(...metricList, 0)
  return max || 1
})

const rankBarWidth = (item) => {
  const value =
    rankSortBy.value === 'quantity'
      ? Number(item.quantity || 0)
      : Number(item.amount || 0)
  const ratio = value / topMaxMetric.value
  return `${Math.max(8, Math.round(ratio * 100))}%`
}

const loadStores = async () => {
  try {
    const { data } = await adminStores()
    stores.value = data.data?.records || data.data || []
  } catch {
    stores.value = []
  }
}

const loadStats = async () => {
  loadError.value = ''
  try {
    const params = { days: Number(days.value || 30) }
    if (storeId.value) params.storeId = Number(storeId.value)
    const { data } = await adminSalesStats(params)
    Object.assign(stats, {
      totalRevenue: 0,
      paidOrderCount: 0,
      averageOrderAmount: 0,
      statusDistribution: [],
      diningTypeDistribution: [],
      categorySales: [],
      itemSalesTop: [],
      revenueTrend: [],
      ...(data.data || {})
    })
  } catch {
    loadError.value = '统计接口请求失败，请确认后端已重启且当前账号为管理员。'
    Object.assign(stats, {
      totalRevenue: 0,
      paidOrderCount: 0,
      averageOrderAmount: 0,
      statusDistribution: [],
      diningTypeDistribution: [],
      categorySales: [],
      itemSalesTop: [],
      revenueTrend: []
    })
  }
}

onMounted(async () => {
  await loadStores()
  await loadStats()
})
</script>

