import axios from 'axios'

export const apiBase = import.meta.env.VITE_API_BASE || 'http://localhost:8085'

export const resolveAssetUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  if (path.startsWith('/')) return `${apiBase}${path}`
  return path
}

export const getCurrentStoreId = () => localStorage.getItem('currentStoreId') || '1001'

const withStoreId = (params = {}) => ({
  storeId: getCurrentStoreId(),
  ...params
})

const api = axios.create({
  baseURL: apiBase
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// ──── 认证 ────
export const login = (payload) => api.post('/api/auth/login', payload)
export const register = (payload) => api.post('/api/auth/register', payload)
export const forgotPassword = (payload) => api.post('/api/auth/forgot-password', payload)
export const forgotPasswordCheck = (payload) => api.post('/api/auth/forgot-password/check', payload)

// ──── 用户 ────
export const fetchProfile = () => api.get('/api/users/me')
export const updateProfile = (payload) => api.put('/api/users/me', payload)
export const uploadAvatar = (payload) => api.post('/api/users/avatar', payload)
export const changeMyPassword = (payload) => api.put('/api/users/me/password', payload)
export const changeMyPhone = (payload) => api.put('/api/users/me/phone', payload)

// ──── 分类 & 菜品（公共） ────
export const fetchCategories = () => api.get('/api/categories')
export const fetchDishes = (params) => api.get('/api/dishes', { params: withStoreId(params) })
export const fetchDish = (id) => api.get(`/api/dishes/${id}`)
export const fetchHotDishes = (params) => api.get('/api/dishes/hot', { params: withStoreId(params) })
export const fetchRecommendDishes = (params) => api.get('/api/dishes/recommend', { params: withStoreId(params) })

// ──── 套餐（公共） ────
export const fetchCombos = (params) => api.get('/api/combos', { params: withStoreId(params) })
export const fetchCombo = (id) => api.get(`/api/combos/${id}`)
export const fetchComboItems = (id) => api.get(`/api/combos/${id}/items`)

// ──── 购物车 ────
export const fetchCart = () => api.get('/api/cart', { params: withStoreId() })
export const addCartItem = (payload) => api.post('/api/cart', { storeId: getCurrentStoreId(), ...payload })
export const updateCartItem = (id, payload) => api.put(`/api/cart/${id}`, payload)
export const deleteCartItem = (id) => api.delete(`/api/cart/${id}`)
export const clearCart = () => api.delete('/api/cart', { params: withStoreId() })

// ──── 订单 ────
export const fetchOrders = () => api.get('/api/orders/my', { params: withStoreId() })
export const createOrder = (payload) => api.post('/api/orders', { storeId: getCurrentStoreId(), ...payload })
export const fetchOrderDetail = (id) => api.get(`/api/orders/${id}`)
export const cancelOrder = (id) => api.post(`/api/orders/${id}/cancel`)
export const payOrder = (id) => api.post(`/api/orders/${id}/pay`)
export const completeOrder = (id) => api.post(`/api/orders/${id}/complete`)

// ──── 评论 ────
export const fetchReviews = (params) => api.get('/api/reviews', { params: withStoreId(params) })
export const fetchMyReviews = () => api.get('/api/reviews/my')
export const createReview = (payload) => api.post('/api/reviews', payload)
export const appendReview = (id, payload) => api.post(`/api/reviews/${id}/append`, payload)
export const uploadReviewImage = (payload) => api.post('/api/reviews/upload-image', payload)

// ──── 收藏 ────
export const fetchFavorites = () => api.get('/api/favorites')
export const addFavorite = (payload) => api.post('/api/favorites', payload)
export const deleteFavorite = (id) => api.delete(`/api/favorites/${id}`)

// ──── 公共内容 & 门店 ────
export const fetchContent = (params) => api.get('/api/content', { params })
export const fetchStores = () => api.get('/api/stores')

// ──── 管理端：统计 ────
export const adminStats = () => api.get('/api/admin/stats/summary')
export const adminSalesStats = (params) => api.get('/api/admin/stats/sales', { params })

// ──── 管理端：菜品 ────
export const adminDishes = (params) => api.get('/api/admin/dishes', { params })
export const adminCreateDish = (payload) => api.post('/api/admin/dishes', payload)
export const adminUpdateDish = (id, payload) => api.put(`/api/admin/dishes/${id}`, payload)
export const adminDeleteDish = (id) => api.delete(`/api/admin/dishes/${id}`)

// ──── 管理端：分类 ────
export const adminCategories = () => api.get('/api/admin/categories')
export const adminCreateCategory = (payload) => api.post('/api/admin/categories', payload)
export const adminUpdateCategory = (id, payload) => api.put(`/api/admin/categories/${id}`, payload)
export const adminDeleteCategory = (id) => api.delete(`/api/admin/categories/${id}`)

// ──── 管理端：订单 ────
export const adminOrders = (params) => api.get('/api/admin/orders', { params })
export const adminOrderDetail = (id) => api.get(`/api/admin/orders/${id}`)
export const adminUpdateOrderStatus = (id, payload) => api.put(`/api/admin/orders/${id}/status`, payload)

// ──── 管理端：用户 ────
export const adminUsers = (params) => api.get('/api/admin/users', { params })
export const adminUpdateUserStatus = (id, payload) => api.put(`/api/admin/users/${id}/status`, payload)
export const adminCreateStoreAdmin = (payload) => api.post('/api/admin/users/store-admin', payload)

// ──── 管理端：内容 ────
export const adminContent = (params) => api.get('/api/admin/content', { params })
export const adminCreateContent = (payload) => api.post('/api/admin/content', payload)
export const adminUpdateContent = (id, payload) => api.put(`/api/admin/content/${id}`, payload)
export const adminDeleteContent = (id) => api.delete(`/api/admin/content/${id}`)

// ──── 管理端：门店 ────
export const adminStores = (params) => api.get('/api/admin/stores', { params })
export const adminCreateStore = (payload) => api.post('/api/admin/stores', payload)
export const adminUpdateStore = (id, payload) => api.put(`/api/admin/stores/${id}`, payload)
export const adminDeleteStore = (id) => api.delete(`/api/admin/stores/${id}`)

// ──── 管理端：套餐 ────
export const adminCombos = (params) => api.get('/api/admin/combos', { params })
export const adminCreateCombo = (payload) => api.post('/api/admin/combos', payload)
export const adminUpdateCombo = (id, payload) => api.put(`/api/admin/combos/${id}`, payload)
export const adminDeleteCombo = (id) => api.delete(`/api/admin/combos/${id}`)
export const adminComboItems = (id) => api.get(`/api/admin/combos/${id}/items`)
export const adminReplaceComboItems = (id, payload) => api.post(`/api/admin/combos/${id}/items`, payload)

// ──── 管理端：评论 ────
export const adminReviews = (params) => api.get('/api/admin/reviews', { params })
export const adminUpdateReviewStatus = (id, payload) => api.put(`/api/admin/reviews/${id}/status`, payload)
export const adminDeleteReview = (id) => api.delete(`/api/admin/reviews/${id}`)

export default api
