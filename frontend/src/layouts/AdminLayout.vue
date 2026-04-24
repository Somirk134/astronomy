<template>
  <div class="admin-root">
    <aside class="admin-sidebar" :class="{ collapsed }">
      <div class="sidebar-logo" @click="$router.push('/admin/dashboard')">
        <svg viewBox="0 0 36 36" fill="none" width="32" height="32" aria-hidden="true">
          <circle cx="18" cy="18" r="16" stroke="#4f8ef7" stroke-width="1.5" opacity="0.5" />
          <circle cx="18" cy="18" r="4" fill="#4f8ef7" />
          <ellipse cx="18" cy="18" rx="16" ry="6" stroke="#4f8ef7" stroke-width="1.2" fill="none" transform="rotate(-30 18 18)" opacity="0.7" />
        </svg>
        <span v-if="!collapsed" class="logo-name">天问管理</span>
      </div>

      <nav class="sidebar-nav">
        <div v-for="group in menuGroups" :key="group.label" class="nav-group">
          <span v-if="!collapsed" class="nav-group-label">{{ group.label }}</span>
          <router-link
            v-for="item in group.items"
            :key="item.to"
            :to="item.to"
            class="nav-item"
            :title="collapsed ? item.label : ''"
          >
            <LineIcon :name="item.icon" size="19" />
            <span v-if="!collapsed" class="nav-label">{{ item.label }}</span>
          </router-link>
        </div>
      </nav>

      <div class="sidebar-footer">
        <button class="collapse-btn" type="button" :title="collapsed ? '展开侧栏' : '收起侧栏'" @click="collapsed = !collapsed">
          <LineIcon :name="collapsed ? 'arrow-right' : 'arrow-left'" size="17" />
        </button>
      </div>
    </aside>

    <div class="admin-content">
      <header class="admin-header">
        <div class="header-left">
          <h2 class="page-title">{{ currentTitle }}</h2>
        </div>
        <div class="header-right">
          <a href="/" target="_blank" class="btn btn-ghost btn-sm">
            <LineIcon name="orbit" size="16" />
            前台网站
          </a>
          <div class="admin-user">
            <div class="user-avatar">{{ auth.adminInfo?.realName?.[0] || 'A' }}</div>
            <span>{{ auth.adminInfo?.realName || auth.adminInfo?.username || '管理员' }}</span>
            <button class="btn btn-ghost btn-sm" type="button" @click="doLogout">退出</button>
          </div>
        </div>
      </header>

      <main class="admin-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>

    <ToastNotify />
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import LineIcon from '@/components/common/LineIcon.vue'
import ToastNotify from '@/components/common/ToastNotify.vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const collapsed = ref(false)

const menuGroups = [
  {
    label: '概览',
    items: [{ to: '/admin/dashboard', icon: 'department', label: '数据仪表盘' }]
  },
  {
    label: '内容管理',
    items: [
      { to: '/admin/about', icon: 'planet', label: '关于我们' },
      { to: '/admin/banner', icon: 'image', label: 'Banner 管理' },
      { to: '/admin/article', icon: 'clipboard', label: '文章管理' },
      { to: '/admin/observation', icon: 'telescope', label: '观星记录' }
    ]
  },
  {
    label: '活动与招新',
    items: [
      { to: '/admin/activity', icon: 'calendar', label: '活动管理' },
      { to: '/admin/recruit', icon: 'star', label: '招新管理' }
    ]
  },
  {
    label: '展示与资源',
    items: [
      { to: '/admin/team-member', icon: 'users', label: '成员管理' },
      { to: '/admin/work', icon: 'camera', label: '作品管理' },
      { to: '/admin/resource', icon: 'book', label: '资源管理' }
    ]
  },
  {
    label: '互动',
    items: [{ to: '/admin/message', icon: 'message', label: '留言管理' }]
  }
]

const allItems = menuGroups.flatMap(group => group.items)
const currentTitle = computed(() => allItems.find(item => route.path.startsWith(item.to))?.label || '管理后台')

function doLogout() {
  auth.logout()
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-root {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg-base);
}

.admin-sidebar {
  width: 220px;
  min-height: 100vh;
  background: var(--color-bg-surface);
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  transition: width 0.25s ease;
  position: sticky;
  top: 0;
  height: 100vh;
  overflow-y: auto;
  overflow-x: hidden;
}

.admin-sidebar.collapsed {
  width: 64px;
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1.25rem 1rem;
  border-bottom: 1px solid var(--color-border);
  cursor: pointer;
  flex-shrink: 0;
}

.logo-name {
  font-family: var(--font-display);
  font-size: 0.95rem;
  font-weight: 700;
  white-space: nowrap;
}

.sidebar-nav {
  flex: 1;
  padding: 0.75rem 0;
  overflow-y: auto;
}

.nav-group {
  margin-bottom: 0.25rem;
}

.nav-group-label {
  display: block;
  font-size: 0.68rem;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  color: var(--color-text-muted);
  padding: 0.75rem 1rem 0.25rem;
  white-space: nowrap;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.62rem 1rem;
  color: var(--color-text-secondary);
  font-size: 0.875rem;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.nav-item svg {
  color: currentColor;
}

.nav-item:hover {
  color: var(--color-text-primary);
  background: rgba(255, 255, 255, 0.04);
}

.nav-item.router-link-active {
  color: var(--color-primary);
  background: rgba(79, 142, 247, 0.1);
  border-right: 2px solid var(--color-primary);
}

.sidebar-footer {
  padding: 0.75rem;
  border-top: 1px solid var(--color-border);
  display: flex;
  justify-content: flex-end;
}

.collapse-btn {
  display: grid;
  place-items: center;
  width: 34px;
  height: 30px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  color: var(--color-text-muted);
  transition: all 0.2s ease;
}

.collapse-btn:hover {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.admin-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.admin-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 1.5rem;
  background: var(--color-bg-surface);
  border-bottom: 1px solid var(--color-border);
  position: sticky;
  top: 0;
  z-index: 100;
  flex-shrink: 0;
}

.page-title {
  font-size: 1rem;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.admin-user {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.875rem;
  color: var(--color-text-secondary);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary), var(--color-accent));
  display: grid;
  place-items: center;
  font-size: 0.85rem;
  font-weight: 700;
  color: #fff;
}

.admin-main {
  flex: 1;
  padding: 1.5rem;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 760px) {
  .admin-sidebar {
    width: 64px;
  }

  .logo-name,
  .nav-group-label,
  .nav-label {
    display: none;
  }

  .header-right {
    gap: 0.4rem;
  }

  .admin-user span {
    display: none;
  }
}
</style>
