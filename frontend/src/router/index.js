import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue'), meta: { public: true } },
  { path: '/register', component: () => import('../views/Register.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../layouts/AppLayout.vue'),
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'profile', component: () => import('../views/Profile.vue') },
      { path: 'rubrics', component: () => import('../views/Rubrics.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'sections', component: () => import('../views/Sections.vue'), meta: { roles: ['ADMIN', 'INSTRUCTOR'] } },
      { path: 'users', component: () => import('../views/Users.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'invitations', component: () => import('../views/Invitations.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'teams', component: () => import('../views/Teams.vue') },
      { path: 'teams/:id', component: () => import('../views/TeamDetail.vue') },
      { path: 'wars', component: () => import('../views/Wars.vue') },
      { path: 'evaluations', component: () => import('../views/Evaluations.vue') },
      { path: 'reports', component: () => import('../views/Reports.vue'), meta: { roles: ['ADMIN', 'INSTRUCTOR'] } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (!to.meta.public && !auth.isAuthenticated) return '/login'
  if (to.meta.roles && !to.meta.roles.includes(auth.role)) return '/dashboard'
})

export default router
