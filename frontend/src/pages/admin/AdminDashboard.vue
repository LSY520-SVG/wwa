<template>
  <div>
    <div class="ops-head">
      <div>
        <h2 class="section-title">{{ txt.title }}</h2>
        <p class="section-subtitle">{{ txt.subtitle }}</p>
      </div>
      <div class="ops-head-actions">
        <select class="input ops-store-select" v-model="storeId" @change="handleStoreChange">
          <option value="">{{ txt.allStores }}</option>
          <option v-for="store in stores" :key="store.id" :value="String(store.id)">
            {{ store.name }}
          </option>
        </select>
        <button class="button primary sm" :disabled="loading" @click="refreshData">
          {{ loading ? txt.refreshing : txt.refresh }}
        </button>
      </div>
    </div>

    <div class="ops-updated">{{ txt.updatedAt }}{{ updatedAt || '--' }}</div>

    <div class="ops-kpi-grid">
      <div class="ops-kpi-card tone-warn">
        <div class="ops-kpi-label">{{ txt.kpiPending }}</div>
        <div class="ops-kpi-value">{{ kpi.pendingOrders }}</div>
        <div class="ops-kpi-tip">{{ txt.kpiPendingTip }}</div>
      </div>
      <div class="ops-kpi-card tone-neutral">
        <div class="ops-kpi-label">{{ txt.kpiTodayOrders }}</div>
        <div class="ops-kpi-value">{{ kpi.todayOrders }}</div>
        <div class="ops-kpi-tip">{{ txt.kpiTodayOrdersTip }}</div>
      </div>
      <div class="ops-kpi-card tone-neutral">
        <div class="ops-kpi-label">{{ txt.kpiTodayUsers }}</div>
        <div class="ops-kpi-value">{{ kpi.todayUsers }}</div>
        <div class="ops-kpi-tip">{{ txt.kpiTodayUsersTip }}</div>
      </div>
      <div class="ops-kpi-card tone-neutral">
        <div class="ops-kpi-label">{{ txt.kpiActiveUsers }}</div>
        <div class="ops-kpi-value">{{ kpi.activeUsers }}</div>
        <div class="ops-kpi-tip">{{ txt.kpiActiveUsersTip }}</div>
      </div>
      <div class="ops-kpi-card tone-danger">
        <div class="ops-kpi-label">{{ txt.kpiLowStock }}</div>
        <div class="ops-kpi-value">{{ kpi.lowStockDishes }}</div>
        <div class="ops-kpi-tip">{{ txt.kpiLowStockTip }}</div>
      </div>
      <div class="ops-kpi-card tone-danger">
        <div class="ops-kpi-label">{{ txt.kpiSoldOut }}</div>
        <div class="ops-kpi-value">{{ kpi.soldOutDishes }}</div>
        <div class="ops-kpi-tip">{{ txt.kpiSoldOutTip }}</div>
      </div>
      <div class="ops-kpi-card tone-muted">
        <div class="ops-kpi-label">{{ txt.kpiOffSale }}</div>
        <div class="ops-kpi-value">{{ kpi.offSaleDishes }}</div>
        <div class="ops-kpi-tip">{{ txt.kpiOffSaleTip }}</div>
      </div>
      <div class="ops-kpi-card tone-info">
        <div class="ops-kpi-label">{{ txt.kpiRunningContent }}</div>
        <div class="ops-kpi-value">{{ kpi.runningContent }}</div>
        <div class="ops-kpi-tip">{{ txt.kpiRunningContentTip }}</div>
      </div>
    </div>

    <div class="ops-grid">
      <section class="panel ops-panel">
        <div class="ops-panel-head">
          <h3>{{ txt.todoTitle }}</h3>
          <span class="card-meta">{{ txt.todoMeta }}</span>
        </div>
        <div class="ops-todo-list">
          <article v-for="item in todoList" :key="item.title" class="ops-todo-item">
            <div>
              <div class="ops-todo-title">{{ item.title }}</div>
              <div class="card-meta">{{ item.desc }}</div>
            </div>
            <div class="ops-todo-side">
              <strong>{{ item.count }}</strong>
              <RouterLink class="button sm ghost" :to="item.to">{{ txt.handleNow }}</RouterLink>
            </div>
          </article>
          <div v-if="!todoList.length" class="ops-empty">{{ txt.todoEmpty }}</div>
        </div>
      </section>

      <section class="panel ops-panel">
        <div class="ops-panel-head">
          <h3>{{ txt.statusPanelTitle }}</h3>
          <span class="card-meta">{{ txt.statusPanelMeta }}</span>
        </div>
        <div class="ops-status-list">
          <div v-for="row in orderStatusRows" :key="row.key" class="ops-status-item">
            <div class="ops-status-top">
              <span>{{ row.label }}</span>
              <strong>{{ row.count }}</strong>
            </div>
            <div class="ops-progress">
              <div class="ops-progress-fill" :style="{ width: `${row.ratio}%` }"></div>
            </div>
          </div>
        </div>
      </section>
    </div>

    <div class="ops-grid">
      <section class="panel ops-panel">
        <div class="ops-panel-head">
          <h3>{{ txt.stockTitle }}</h3>
          <RouterLink class="button sm ghost" to="/admin/menu">{{ txt.toMenuManage }}</RouterLink>
        </div>
        <div class="ops-stock-list">
          <article v-for="dish in lowStockList" :key="dish.id" class="ops-stock-item">
            <div class="ops-stock-name">{{ dish.name }}</div>
            <div class="ops-stock-side">
              <span class="card-meta">{{ txt.stockPrefix }} {{ Number(dish.stock || 0) }}</span>
              <span class="badge" :class="Number(dish.stock || 0) === 0 ? 'danger' : 'warn'">
                {{ Number(dish.stock || 0) === 0 ? txt.soldOut : txt.lowStock }}
              </span>
            </div>
          </article>
          <div v-if="!lowStockList.length" class="ops-empty">{{ txt.stockEmpty }}</div>
        </div>
      </section>

      <section class="panel ops-panel">
        <div class="ops-panel-head">
          <h3>{{ txt.contentTitle }}</h3>
          <RouterLink class="button sm ghost" to="/admin/content">{{ txt.toContentManage }}</RouterLink>
        </div>
        <div class="ops-content-summary">
          <div class="ops-content-item">
            <span>{{ txt.contentRunning }}</span>
            <strong>{{ contentStats.running }}</strong>
          </div>
          <div class="ops-content-item">
            <span>{{ txt.contentUpcoming }}</span>
            <strong>{{ contentStats.upcoming }}</strong>
          </div>
          <div class="ops-content-item">
            <span>{{ txt.contentExpired }}</span>
            <strong>{{ contentStats.expired }}</strong>
          </div>
          <div class="ops-content-item">
            <span>{{ txt.contentInactive }}</span>
            <strong>{{ contentStats.inactive }}</strong>
          </div>
        </div>

        <div class="ops-content-timeline">
          <article v-for="item in upcomingContents" :key="`upcoming-${item.id}`" class="ops-content-line">
            <div class="ops-content-line-tag warn">{{ txt.tagUpcoming }}</div>
            <div class="ops-content-line-main">
              <strong>{{ item.title || txt.untitled }}</strong>
              <span class="card-meta">{{ formatTime(item.startAt) }}</span>
            </div>
          </article>
          <article v-for="item in expiredActiveContents" :key="`expired-${item.id}`" class="ops-content-line">
            <div class="ops-content-line-tag danger">{{ txt.tagExpired }}</div>
            <div class="ops-content-line-main">
              <strong>{{ item.title || txt.untitled }}</strong>
              <span class="card-meta">{{ formatTime(item.endAt) }}</span>
            </div>
          </article>
          <div v-if="!upcomingContents.length && !expiredActiveContents.length" class="ops-empty">
            {{ txt.contentEmpty }}
          </div>
        </div>
      </section>
    </div>

    <div class="ops-grid">
      <section class="panel ops-panel">
        <div class="ops-panel-head">
          <h3>{{ txt.recentOrdersTitle }}</h3>
          <RouterLink class="button sm ghost" to="/admin/orders">{{ txt.viewAll }}</RouterLink>
        </div>
        <div class="ops-order-table-wrap">
          <table class="table ops-order-table">
            <thead>
              <tr>
                <th>{{ txt.colOrderNo }}</th>
                <th>{{ txt.colStatus }}</th>
                <th>{{ txt.colDiningType }}</th>
                <th>{{ txt.colCreatedAt }}</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="order in recentOrders" :key="order.id">
                <td>{{ order.orderNo }}</td>
                <td>
                  <span class="status-tag" :class="statusClass(order.status)">
                    {{ statusText(order.status) }}
                  </span>
                </td>
                <td>{{ diningTypeText(order.diningType) }}</td>
                <td>{{ formatTime(order.createdAt || order.createTime) }}</td>
              </tr>
              <tr v-if="!recentOrders.length">
                <td colspan="4" class="ops-empty-cell">{{ txt.noOrderData }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section class="panel ops-panel">
        <div class="ops-panel-head">
          <h3>{{ txt.recentUsersTitle }}</h3>
          <RouterLink class="button sm ghost" to="/admin/users">{{ txt.toUserManage }}</RouterLink>
        </div>
        <div class="ops-user-list">
          <article v-for="user in recentUsers" :key="user.id" class="ops-user-item">
            <div class="ops-user-avatar">{{ userDisplayName(user).slice(0, 1) }}</div>
            <div class="ops-user-main">
              <strong>{{ userDisplayName(user) }}</strong>
              <span class="card-meta">{{ user.phone || user.email || txt.noContact }}</span>
            </div>
            <div class="card-meta">{{ formatTime(user.createdAt) }}</div>
          </article>
          <div v-if="!recentUsers.length" class="ops-empty">{{ txt.noRecentUsers }}</div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { adminContent, adminDishes, adminOrders, adminStores, adminUsers } from '../../services/api'

const txt = {
  title: '\u8fd0\u8425\u603b\u89c8',
  subtitle: '\u805a\u7126\u5c65\u7ea6\u3001\u5e93\u5b58\u3001\u5185\u5bb9\u6295\u653e\u4e0e\u7528\u6237\u52a8\u6001\uff0c\u907f\u514d\u548c\u9500\u552e\u7edf\u8ba1\u91cd\u590d\u3002',
  allStores: '\u5168\u90e8\u95e8\u5e97',
  refreshing: '\u5237\u65b0\u4e2d...',
  refresh: '\u5237\u65b0',
  updatedAt: '\u6700\u8fd1\u5237\u65b0\uff1a',
  kpiPending: '\u5f85\u5904\u7406\u8ba2\u5355',
  kpiPendingTip: '\u5df2\u652f\u4ed8 / \u5236\u4f5c\u4e2d / \u914d\u9001\u4e2d / \u5f85\u53d6\u9910',
  kpiTodayOrders: '\u4eca\u65e5\u65b0\u8ba2\u5355',
  kpiTodayOrdersTip: '\u6309\u4e0b\u5355\u65f6\u95f4\u7edf\u8ba1',
  kpiTodayUsers: '\u4eca\u65e5\u65b0\u589e\u7528\u6237',
  kpiTodayUsersTip: '\u6309\u6ce8\u518c\u65f6\u95f4\u7edf\u8ba1',
  kpiActiveUsers: '\u5f53\u524d\u6d3b\u8dc3\u7528\u6237',
  kpiActiveUsersTip: '\u72b6\u6001\u4e3a ACTIVE',
  kpiLowStock: '\u4f4e\u5e93\u5b58\u83dc\u54c1',
  kpiLowStockTip: '\u5e93\u5b58 1~10 \u4efd',
  kpiSoldOut: '\u552e\u7f44\u83dc\u54c1',
  kpiSoldOutTip: '\u5e93\u5b58\u4e3a 0 \u4e14\u5728\u552e',
  kpiOffSale: '\u4e0b\u67b6\u83dc\u54c1',
  kpiOffSaleTip: '\u72b6\u6001\u4e3a OFF_SALE',
  kpiRunningContent: '\u8fdb\u884c\u4e2d\u6d3b\u52a8',
  kpiRunningContentTip: '\u5df2\u53d1\u5e03\u4e14\u5728\u6709\u6548\u671f\u5185',
  todoTitle: '\u8fd0\u8425\u5f85\u529e',
  todoMeta: '\u6309\u98ce\u9669\u4f18\u5148\u7ea7',
  handleNow: '\u53bb\u5904\u7406',
  todoEmpty: '\u5f53\u524d\u6ca1\u6709\u5f85\u529e\u98ce\u9669\u9879\u3002',
  statusPanelTitle: '\u8ba2\u5355\u72b6\u6001\u5206\u5e03',
  statusPanelMeta: '\u4ec5\u7528\u4e8e\u5c65\u7ea6\u76d1\u63a7',
  stockTitle: '\u5e93\u5b58\u9884\u8b66',
  toMenuManage: '\u83dc\u54c1\u7ba1\u7406',
  stockPrefix: '\u5e93\u5b58',
  soldOut: '\u5df2\u552e\u7f44',
  lowStock: '\u4f4e\u5e93\u5b58',
  stockEmpty: '\u5f53\u524d\u6ca1\u6709\u4f4e\u5e93\u5b58\u83dc\u54c1\u3002',
  contentTitle: '\u5185\u5bb9\u6392\u671f\u63d0\u9192',
  toContentManage: '\u5185\u5bb9\u7ba1\u7406',
  contentRunning: '\u8fdb\u884c\u4e2d',
  contentUpcoming: '\u5373\u5c06\u5f00\u59cb\uff083\u5929\uff09',
  contentExpired: '\u5df2\u8fc7\u671f\u672a\u4e0b\u7ebf',
  contentInactive: '\u8349\u7a3f/\u505c\u7528',
  tagUpcoming: '\u5373\u5c06\u5f00\u59cb',
  tagExpired: '\u5df2\u8fc7\u671f',
  untitled: '\u672a\u547d\u540d\u5185\u5bb9',
  contentEmpty: '\u5f53\u524d\u6ca1\u6709\u6392\u671f\u98ce\u9669\u9879\u3002',
  recentOrdersTitle: '\u6700\u8fd1\u8ba2\u5355\u52a8\u6001',
  viewAll: '\u67e5\u770b\u5168\u90e8',
  colOrderNo: '\u8ba2\u5355\u53f7',
  colStatus: '\u72b6\u6001',
  colDiningType: '\u5c31\u9910\u65b9\u5f0f',
  colCreatedAt: '\u4e0b\u5355\u65f6\u95f4',
  noOrderData: '\u6682\u65e0\u8ba2\u5355\u6570\u636e',
  recentUsersTitle: '\u6700\u8fd1\u65b0\u589e\u7528\u6237',
  toUserManage: '\u7528\u6237\u7ba1\u7406',
  noContact: '\u672a\u586b\u5199\u8054\u7cfb\u65b9\u5f0f',
  noRecentUsers: '\u6682\u65e0\u65b0\u589e\u7528\u6237',
  unknownUser: '\u533f\u540d\u7528\u6237',
  statusCreated: '\u5f85\u652f\u4ed8',
  statusPaid: '\u5df2\u652f\u4ed8',
  statusCooking: '\u5236\u4f5c\u4e2d',
  statusDelivering: '\u914d\u9001\u4e2d',
  statusReady: '\u5f85\u53d6\u9910',
  statusCompleted: '\u5df2\u5b8c\u6210',
  statusCancelled: '\u5df2\u53d6\u6d88',
  diningIn: '\u5802\u98df',
  diningTakeOut: '\u5916\u5e26',
  diningDelivery: '\u5916\u5356',
  todoBacklogTitle: '\u5f85\u5904\u7406\u8ba2\u5355\u79ef\u538b',
  todoBacklogDesc: '\u8bf7\u4f18\u5148\u5904\u7406\u5df2\u652f\u4ed8\u6216\u5c65\u7ea6\u4e2d\u7684\u8ba2\u5355\uff0c\u907f\u514d\u8d85\u65f6\u3002',
  todoStockTitle: '\u5e93\u5b58\u7d27\u5f20',
  todoStockDesc: '\u4f4e\u5e93\u5b58\u548c\u552e\u7f44\u83dc\u54c1\u9700\u8981\u53ca\u65f6\u8865\u8d27\u6216\u4e0b\u67b6\u3002',
  todoExpiredTitle: '\u8fc7\u671f\u5185\u5bb9\u672a\u4e0b\u7ebf',
  todoExpiredDesc: '\u8bf7\u68c0\u67e5\u6d3b\u52a8\u6709\u6548\u671f\uff0c\u907f\u514d\u5c55\u793a\u5931\u6548\u4fe1\u606f\u3002',
  todoUpcomingTitle: '\u6d3b\u52a8\u5373\u5c06\u5f00\u59cb',
  todoUpcomingDesc: '\u5efa\u8bae\u63d0\u524d\u786e\u8ba4\u7d20\u6750\u4e0e\u95e8\u5e97\u6295\u653e\u8ba1\u5212\u3002',
  apiErrorSuffix: '\uff08\u63a5\u53e3\u5f02\u5e38\uff09'
}

const loading = ref(false)
const updatedAt = ref('')
const stores = ref([])
const storeId = ref(localStorage.getItem('currentStoreId') || '')

const allOrders = ref([])
const recentOrders = ref([])
const users = ref([])
const dishes = ref([])
const contents = ref([])

const kpi = reactive({
  pendingOrders: 0,
  todayOrders: 0,
  todayUsers: 0,
  activeUsers: 0,
  lowStockDishes: 0,
  soldOutDishes: 0,
  offSaleDishes: 0,
  runningContent: 0
})

const contentStats = reactive({
  running: 0,
  upcoming: 0,
  expired: 0,
  inactive: 0
})

const orderStatusMeta = [
  { key: 'CREATED', label: txt.statusCreated },
  { key: 'PAID', label: txt.statusPaid },
  { key: 'COOKING', label: txt.statusCooking },
  { key: 'DELIVERING', label: txt.statusDelivering },
  { key: 'READY', label: txt.statusReady },
  { key: 'COMPLETED', label: txt.statusCompleted },
  { key: 'CANCELLED', label: txt.statusCancelled }
]

const statusClass = (status) => `status-${String(status || '').toLowerCase()}`

const statusText = (status) => {
  const map = {
    CREATED: txt.statusCreated,
    PAID: txt.statusPaid,
    COOKING: txt.statusCooking,
    DELIVERING: txt.statusDelivering,
    READY: txt.statusReady,
    COMPLETED: txt.statusCompleted,
    CANCELLED: txt.statusCancelled
  }
  return map[status] || status || '-'
}

const diningTypeText = (type) => {
  const map = {
    DINE_IN: txt.diningIn,
    TAKE_OUT: txt.diningTakeOut,
    DELIVERY: txt.diningDelivery
  }
  return map[type] || type || '-'
}

const toDate = (value) => {
  if (!value) return null
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? null : date
}

const formatTime = (value) => {
  const date = toDate(value)
  if (!date) return '-'
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const hh = String(date.getHours()).padStart(2, '0')
  const mm = String(date.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${d} ${hh}:${mm}`
}

const nowTime = () => {
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  const d = String(now.getDate()).padStart(2, '0')
  const hh = String(now.getHours()).padStart(2, '0')
  const mm = String(now.getMinutes()).padStart(2, '0')
  const ss = String(now.getSeconds()).padStart(2, '0')
  return `${y}-${m}-${d} ${hh}:${mm}:${ss}`
}

const isToday = (value) => {
  const date = toDate(value)
  if (!date) return false
  const now = new Date()
  return (
    date.getFullYear() === now.getFullYear() &&
    date.getMonth() === now.getMonth() &&
    date.getDate() === now.getDate()
  )
}

const isContentRunning = (item, nowTs) => {
  if (item.status !== 'ACTIVE') return false
  const start = toDate(item.startAt)?.getTime() ?? 0
  const end = toDate(item.endAt)?.getTime() ?? Number.POSITIVE_INFINITY
  return start <= nowTs && nowTs <= end
}

const upcomingContents = computed(() => {
  const nowTs = Date.now()
  const limitTs = nowTs + 3 * 24 * 60 * 60 * 1000
  return contents.value
    .filter((item) => {
      if (item.status !== 'ACTIVE') return false
      const start = toDate(item.startAt)?.getTime()
      return start && start > nowTs && start <= limitTs
    })
    .sort((a, b) => (toDate(a.startAt)?.getTime() || 0) - (toDate(b.startAt)?.getTime() || 0))
    .slice(0, 4)
})

const expiredActiveContents = computed(() => {
  const nowTs = Date.now()
  return contents.value
    .filter((item) => {
      if (item.status !== 'ACTIVE') return false
      const end = toDate(item.endAt)?.getTime()
      return !!end && end < nowTs
    })
    .sort((a, b) => (toDate(b.endAt)?.getTime() || 0) - (toDate(a.endAt)?.getTime() || 0))
    .slice(0, 4)
})

const lowStockList = computed(() => {
  return dishes.value
    .filter((dish) => dish.status !== 'OFF_SALE' && Number(dish.stock || 0) <= 10)
    .sort((a, b) => Number(a.stock || 0) - Number(b.stock || 0))
    .slice(0, 8)
})

const recentUsers = computed(() => {
  return [...users.value]
    .sort((a, b) => (toDate(b.createdAt)?.getTime() || 0) - (toDate(a.createdAt)?.getTime() || 0))
    .slice(0, 8)
})

const orderStatusRows = computed(() => {
  const countMap = allOrders.value.reduce((acc, item) => {
    const key = item.status || 'UNKNOWN'
    acc[key] = (acc[key] || 0) + 1
    return acc
  }, {})
  const total = allOrders.value.length || 1
  return orderStatusMeta.map((meta) => {
    const count = countMap[meta.key] || 0
    return {
      ...meta,
      count,
      ratio: Math.round((count / total) * 100)
    }
  })
})

const todoList = computed(() => {
  const list = []
  if (kpi.pendingOrders > 0) {
    list.push({
      title: txt.todoBacklogTitle,
      desc: txt.todoBacklogDesc,
      count: kpi.pendingOrders,
      to: '/admin/orders'
    })
  }
  if (kpi.lowStockDishes > 0 || kpi.soldOutDishes > 0) {
    list.push({
      title: txt.todoStockTitle,
      desc: txt.todoStockDesc,
      count: kpi.lowStockDishes + kpi.soldOutDishes,
      to: '/admin/menu'
    })
  }
  if (contentStats.expired > 0) {
    list.push({
      title: txt.todoExpiredTitle,
      desc: txt.todoExpiredDesc,
      count: contentStats.expired,
      to: '/admin/content'
    })
  }
  if (contentStats.upcoming > 0) {
    list.push({
      title: txt.todoUpcomingTitle,
      desc: txt.todoUpcomingDesc,
      count: contentStats.upcoming,
      to: '/admin/content'
    })
  }
  return list
})

const userDisplayName = (user) => user.nickname || user.username || txt.unknownUser

const calculateOverview = () => {
  const pendingStatuses = new Set(['PAID', 'COOKING', 'DELIVERING', 'READY'])

  kpi.pendingOrders = allOrders.value.filter((item) => pendingStatuses.has(item.status)).length
  kpi.todayOrders = allOrders.value.filter((item) => isToday(item.createdAt || item.createTime)).length
  kpi.todayUsers = users.value.filter((item) => isToday(item.createdAt)).length
  kpi.activeUsers = users.value.filter((item) => !item.status || item.status === 'ACTIVE').length
  kpi.lowStockDishes = dishes.value.filter((dish) => {
    const stock = Number(dish.stock || 0)
    return dish.status !== 'OFF_SALE' && stock > 0 && stock <= 10
  }).length
  kpi.soldOutDishes = dishes.value.filter((dish) => dish.status !== 'OFF_SALE' && Number(dish.stock || 0) === 0).length
  kpi.offSaleDishes = dishes.value.filter((dish) => dish.status === 'OFF_SALE').length

  const nowTs = Date.now()
  const limitTs = nowTs + 3 * 24 * 60 * 60 * 1000
  contentStats.running = contents.value.filter((item) => isContentRunning(item, nowTs)).length
  contentStats.upcoming = contents.value.filter((item) => {
    if (item.status !== 'ACTIVE') return false
    const start = toDate(item.startAt)?.getTime()
    return !!start && start > nowTs && start <= limitTs
  }).length
  contentStats.expired = contents.value.filter((item) => {
    if (item.status !== 'ACTIVE') return false
    const end = toDate(item.endAt)?.getTime()
    return !!end && end < nowTs
  }).length
  contentStats.inactive = contents.value.filter((item) => item.status !== 'ACTIVE').length

  kpi.runningContent = contentStats.running
}

const loadStores = async () => {
  try {
    const { data } = await adminStores()
    stores.value = data.data?.records || data.data || []
  } catch {
    stores.value = []
  }
}

const refreshData = async () => {
  loading.value = true
  try {
    const orderParams = { page: 1, size: 500 }
    const dishParams = { page: 1, size: 1000 }
    if (storeId.value) {
      orderParams.storeId = Number(storeId.value)
      dishParams.storeId = Number(storeId.value)
    }

    const [{ data: ordersRes }, { data: usersRes }, { data: dishesRes }, { data: contentRes }] = await Promise.all([
      adminOrders(orderParams),
      adminUsers({ page: 1, size: 300 }),
      adminDishes(dishParams),
      adminContent({ page: 1, size: 300 })
    ])

    allOrders.value = ordersRes.data?.records || []
    recentOrders.value = [...allOrders.value].slice(0, 8)
    users.value = usersRes.data?.records || []
    dishes.value = dishesRes.data?.records || []
    contents.value = contentRes.data?.records || []

    calculateOverview()
    updatedAt.value = nowTime()
  } catch {
    allOrders.value = []
    recentOrders.value = []
    users.value = []
    dishes.value = []
    contents.value = []
    calculateOverview()
    updatedAt.value = `${nowTime()}${txt.apiErrorSuffix}`
  } finally {
    loading.value = false
  }
}

const handleStoreChange = () => {
  if (storeId.value) {
    localStorage.setItem('currentStoreId', storeId.value)
  }
  refreshData()
}

onMounted(async () => {
  await loadStores()
  await refreshData()
})
</script>
