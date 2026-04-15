import { createRouter, createWebHistory } from 'vue-router'
import CustomerLayout from '../layouts/CustomerLayout.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import Home from '../pages/Home.vue'
import Menu from '../pages/Menu.vue'
import DishDetail from '../pages/DishDetail.vue'
import ComboDetail from '../pages/ComboDetail.vue'
import Cart from '../pages/Cart.vue'
import Orders from '../pages/Orders.vue'
import Profile from '../pages/Profile.vue'
import Login from '../pages/Login.vue'
import Register from '../pages/Register.vue'
import ForgotPassword from '../pages/ForgotPassword.vue'
import ChangePassword from '../pages/ChangePassword.vue'
import ChangePhone from '../pages/ChangePhone.vue'
import AdminDashboard from '../pages/admin/AdminDashboard.vue'
import AdminSales from '../pages/admin/AdminSales.vue'
import AdminStores from '../pages/admin/AdminStores.vue'
import AdminMenu from '../pages/admin/AdminMenu.vue'
import AdminCombos from '../pages/admin/AdminCombos.vue'
import AdminOrders from '../pages/admin/AdminOrders.vue'
import AdminContent from '../pages/admin/AdminContent.vue'
import AdminUsers from '../pages/admin/AdminUsers.vue'

const routes = [
  {
    path: '/',
    component: CustomerLayout,
    children: [
      { path: '', name: 'home', component: Home },
      { path: 'menu', name: 'menu', component: Menu },
      { path: 'menu/:id', name: 'dish', component: DishDetail },
      { path: 'combo/:id', name: 'combo', component: ComboDetail },
      { path: 'cart', name: 'cart', component: Cart },
      { path: 'orders', name: 'orders', component: Orders },
      { path: 'profile', name: 'profile', component: Profile },
      { path: 'change-password', name: 'change-password', component: ChangePassword },
      { path: 'change-phone', name: 'change-phone', component: ChangePhone }
    ]
  },
  { path: '/login', name: 'login', component: Login },
  { path: '/register', name: 'register', component: Register },
  { path: '/forgot', name: 'forgot', component: ForgotPassword },
  {
    path: '/admin',
    component: AdminLayout,
    children: [
      { path: '', name: 'admin-dashboard', component: AdminDashboard },
      { path: 'sales', name: 'admin-sales', component: AdminSales },
      { path: 'stores', name: 'admin-stores', component: AdminStores },
      { path: 'menu', name: 'admin-menu', component: AdminMenu },
      { path: 'combos', name: 'admin-combos', component: AdminCombos },
      { path: 'orders', name: 'admin-orders', component: AdminOrders },
      { path: 'content', name: 'admin-content', component: AdminContent },
      { path: 'users', name: 'admin-users', component: AdminUsers }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  const guestAllowed = new Set(['home', 'menu', 'dish', 'combo', 'login', 'register', 'forgot'])
  const adminRoles = new Set(['ADMIN', 'STORE_ADMIN'])

  if (token && ['login', 'register', 'forgot'].includes(to.name)) {
    return { name: 'home' }
  }

  if (!token && to.name && !guestAllowed.has(to.name)) {
    return { name: 'login' }
  }

  if (to.path.startsWith('/admin') && !adminRoles.has(role)) {
    return token ? { name: 'home' } : { name: 'login' }
  }

  return true
})

export default router
