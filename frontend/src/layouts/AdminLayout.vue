<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="brand" style="margin-bottom: 18px;">
        <span class="brand-mark"></span>
        <span>{{ txt.brand }}</span>
      </div>
      <RouterLink class="nav-link" to="/admin">{{ txt.dashboard }}</RouterLink>
      <RouterLink class="nav-link" to="/admin/sales">{{ txt.sales }}</RouterLink>
      <RouterLink v-if="isAdmin" class="nav-link" to="/admin/stores">{{ txt.stores }}</RouterLink>
      <RouterLink class="nav-link" to="/admin/menu">{{ txt.menu }}</RouterLink>
      <RouterLink class="nav-link" to="/admin/combos">{{ txt.combos }}</RouterLink>
      <RouterLink class="nav-link" to="/admin/orders">{{ txt.orders }}</RouterLink>
      <RouterLink class="nav-link" to="/admin/content">{{ txt.content }}</RouterLink>
      <RouterLink v-if="isAdmin" class="nav-link" to="/admin/users">{{ txt.users }}</RouterLink>
    </aside>

    <section class="admin-main">
      <RouterView />
      <div class="page-back-float admin-back-float">
        <button class="button ghost page-back-btn" @click="goFront">{{ txt.backToFront }}</button>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { RouterLink, RouterView, useRouter } from 'vue-router'

const router = useRouter()
const isAdmin = computed(() => localStorage.getItem('role') === 'ADMIN')

const txt = {
  brand: '粤味轩·后台',
  dashboard: '数据总览',
  sales: '销售统计',
  stores: '门店管理',
  menu: '菜单管理',
  combos: '套餐管理',
  orders: '订单管理',
  content: '内容管理',
  users: '用户管理',
  backToFront: '返回前台'
}

const goFront = () => {
  router.push('/')
}
</script>
