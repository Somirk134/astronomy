<template>
  <div class="login-page">
    <div class="login-bg">
      <div
        v-for="item in 200"
        :key="item"
        class="star"
        :style="{
          left: `${(item * 1664525 + 1013904223) % 100}%`,
          top: `${(item * 22695477 + 1) % 100}%`,
          width: `${1 + (item % 3)}px`,
          height: `${1 + (item % 3)}px`,
          opacity: 0.15 + (item % 6) * 0.1,
          animationDelay: `${(item % 8) * 0.4}s`,
          animationDuration: `${2 + (item % 5)}s`
        }"
      />
    </div>
    <div class="login-nebula"></div>

    <div class="login-box">
      <div class="login-logo">
        <svg viewBox="0 0 50 50" fill="none" width="50" height="50" aria-hidden="true">
          <circle cx="25" cy="25" r="22" stroke="#4f8ef7" stroke-width="1.5" opacity="0.5" />
          <circle cx="25" cy="25" r="5" fill="#4f8ef7" />
          <ellipse cx="25" cy="25" rx="22" ry="9" stroke="#4f8ef7" stroke-width="1.2" fill="none" transform="rotate(-30 25 25)" opacity="0.7" />
          <circle cx="12" cy="14" r="2" fill="#a78bfa" opacity="0.8" />
          <circle cx="38" cy="35" r="1.5" fill="#38bdf8" opacity="0.8" />
        </svg>
        <div>
          <h1>天问管理后台</h1>
          <p>天问天文社后台管理登录</p>
        </div>
      </div>

      <form @submit.prevent="handleLogin" class="login-form">
        <div class="form-group">
          <label class="form-label" for="username">管理员账号</label>
          <div class="input-with-icon">
            <LineIcon name="user" size="18" />
            <input id="username" class="form-control" v-model.trim="form.username" required placeholder="请输入用户名" autocomplete="username" />
          </div>
        </div>
        <div class="form-group">
          <label class="form-label" for="password">登录密码</label>
          <div class="input-with-icon">
            <LineIcon name="lock" size="18" />
            <input
              id="password"
              class="form-control"
              v-model="form.password"
              :type="showPwd ? 'text' : 'password'"
              required
              placeholder="请输入密码"
              autocomplete="current-password"
            />
            <button type="button" class="pwd-toggle" @click="showPwd = !showPwd">{{ showPwd ? '隐藏' : '显示' }}</button>
          </div>
        </div>
        <button id="login-submit" type="submit" class="btn btn-primary login-btn" :disabled="loading">
          <span v-if="loading" class="spin"></span>
          {{ loading ? '登录中...' : '登录管理后台' }}
        </button>
      </form>

      <div class="login-hint">
        <span>默认账号：admin / admin123456</span>
      </div>
    </div>

    <div class="login-footer">© {{ year }} 天问天文社管理后台</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import LineIcon from '@/components/common/LineIcon.vue'
import { authApi } from '@/api/index.js'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'

const router = useRouter()
const auth = useAuthStore()
const toast = useToastStore()
const year = new Date().getFullYear()

const form = ref({ username: '', password: '' })
const loading = ref(false)
const showPwd = ref(false)

async function handleLogin() {
  loading.value = true
  try {
    const res = await authApi.login(form.value)
    if (!res.data?.token) {
      throw new Error('登录响应缺少令牌')
    }
    const adminInfo = res.data.adminUser || res.data.adminInfo || {
      id: res.data.id,
      username: res.data.username,
      realName: res.data.realName,
      roleCode: res.data.roleCode
    }
    auth.setAuth({ token: res.data.token, adminInfo })
    toast.success(`欢迎回来，${adminInfo.realName || adminInfo.username || form.value.username}`)
    router.push('/admin/dashboard')
  } catch (error) {
    toast.error(loginErrorMessage(error))
  } finally {
    loading.value = false
  }
}

function loginErrorMessage(error) {
  const message = error.response?.data?.message || error.message || ''
  if (message === 'Invalid username or password') {
    return '账号或密码错误'
  }
  return message || '账号或密码错误'
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  padding: 1rem;
}

.login-bg {
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at center, #0a1428 0%, #040a18 70%);
}

.star {
  position: absolute;
  border-radius: 50%;
  background: #fff;
  animation: twinkle 3s ease-in-out infinite;
}

@keyframes twinkle {
  0%, 100% { opacity: inherit; transform: scale(1); }
  50% { opacity: 0.1; transform: scale(0.5); }
}

.login-nebula {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse at 20% 40%, rgba(79, 142, 247, 0.12) 0%, transparent 50%),
    radial-gradient(ellipse at 80% 60%, rgba(167, 139, 250, 0.1) 0%, transparent 50%);
  pointer-events: none;
}

.login-box {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 420px;
  background: rgba(8, 15, 34, 0.9);
  backdrop-filter: blur(20px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  padding: 2.5rem;
  box-shadow: 0 24px 64px rgba(0, 0, 0, 0.6), 0 0 0 1px rgba(79, 142, 247, 0.1);
  animation: fadeInUp 0.5s ease both;
}

.login-logo {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 2rem;
}

.login-logo h1 {
  font-family: var(--font-display);
  font-size: 1.2rem;
  line-height: 1.2;
}

.login-logo p {
  font-size: 0.78rem;
  color: var(--color-text-muted);
  margin-top: 0.2rem;
}

.login-form {
  display: flex;
  flex-direction: column;
}

.input-with-icon {
  position: relative;
  display: flex;
  align-items: center;
}

.input-with-icon > svg {
  position: absolute;
  left: 12px;
  color: var(--color-text-muted);
  pointer-events: none;
  z-index: 1;
}

.input-with-icon .form-control {
  padding-left: 40px;
  padding-right: 58px;
}

.pwd-toggle {
  position: absolute;
  right: 10px;
  color: var(--color-text-muted);
  font-size: 0.78rem;
  transition: color 0.2s ease;
}

.pwd-toggle:hover {
  color: var(--color-primary);
}

.login-btn {
  width: 100%;
  justify-content: center;
  font-size: 1rem;
  padding: 12px;
  margin-top: 0.5rem;
  border-radius: var(--radius-md);
}

.spin {
  width: 14px;
  height: 14px;
  border: 2px solid rgba(255, 255, 255, 0.35);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.login-hint {
  text-align: center;
  margin-top: 1.25rem;
  font-size: 0.78rem;
  color: var(--color-text-muted);
  padding: 0.75rem;
  background: rgba(255, 255, 255, 0.03);
  border-radius: var(--radius-md);
  border: 1px dashed var(--color-border);
}

.login-footer {
  position: absolute;
  bottom: 1.5rem;
  left: 50%;
  transform: translateX(-50%);
  font-size: 0.75rem;
  color: var(--color-text-muted);
  z-index: 1;
  white-space: nowrap;
}
</style>
