import { createRouter, createWebHistory } from 'vue-router'
import RegistryView from '@/views/RegistryView.vue'
import BookingView from '@/views/BookingView.vue'

const routes = [
  {
    path: '/',
    name: 'registry',
    component: RegistryView,
    meta: { title: 'Учёт автостоянка' },
  },
  {
    path: '/booking',
    name: 'booking',
    component: BookingView,
    meta: { title: 'Бронирование мест' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title || 'Автостоянка'
  next()
})

export default router
