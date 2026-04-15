<template>
  <section class="section">
    <h2 class="section-title">菜单浏览</h2>
    <p class="section-subtitle">精选地道粤菜，按分类快速筛选。</p>

    <div class="panel" style="margin-bottom: 24px;">
      <div class="grid" style="grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));">
        <div>
          <label class="card-meta">关键词</label>
          <input v-model="filters.keyword" class="input" placeholder="请输入菜品名称" />
        </div>
        <div>
          <label class="card-meta">分类</label>
          <select v-model="filters.categoryId" class="input">
            <option value="">全部</option>
            <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
          </select>
        </div>
        <div>
          <label class="card-meta">排序</label>
          <select v-model="filters.sortBy" class="input">
            <option value="">无</option>
            <option value="price">价格升序</option>
            <option value="sold">销量优先</option>
            <option value="new">最新上架</option>
          </select>
        </div>
      </div>
      <div class="hero-actions" style="margin-top: 10px;">
        <button class="button primary" @click="loadDishes">应用筛选</button>
        <button class="button ghost" @click="resetFilters">重置</button>
      </div>
    </div>

    <div class="grid">
      <div v-for="dish in dishes" :key="dish.id" class="card">
        <img v-if="dish.imageUrl" :src="resolveAssetUrl(dish.imageUrl)" :alt="dish.name" class="card-image" />
        <div class="badge" v-if="dish.recommendFlag">推荐</div>
        <div class="card-title">{{ dish.name }}</div>
        <div class="card-meta">{{ dish.description || '门店精选菜品' }}</div>
        <div class="card-price">¥ {{ dish.price }}</div>
        <RouterLink class="button ghost" :to="`/menu/${dish.id}`">查看详情</RouterLink>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { fetchCategories, fetchDishes, resolveAssetUrl } from '../services/api'

const route = useRoute()
const categories = ref([])
const dishes = ref([])
const filters = reactive({
  keyword: '',
  categoryId: '',
  sortBy: ''
})

const loadCategories = async () => {
  try {
    const { data } = await fetchCategories()
    categories.value = data.data || []
  } catch {
    categories.value = []
  }
}

const loadDishes = async () => {
  try {
    const { data } = await fetchDishes({
      page: 1,
      size: 1000,
      keyword: filters.keyword || undefined,
      categoryId: filters.categoryId || undefined,
      sortBy: filters.sortBy || undefined
    })
    dishes.value = data.data?.records || []
  } catch {
    dishes.value = []
  }
}

const resetFilters = () => {
  filters.keyword = ''
  filters.categoryId = ''
  filters.sortBy = ''
  loadDishes()
}

const syncFiltersFromRoute = () => {
  filters.keyword = typeof route.query.keyword === 'string' ? route.query.keyword : ''
  filters.categoryId = typeof route.query.categoryId === 'string' ? route.query.categoryId : ''
  filters.sortBy = typeof route.query.sortBy === 'string' ? route.query.sortBy : ''
}

onMounted(() => {
  syncFiltersFromRoute()
  loadCategories()
  loadDishes()
  window.addEventListener('store-changed', loadDishes)
})

onUnmounted(() => {
  window.removeEventListener('store-changed', loadDishes)
})

watch(
  () => route.query,
  () => {
    syncFiltersFromRoute()
    loadDishes()
  }
)
</script>
