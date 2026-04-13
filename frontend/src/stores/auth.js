import { defineStore } from 'pinia'
import api from '../api'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: JSON.parse(localStorage.getItem('pp_user') || 'null'),
    token: localStorage.getItem('pp_token') || null
  }),
  getters: {
    isAuthenticated: (s) => !!s.token,
    role: (s) => s.user?.role || null,
    isAdmin: (s) => s.user?.role === 'ADMIN',
    isInstructor: (s) => s.user?.role === 'INSTRUCTOR',
    isStudent: (s) => s.user?.role === 'STUDENT'
  },
  actions: {
    async login(email, password) {
      const { data } = await api.post('/auth/login', { email, password })
      this.token = data.data.token
      this.user = data.data.user
      localStorage.setItem('pp_token', this.token)
      localStorage.setItem('pp_user', JSON.stringify(this.user))
    },
    logout() {
      this.token = null
      this.user = null
      localStorage.removeItem('pp_token')
      localStorage.removeItem('pp_user')
    },
    async refreshMe() {
      const { data } = await api.get('/users/me')
      this.user = data.data
      localStorage.setItem('pp_user', JSON.stringify(this.user))
    }
  }
})
