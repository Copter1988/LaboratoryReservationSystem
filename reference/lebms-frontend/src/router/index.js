import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('../views/login/Login.vue') },
  { path: '/register', component: () => import('../views/login/Register.vue') },
  {
    path: '/',
    component: () => import('../layout/Layout.vue'),
    children: [
      { path: '', redirect: '/equipment' },
      { path: 'equipment', component: () => import('../views/equipment/List.vue') },
      { path: 'equipment/:id', component: () => import('../views/equipment/Detail.vue') },
      { path: 'reservation', component: () => import('../views/reservation/MyReservation.vue') },
      { path: 'borrow', component: () => import('../views/borrow/MyBorrow.vue') },
      { path: 'profile', component: () => import('../views/profile/Profile.vue') },
      { path: 'admin/dashboard', component: () => import('../views/admin/Dashboard.vue'), meta: { admin: true } },
      { path: 'admin/equipment', component: () => import('../views/admin/EquipmentManage.vue'), meta: { admin: true } },
      { path: 'admin/reservation', component: () => import('../views/admin/ReservationAudit.vue'), meta: { admin: true } },
      { path: 'admin/borrow', component: () => import('../views/admin/BorrowManage.vue'), meta: { admin: true } },
      { path: 'admin/maintenance', component: () => import('../views/admin/MaintenanceManage.vue'), meta: { admin: true } },
      { path: 'admin/user', component: () => import('../views/admin/UserManage.vue'), meta: { sysadmin: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || 'null')

  if (to.path === '/login' || to.path === '/register') {
    return next()
  }
  if (!token) {
    return next('/login')
  }
  if (to.meta.admin && !['LAB_ADMIN', 'SYS_ADMIN'].includes(user?.roleName)) {
    return next('/equipment')
  }
  if (to.meta.sysadmin && user?.roleName !== 'SYS_ADMIN') {
    return next('/equipment')
  }
  next()
})

export default router
