import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('tw_token') || '')
  const adminInfo = ref(JSON.parse(localStorage.getItem('tw_admin') || 'null'))

  const isLoggedIn = computed(() => !!token.value)

  function setAuth(data) {
    token.value = data.token
    adminInfo.value = data.adminInfo || null
    localStorage.setItem('tw_token', data.token)
    if (data.adminInfo) {
      localStorage.setItem('tw_admin', JSON.stringify(data.adminInfo))
    }
  }

  function logout() {
    token.value = ''
    adminInfo.value = null
    localStorage.removeItem('tw_token')
    localStorage.removeItem('tw_admin')
  }

  return { token, adminInfo, isLoggedIn, setAuth, logout }
})
