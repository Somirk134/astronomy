import axios from 'axios'
import { useAuthStore } from '@/stores/auth'

const http = axios.create({
  baseURL: '/api',
  timeout: 15000
})

function isLoginRequest(config) {
  return config?.url?.includes('/admin/auth/login')
}

function createApiError(payload, response) {
  const error = new Error(payload?.message || '请求失败')
  error.code = payload?.code
  error.response = {
    status: response?.status || payload?.code,
    data: payload,
    config: response?.config
  }
  return error
}

// 请求拦截 — 自动附加 JWT
http.interceptors.request.use(config => {
  const auth = useAuthStore()
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

// 响应拦截 — 统一错误处理
http.interceptors.response.use(
  res => {
    const payload = res.data
    if (payload && typeof payload === 'object' && 'code' in payload && payload.code !== 200) {
      return Promise.reject(createApiError(payload, res))
    }
    return payload
  },
  err => {
    if (err.response?.data?.message) {
      err.message = err.response.data.message
    }
    if (err.response?.status === 401 && !isLoginRequest(err.config)) {
      const auth = useAuthStore()
      auth.logout()
      window.location.href = '/admin/login'
    }
    return Promise.reject(err)
  }
)

export default http
