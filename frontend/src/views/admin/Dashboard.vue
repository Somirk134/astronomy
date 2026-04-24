<template>
  <div class="dashboard">
    <div class="stats-grid">
      <article class="card stat-card" v-for="item in statCards" :key="item.label">
        <div class="stat-icon">
          <LineIcon :name="item.icon" size="26" />
        </div>
        <div class="stat-body">
          <span class="stat-num">{{ stats?.[item.key] ?? '-' }}</span>
          <span class="stat-label">{{ item.label }}</span>
        </div>
      </article>
    </div>

    <div class="dashboard-grid">
      <section class="card dash-section">
        <h3><LineIcon name="clipboard" size="18" />待处理事项</h3>
        <div class="todo-list" v-if="todos.length">
          <button class="todo-item" v-for="item in todos" :key="item.label" type="button" @click="$router.push(item.to)">
            <LineIcon :name="item.icon" size="18" />
            <span class="todo-label">{{ item.label }}</span>
            <span class="todo-count tag" :class="item.count > 0 ? 'tag-warning' : 'tag-success'">{{ item.count }}</span>
          </button>
        </div>
        <p v-else class="section-empty">暂无待处理数据。</p>
      </section>

      <section class="card dash-section">
        <h3><LineIcon name="target" size="18" />快捷操作</h3>
        <div class="quick-actions">
          <router-link :to="item.to" class="quick-btn" v-for="item in quickActions" :key="item.label">
            <LineIcon :name="item.icon" size="18" />
            <span>{{ item.label }}</span>
          </router-link>
        </div>
      </section>

      <section class="card dash-section">
        <h3><LineIcon name="info" size="18" />系统信息</h3>
        <div class="sys-info">
          <div class="sys-row">
            <span>当前时间</span>
            <span>{{ currentTime }}</span>
          </div>
          <div class="sys-row">
            <span>管理员</span>
            <span>{{ auth.adminInfo?.realName || auth.adminInfo?.username || '-' }}</span>
          </div>
          <div class="sys-row">
            <span>系统版本</span>
            <span>v1.0.0</span>
          </div>
          <div class="sys-row">
            <span>前台地址</span>
            <a href="/" target="_blank" class="sys-link">{{ portalUrl }}</a>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import LineIcon from '@/components/common/LineIcon.vue'
import { dashboardApi } from '@/api/index.js'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const stats = ref(null)
const currentTime = ref('')
const portalUrl = ref(window.location.origin)

const statCards = [
  { key: 'totalArticles', icon: 'clipboard', label: '文章总数' },
  { key: 'totalActivities', icon: 'calendar', label: '活动总数' },
  { key: 'totalWorks', icon: 'camera', label: '作品总数' },
  { key: 'totalMessages', icon: 'message', label: '留言总数' },
  { key: 'pendingActivitySignups', icon: 'users', label: '待审活动报名' },
  { key: 'pendingRecruitSignups', icon: 'star', label: '待审招新报名' },
  { key: 'pendingMessages', icon: 'message', label: '待审留言' },
  { key: 'totalResources', icon: 'book', label: '资源总数' }
]

const todos = computed(() => {
  if (!stats.value) return []
  return [
    { label: '待审活动报名', icon: 'calendar', count: stats.value.pendingActivitySignups || 0, to: '/admin/activity' },
    { label: '待审招新报名', icon: 'star', count: stats.value.pendingRecruitSignups || 0, to: '/admin/recruit' },
    { label: '待审留言', icon: 'message', count: stats.value.pendingMessages || 0, to: '/admin/message' }
  ]
})

const quickActions = [
  { to: '/admin/article', icon: 'clipboard', label: '写新文章' },
  { to: '/admin/activity', icon: 'calendar', label: '发布活动' },
  { to: '/admin/work', icon: 'camera', label: '上传作品' },
  { to: '/admin/recruit', icon: 'star', label: '发起招新' },
  { to: '/admin/banner', icon: 'image', label: '管理 Banner' },
  { to: '/admin/message', icon: 'message', label: '查看留言' }
]

let timer = null

function updateTime() {
  currentTime.value = new Date().toLocaleString('zh-CN')
}

onMounted(async () => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  try {
    stats.value = (await dashboardApi.stats()).data
  } catch {
    stats.value = null
  }
})

onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.25rem;
}

.stat-icon {
  width: 52px;
  height: 52px;
  display: grid;
  place-items: center;
  color: var(--color-primary);
  background: rgba(79, 142, 247, 0.08);
  border: 1px solid rgba(79, 142, 247, 0.18);
  border-radius: var(--radius-md);
  flex-shrink: 0;
}

.stat-body {
  display: flex;
  flex-direction: column;
}

.stat-num {
  font-family: var(--font-display);
  font-size: 1.6rem;
  font-weight: 700;
  color: var(--color-primary);
}

.stat-label {
  font-size: 0.78rem;
  color: var(--color-text-muted);
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

.dash-section {
  padding: 1.25rem;
}

.dash-section > h3 {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.95rem;
  margin-bottom: 1rem;
  padding-bottom: 0.75rem;
  border-bottom: 1px solid var(--color-border);
}

.todo-list {
  display: grid;
  gap: 0.5rem;
}

.todo-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.65rem 0.75rem;
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  text-align: left;
  transition: background 0.2s ease;
}

.todo-item:hover {
  background: rgba(255, 255, 255, 0.04);
}

.todo-label {
  flex: 1;
  font-size: 0.875rem;
}

.todo-count {
  min-width: 24px;
  text-align: center;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0.5rem;
}

.quick-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem;
  border-radius: var(--radius-md);
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
  font-size: 0.85rem;
  transition: all 0.2s ease;
}

.quick-btn:hover {
  background: rgba(79, 142, 247, 0.1);
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.sys-info {
  display: grid;
  gap: 0.6rem;
}

.sys-row {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  align-items: center;
  font-size: 0.85rem;
  padding: 0.4rem 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.04);
}

.sys-row > span:first-child {
  color: var(--color-text-muted);
}

.sys-row > span:last-child,
.sys-link {
  color: var(--color-text-secondary);
}

.sys-link {
  color: var(--color-primary);
  font-size: 0.8rem;
}

.section-empty {
  color: var(--color-text-muted);
  font-size: 0.86rem;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .stats-grid,
  .quick-actions {
    grid-template-columns: 1fr;
  }
}
</style>
