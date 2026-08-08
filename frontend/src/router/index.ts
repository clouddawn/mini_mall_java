import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/login',
    component: () => import('../layouts/AuthLayout.vue'),
    children: [{ path: '', component: () => import('../views/Login.vue') }],
  },
  {
    path: '/register',
    component: () => import('../layouts/AuthLayout.vue'),
    children: [{ path: '', component: () => import('../views/Register.vue') }],
  },
  {
    path: '/',
    component: () => import('../layouts/ShopLayout.vue'),
    children: [
      { path: '', component: () => import('../views/Home.vue') },
      { path: 'products', component: () => import('../views/Products.vue') },
      { path: 'products/:slug', component: () => import('../views/ProductDetail.vue') },
      { path: 'cart', component: () => import('../views/Cart.vue'), meta: { requiresAuth: true } },
      { path: 'checkout', component: () => import('../views/Checkout.vue'), meta: { requiresAuth: true } },
      { path: 'orders', component: () => import('../views/Orders.vue'), meta: { requiresAuth: true } },
      { path: 'orders/:id', component: () => import('../views/OrderDetail.vue'), meta: { requiresAuth: true } },
      { path: 'profile', component: () => import('../views/Profile.vue'), meta: { requiresAuth: true } },
    ],
  },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'products', component: () => import('../views/admin/Products.vue') },
      { path: 'products/new', component: () => import('../views/admin/ProductEdit.vue') },
      { path: 'products/:id/edit', component: () => import('../views/admin/ProductEdit.vue') },
      { path: 'categories', component: () => import('../views/admin/Categories.vue') },
      { path: 'categories/new', component: () => import('../views/admin/CategoryEdit.vue') },
      { path: 'categories/:id/edit', component: () => import('../views/admin/CategoryEdit.vue') },
      { path: 'orders', component: () => import('../views/admin/Orders.vue') },
      { path: 'orders/:id', component: () => import('../views/admin/OrderDetail.vue') },
      { path: 'users', component: () => import('../views/admin/Users.vue') },
      { path: 'users/:id', component: () => import('../views/admin/UserDetail.vue') },
    ],
  },
  { path: '/:pathMatch(.*)*', component: () => import('../views/NotFound.vue') },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (!auth.fetched) {
    await auth.fetchMe()
  }
  if (to.meta.requiresAuth && !auth.user) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && auth.user?.role !== 'ADMIN') {
    ElMessage.warning('您没有管理后台权限')
    return { path: '/' }
  }
  return true
})

export default router
