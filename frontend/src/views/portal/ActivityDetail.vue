<template>
  <div class="page-wrapper detail-page">
    <div class="container section" v-if="activity">
      <router-link to="/activities" class="back-link">
        <LineIcon name="arrow-left" size="17" />
        返回活动中心
      </router-link>

      <article class="activity-detail">
        <div class="detail-cover" v-if="activity.coverUrl">
          <img :src="activity.coverUrl" :alt="activity.title" />
          <div class="cover-overlay"></div>
        </div>

        <header class="detail-header">
          <div class="detail-tags">
            <span class="tag tag-primary">{{ typeLabel(activity.activityType) }}</span>
            <span class="tag" :class="signupClass">{{ signupLabel }}</span>
          </div>
          <h1>{{ activity.title }}</h1>
          <div class="detail-meta">
            <span><LineIcon name="calendar" size="16" /> {{ fmtDt(activity.activityStart) }}</span>
            <span v-if="activity.location"><LineIcon name="location" size="16" /> {{ activity.location }}</span>
            <span v-if="activity.capacity"><LineIcon name="users" size="16" /> 名额 {{ activity.capacity }} 人</span>
            <span><LineIcon name="eye" size="16" /> {{ activity.viewCount || 0 }} 次浏览</span>
          </div>
        </header>

        <div class="detail-layout">
          <main class="detail-content" v-html="activityHtml"></main>

          <aside class="detail-sidebar">
            <section class="card sidebar-signup" v-if="activity.signupEnabled && signupLabel === '报名进行中'">
              <div class="sidebar-title">
                <LineIcon name="clipboard" size="22" />
                <h3>活动报名</h3>
              </div>
              <p class="signup-period">报名截止：{{ fmtDt(activity.signupEnd) }}</p>
              <button class="btn btn-primary" type="button" @click="showForm = true">
                <LineIcon name="send" size="17" />
                立即报名
              </button>
            </section>

            <section class="card sidebar-participants" v-if="publicNames.length">
              <div class="sidebar-title">
                <LineIcon name="check" size="22" />
                <h3>参与名单</h3>
              </div>
              <div class="name-list">
                <span v-for="name in publicNames" :key="name">{{ name }}</span>
              </div>
            </section>
          </aside>
        </div>
      </article>

      <div class="modal-backdrop" v-if="showForm" @click.self="showForm = false">
        <div class="card modal-box">
          <div class="modal-header">
            <div>
              <span class="section-label">SIGN UP</span>
              <h3>活动报名</h3>
              <p>{{ activity.title }}</p>
            </div>
            <button type="button" class="modal-close" aria-label="关闭" @click="showForm = false">
              <LineIcon name="close" size="20" />
            </button>
          </div>

          <form @submit.prevent="submitSignup" class="signup-form">
            <div class="form-grid">
              <div class="form-group">
                <label class="form-label">真实姓名 *</label>
                <input class="form-control" v-model.trim="form.realName" required placeholder="请填写真实姓名" />
              </div>
              <div class="form-group">
                <label class="form-label">联系电话 *</label>
                <input class="form-control" v-model.trim="form.phone" required placeholder="手机号码" />
              </div>
              <div class="form-group">
                <label class="form-label">学号</label>
                <input class="form-control" v-model.trim="form.schoolNo" placeholder="选填" />
              </div>
              <div class="form-group">
                <label class="form-label">年级班级</label>
                <input class="form-control" v-model.trim="form.grade" placeholder="例如：2026级计算机1班" />
              </div>
              <div class="form-group full">
                <label class="form-label">报名原因</label>
                <textarea class="form-control" v-model.trim="form.reason" rows="4" placeholder="简单说明你想参加这次活动的原因。" />
              </div>
            </div>

            <label class="form-check">
              <input type="checkbox" v-model="form.agreePublicName" />
              <span>同意在审核通过后公开显示我的姓名</span>
            </label>

            <div class="form-actions">
              <button type="button" class="btn btn-ghost" @click="showForm = false">取消</button>
              <button type="submit" class="btn btn-primary" :disabled="submitting">
                <LineIcon name="send" size="17" />
                {{ submitting ? '提交中...' : '确认报名' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <div v-else-if="loading" class="container section">
      <div class="skeleton loading-card"></div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import LineIcon from '@/components/common/LineIcon.vue'
import { activityApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const route = useRoute()
const toast = useToastStore()
const activity = ref(null)
const loading = ref(true)
const showForm = ref(false)
const submitting = ref(false)
const publicNames = ref([])
const form = ref({ realName: '', schoolNo: '', grade: '', phone: '', reason: '', agreePublicName: false })

const types = {
  OFFLINE: '线下活动',
  ONLINE: '线上活动',
  OBSERVATION: '观星活动',
  LECTURE: '讲座',
  OTHER: '其他'
}

const signupLabel = computed(() => {
  if (!activity.value?.signupEnabled) return '仅供浏览'
  const now = Date.now()
  if (activity.value.signupEnd && new Date(activity.value.signupEnd).getTime() < now) return '报名结束'
  if (activity.value.signupStart && new Date(activity.value.signupStart).getTime() > now) return '即将开放'
  return '报名进行中'
})

const signupClass = computed(() => {
  if (signupLabel.value === '报名进行中') return 'tag-success'
  if (signupLabel.value === '即将开放') return 'tag-warning'
  return 'tag-muted'
})

const activityHtml = computed(() => toHtml(activity.value?.content || '活动详情将由社团管理员补充。'))

function typeLabel(value) {
  return types[value] || value || '活动'
}

function fmtDt(date) {
  return date ? new Date(date).toLocaleString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }) : '待定'
}

function decodeHtml(value) {
  return String(value || '')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&amp;/g, '&')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&nbsp;/g, ' ')
}

function escapeHtml(value) {
  return String(value)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
}

function toHtml(value) {
  const decoded = decodeHtml(value).trim()
  if (/<[a-z][\s\S]*>/i.test(decoded)) return decoded
  return decoded.split(/\n+/).filter(Boolean).map(item => `<p>${escapeHtml(item.trim())}</p>`).join('')
}

function resetForm() {
  form.value = { realName: '', schoolNo: '', grade: '', phone: '', reason: '', agreePublicName: false }
}

async function submitSignup() {
  submitting.value = true
  try {
    await activityApi.signup(route.params.id, { ...form.value })
    toast.success('报名成功，请等待管理员审核。')
    showForm.value = false
    resetForm()
    loadPublicNames()
  } catch (error) {
    toast.error(error.response?.data?.message || '报名失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

async function loadPublicNames() {
  try {
    const res = await activityApi.getParticipants(route.params.id)
    publicNames.value = res.data || []
  } catch {
    publicNames.value = []
  }
}

onMounted(async () => {
  try {
    activity.value = (await activityApi.detail(route.params.id)).data
    if (activity.value?.publicNameMode !== 'NONE') await loadPublicNames()
  } catch {
    activity.value = null
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.detail-page {
  padding-top: var(--nav-height);
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  color: var(--color-text-muted);
  font-size: 0.88rem;
  margin-bottom: 1.5rem;
  transition: color 0.2s ease;
}

.back-link:hover {
  color: var(--color-primary);
}

.detail-cover {
  height: 360px;
  border-radius: var(--radius-lg);
  overflow: hidden;
  position: relative;
  margin-bottom: 2rem;
  border: 1px solid rgba(79, 142, 247, 0.16);
}

.detail-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(3, 7, 17, 0.72), transparent 58%);
}

.detail-header {
  margin-bottom: 2rem;
}

.detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 0.8rem;
}

.detail-header h1 {
  font-size: clamp(1.7rem, 4vw, 2.7rem);
  line-height: 1.2;
  margin-bottom: 1rem;
}

.detail-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem 1.4rem;
  color: var(--color-text-muted);
  font-size: 0.88rem;
}

.detail-meta span {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
}

.detail-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 2rem;
  align-items: start;
}

.detail-content {
  color: var(--color-text-secondary);
  line-height: 1.95;
}

.detail-content :deep(h2),
.detail-content :deep(h3) {
  color: var(--color-text-primary);
  margin: 1.8rem 0 0.8rem;
}

.detail-content :deep(p) {
  margin-bottom: 1rem;
}

.detail-content :deep(img) {
  max-width: 100%;
  border-radius: var(--radius-lg);
  margin: 1rem 0;
}

.detail-sidebar {
  display: grid;
  gap: 1rem;
  position: sticky;
  top: calc(var(--nav-height) + 1rem);
}

.sidebar-signup,
.sidebar-participants {
  padding: 1.25rem;
}

.sidebar-title {
  display: flex;
  align-items: center;
  gap: 0.65rem;
  margin-bottom: 0.85rem;
}

.sidebar-title svg {
  color: var(--color-primary);
}

.sidebar-title h3 {
  font-size: 1rem;
}

.signup-period {
  color: var(--color-text-muted);
  font-size: 0.84rem;
  margin-bottom: 1rem;
}

.sidebar-signup .btn {
  width: 100%;
  justify-content: center;
}

.name-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.45rem;
}

.name-list span {
  padding: 4px 10px;
  border-radius: var(--radius-full);
  background: rgba(79, 142, 247, 0.1);
  color: var(--color-primary);
  font-size: 0.8rem;
}

.modal-backdrop {
  position: fixed;
  inset: 0;
  z-index: 2000;
  display: grid;
  place-items: center;
  padding: 1rem;
  background: rgba(3, 7, 17, 0.82);
  backdrop-filter: blur(10px);
}

.modal-box {
  width: min(760px, 100%);
  max-height: 90vh;
  overflow: auto;
  padding: 1.8rem;
}

.modal-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1.4rem;
}

.modal-header h3 {
  font-size: 1.45rem;
}

.modal-header p {
  color: var(--color-text-secondary);
  margin-top: 0.25rem;
}

.modal-close {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border-radius: 50%;
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
  background: rgba(255, 255, 255, 0.04);
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 1rem 1.2rem;
}

.form-group {
  margin-bottom: 0;
}

.form-group.full {
  grid-column: 1 / -1;
}

.form-check {
  display: inline-flex;
  align-items: center;
  gap: 0.55rem;
  color: var(--color-text-secondary);
  font-size: 0.86rem;
  margin-top: 1.2rem;
}

.form-check input {
  accent-color: var(--color-primary);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  margin-top: 1.4rem;
}

.loading-card {
  height: 420px;
  border-radius: var(--radius-lg);
}

@media (max-width: 820px) {
  .detail-layout,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .detail-sidebar {
    position: static;
  }

  .detail-cover {
    height: 240px;
  }
}

@media (max-width: 560px) {
  .modal-box {
    padding: 1.35rem;
  }

  .form-actions {
    display: grid;
  }
}
</style>
