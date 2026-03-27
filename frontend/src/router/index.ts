import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import AppShell from '@/components/AppShell.vue'
import LoginView from '@/views/LoginView.vue'
import CustomerListView from '@/views/CustomerListView.vue'
import CustomerFormView from '@/views/CustomerFormView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', name: 'login', component: LoginView, meta: { public: true } },
    {
      path: '/',
      component: AppShell,
      children: [
        { path: '', redirect: { name: 'customers' } },
        { path: 'customers', name: 'customers', component: CustomerListView },
        { path: 'customers/new', name: 'customer-new', component: CustomerFormView },
        { path: 'customers/:id/edit', name: 'customer-edit', component: CustomerFormView, props: true },
      ],
    },
  ],
})

router.beforeEach((to, _from, next) => {
  const auth = useAuthStore()
  if (to.meta.public) {
    next()
    return
  }
  if (!auth.token) {
    next({ name: 'login', query: { redirect: to.fullPath } })
    return
  }
  next()
})

export default router
