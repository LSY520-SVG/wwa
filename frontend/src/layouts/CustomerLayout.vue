<template>
  <div>
    <header class="site-header">
      <nav class="navbar">
        <div class="brand-stack" @click.stop>
          <div class="brand">
            <span class="brand-mark"></span>
            <span>粤味轩</span>
          </div>
          <div v-if="sortedStores.length" class="store-switch-wrap">
            <button
              class="store-current-btn"
              :class="{ open: showStorePanel }"
              type="button"
              @click="toggleStorePanel"
            >
              <span class="store-current-main">{{ currentStore?.shortName || '请选择门店' }}</span>
              <span class="store-current-meta">
                <span>{{ currentStoreDistanceText }}</span>
                <span class="store-current-sep">·</span>
                <span>切换门店</span>
              </span>
              <span class="store-current-address">
                {{ currentStore?.address || '暂无地址信息' }}
              </span>
            </button>
            <div v-if="showStorePanel" class="store-panel">
              <div class="store-panel-title">
                <span>切换门店</span>
                <span class="store-panel-tip">{{ locationTip }}</span>
              </div>
              <div v-if="currentStore" class="store-panel-current">
                <div class="store-panel-current-name">
                  <span>{{ currentStore.shortName }}</span>
                  <span class="store-panel-current-distance">{{ currentStoreDistanceText }}</span>
                </div>
                <div class="store-panel-current-line">地址：{{ currentStore.address || '暂无地址信息' }}</div>
                <div class="store-panel-current-line">电话：{{ getStorePhone(currentStore) }}</div>
                <div class="store-panel-current-line">营业时间：{{ getStoreHours(currentStore) }}</div>
              </div>
              <button
                v-for="store in sortedStores"
                :key="store.id"
                type="button"
                class="store-item-btn"
                :class="{ active: String(store.id) === String(currentStoreId) }"
                @click="selectStore(store)"
              >
                <div class="store-item-top">
                  <span class="store-item-name">{{ store.shortName }}</span>
                  <span class="store-item-distance">{{ formatDistance(store.distanceKm) }}</span>
                </div>
                <div class="store-item-bottom">
                  <span class="store-item-address">{{ store.address || '暂无地址' }}</span>
                  <span v-if="String(store.id) === String(currentStoreId)" class="store-item-badge">当前</span>
                </div>
                <div class="store-item-extra">
                  <span>电话：{{ getStorePhone(store) }}</span>
                  <span>营业时间：{{ getStoreHours(store) }}</span>
                </div>
              </button>
            </div>
          </div>
        </div>

        <div class="nav-links">
          <RouterLink class="nav-link" to="/">首页</RouterLink>
          <RouterLink class="nav-link" to="/menu">菜单</RouterLink>
          <RouterLink v-if="isLoggedIn" class="nav-link" to="/cart">购物车</RouterLink>
          <RouterLink v-if="isLoggedIn" class="nav-link" to="/orders">订单</RouterLink>
          <RouterLink v-if="isLoggedIn" class="nav-link" to="/profile">个人中心</RouterLink>
          <RouterLink
            v-if="isLoggedIn && isAdmin"
            class="nav-link"
            to="/admin"
            style="color: var(--primary); font-weight: 700;"
          >
            后台管理
          </RouterLink>
        </div>

        <div class="nav-actions">
          <template v-if="isLoggedIn">
            <RouterLink class="nav-user" to="/profile">
              <span class="nav-avatar">
                <img v-if="avatarUrl" :src="avatarUrl" alt="avatar" />
                <span v-else>{{ displayName.slice(0, 1) }}</span>
              </span>
              <span>欢迎，{{ displayName }}</span>
            </RouterLink>
            <button class="button ghost" @click="logout">退出</button>
          </template>
          <RouterLink v-else class="button primary" to="/login">登录</RouterLink>
        </div>
      </nav>
    </header>

    <main>
      <RouterView />
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { fetchStores, resolveAssetUrl } from '../services/api'

const router = useRouter()
const isLoggedIn = ref(false)
const isAdmin = ref(false)
const nickname = ref('用户')
const displayName = ref('用户')
const avatarUrl = ref('')
const stores = ref([])
const currentStoreId = ref(localStorage.getItem('currentStoreId') || '')
const userPosition = ref(null)
const locationTip = ref('未开启定位')
const showStorePanel = ref(false)

// 先用区级坐标做估算，后端补经纬度后会自动使用真实坐标。
const DISTRICT_COORDS = [
  { keyword: '天河', lat: 23.1291, lng: 113.361 },
  { keyword: '越秀', lat: 23.1256, lng: 113.273 },
  { keyword: '海珠', lat: 23.0905, lng: 113.3172 },
  { keyword: '荔湾', lat: 23.1249, lng: 113.2442 },
  { keyword: '白云', lat: 23.1623, lng: 113.2732 },
  { keyword: '番禺', lat: 22.9377, lng: 113.3841 },
  { keyword: '黄埔', lat: 23.1023, lng: 113.4508 },
  { keyword: '南沙', lat: 22.8055, lng: 113.5252 }
]

const syncAuth = () => {
  const token = localStorage.getItem('token')
  isLoggedIn.value = !!token
  isAdmin.value = ['ADMIN', 'STORE_ADMIN'].includes(localStorage.getItem('role') || '')
  nickname.value = localStorage.getItem('nickname') || '用户'
  displayName.value = localStorage.getItem('username') || nickname.value
  avatarUrl.value = resolveAssetUrl(localStorage.getItem('avatarUrl') || '')
}

const extractCoords = (store) => {
  const lat = Number(store?.latitude ?? store?.lat)
  const lng = Number(store?.longitude ?? store?.lng)
  if (Number.isFinite(lat) && Number.isFinite(lng) && Math.abs(lat) <= 90 && Math.abs(lng) <= 180) {
    return { lat, lng, source: 'store' }
  }

  const address = String(store?.address || '')
  const matched = DISTRICT_COORDS.find((item) => address.includes(item.keyword))
  if (matched) {
    return { lat: matched.lat, lng: matched.lng, source: 'district' }
  }
  return null
}

const toRadians = (value) => (value * Math.PI) / 180

const calcDistanceKm = (from, to) => {
  if (!from || !to) return null
  const earthKm = 6371
  const dLat = toRadians(to.lat - from.lat)
  const dLng = toRadians(to.lng - from.lng)
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(toRadians(from.lat)) * Math.cos(toRadians(to.lat)) * Math.sin(dLng / 2) ** 2
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
  return Number((earthKm * c).toFixed(2))
}

const inferDistrictName = (store) => {
  const address = String(store?.address || '')
  const matched = DISTRICT_COORDS.find((item) => address.includes(item.keyword))
  if (matched) return matched.keyword

  const raw = String(store?.name || '').trim()
  if (raw.includes('天河')) return '天河'
  if (raw.includes('海珠')) return '海珠'
  if (raw.includes('越秀')) return '越秀'
  if (raw.includes('番禺')) return '番禺'
  if (raw.includes('白云')) return '白云'
  if (raw.includes('黄埔')) return '黄埔'
  if (raw.includes('荔湾')) return '荔湾'
  if (raw.includes('南沙')) return '南沙'
  return ''
}

const formatShortName = (store, index, total) => {
  const raw = String(store?.name || '').trim()
  const district = inferDistrictName(store)
  if (raw.includes('总店')) return `${district || '主'}总店`
  if (raw.includes('分店')) return `${district || '精选'}分店`
  if (index === 0) return `${district || '主'}总店`
  if (total <= 2 && index === 1) return `${district || '精选'}分店`
  return `${district || '精选'}分店${index}`
}

const enhancedStores = computed(() => {
  const total = stores.value.length
  return stores.value.map((store, index) => {
    const coords = extractCoords(store)
    return {
      ...store,
      shortName: formatShortName(store, index, total),
      coords,
      distanceKm: userPosition.value ? calcDistanceKm(userPosition.value, coords) : null
    }
  })
})

const sortedStores = computed(() =>
  [...enhancedStores.value].sort((a, b) => {
    const ad = a.distanceKm
    const bd = b.distanceKm
    if (ad == null && bd == null) return Number(a.id || 0) - Number(b.id || 0)
    if (ad == null) return 1
    if (bd == null) return -1
    return ad - bd
  })
)

const currentStore = computed(() => {
  if (!sortedStores.value.length) return null
  return (
    sortedStores.value.find((item) => String(item.id) === String(currentStoreId.value)) ||
    sortedStores.value[0]
  )
})

const formatDistance = (distanceKm) => {
  if (distanceKm == null) return '距离待配置'
  if (distanceKm < 1) return `${Math.round(distanceKm * 1000)}m`
  return `${distanceKm.toFixed(distanceKm >= 10 ? 0 : 1)}km`
}

const getStorePhone = (store) => store?.phone || '暂无电话'

const getStoreHours = (store) => store?.openHours || store?.businessHours || '10:00 - 22:00'

const currentStoreDistanceText = computed(() => formatDistance(currentStore.value?.distanceKm))

const ensureCurrentStore = () => {
  if (!sortedStores.value.length) return
  if (!sortedStores.value.some((item) => String(item.id) === String(currentStoreId.value))) {
    currentStoreId.value = String(sortedStores.value[0].id)
    localStorage.setItem('currentStoreId', currentStoreId.value)
  }
}

const loadStores = async () => {
  try {
    const res = await fetchStores()
    const data = res?.data?.data
    stores.value = Array.isArray(data) ? data : data?.records || []
    ensureCurrentStore()
  } catch {
    stores.value = []
  }
}

const locateUser = () => {
  if (!navigator.geolocation) {
    locationTip.value = '浏览器不支持定位'
    return
  }

  locationTip.value = '定位中...'
  navigator.geolocation.getCurrentPosition(
    (pos) => {
      userPosition.value = {
        lat: pos.coords.latitude,
        lng: pos.coords.longitude
      }
      locationTip.value = '按距离排序（含区级估算）'
      ensureCurrentStore()
    },
    () => {
      locationTip.value = '未授权定位，按默认顺序'
    },
    { enableHighAccuracy: false, timeout: 5000, maximumAge: 300000 }
  )
}

const toggleStorePanel = () => {
  showStorePanel.value = !showStorePanel.value
}

const selectStore = (store) => {
  currentStoreId.value = String(store.id)
  localStorage.setItem('currentStoreId', currentStoreId.value)
  showStorePanel.value = false
  window.dispatchEvent(new CustomEvent('store-changed', { detail: store }))
}

const handleWindowClick = () => {
  showStorePanel.value = false
}

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('nickname')
  localStorage.removeItem('userId')
  localStorage.removeItem('role')
  localStorage.removeItem('avatarUrl')
  window.dispatchEvent(new Event('auth-changed'))
  router.push('/login')
}

onMounted(() => {
  syncAuth()
  loadStores()
  locateUser()
  window.addEventListener('auth-changed', syncAuth)
  window.addEventListener('click', handleWindowClick)
})

onUnmounted(() => {
  window.removeEventListener('auth-changed', syncAuth)
  window.removeEventListener('click', handleWindowClick)
})
</script>
