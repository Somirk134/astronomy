<template>
  <div class="page-wrapper">
    <section class="page-hero">
      <div class="container hero-inner">
        <span class="section-label">ACTIVITIES</span>
        <h1 class="page-hero-title">活动中心</h1>
        <p class="page-hero-sub">线上线下活动、往期回顾与观星记录集中展示。</p>
      </div>
    </section>

    <div class="container section">
      <div class="filter-bar">
        <button class="filter-btn" :class="{ active: activeType === '' }" @click="setType('')">全部活动</button>
        <button
          class="filter-btn"
          v-for="type in types"
          :key="type.value"
          :class="{ active: activeType === type.value }"
          @click="setType(type.value)"
        >
          {{ type.label }}
        </button>
      </div>

      <div class="activities-grid" v-if="!loading && activities.length">
        <article class="card activity-card" v-for="activity in activities" :key="activity.id" @click="$router.push(`/activities/${activity.id}`)">
          <div class="act-cover">
            <img v-if="activity.coverUrl" :src="activity.coverUrl" :alt="activity.title" />
            <div v-else class="cover-placeholder">
              <LineIcon name="telescope" size="38" />
            </div>
            <span class="act-type">{{ typeLabel(activity.activityType) }}</span>
          </div>
          <div class="act-body">
            <h3>{{ activity.title }}</h3>
            <div class="act-meta">
              <span><LineIcon name="calendar" size="15" /> {{ fmtDate(activity.activityStart) }}</span>
              <span v-if="activity.location"><LineIcon name="location" size="15" /> {{ activity.location }}</span>
            </div>
            <p>{{ activity.summary || '精彩活动，期待同学们参与。' }}</p>
            <div class="act-footer">
              <span class="tag" :class="signupClass(activity)">{{ signupLabel(activity) }}</span>
              <span class="view-count"><LineIcon name="eye" size="15" /> {{ activity.viewCount || 0 }}</span>
            </div>
          </div>
        </article>
      </div>

      <div v-else-if="loading" class="activities-grid">
        <div class="skeleton activity-skeleton" v-for="item in 6" :key="item"></div>
      </div>

      <div v-else class="empty-state">
        <LineIcon name="calendar" size="42" />
        <p>暂无相关活动。</p>
      </div>

      <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="load" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import LineIcon from '@/components/common/LineIcon.vue'
import Pagination from '@/components/common/Pagination.vue'
import { activityApi } from '@/api/index.js'

const activities = ref([])
const loading = ref(true)
const page = ref(1)
const pageSize = 9
const total = ref(0)
const activeType = ref('')

const types = [
  { value: 'OFFLINE', label: '线下活动' },
  { value: 'ONLINE', label: '线上活动' },
  { value: 'OBSERVATION', label: '观星活动' },
  { value: 'LECTURE', label: '讲座' }
]

function typeLabel(value) {
  return types.find(type => type.value === value)?.label || value || '活动'
}

function fmtDate(date) {
  return date ? new Date(date).toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' }) : '待定'
}

function signupLabel(activity) {
  if (!activity.signupEnabled) return '仅供浏览'
  const now = Date.now()
  if (activity.signupEnd && new Date(activity.signupEnd).getTime() < now) return '报名结束'
  if (activity.signupStart && new Date(activity.signupStart).getTime() > now) return '即将开放'
  return '报名进行中'
}

function signupClass(activity) {
  const label = signupLabel(activity)
  if (label === '报名进行中') return 'tag-success'
  if (label === '即将开放') return 'tag-warning'
  return 'tag-muted'
}

async function load() {
  loading.value = true
  try {
    const res = await activityApi.list({ page: page.value, size: pageSize, activityType: activeType.value })
    activities.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || activities.value.length
  } catch {
    activities.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function setType(type) {
  activeType.value = type
  page.value = 1
  load()
}

onMounted(load)
</script>

<style scoped>
.page-hero {
  padding: calc(var(--nav-height) + 4rem) 0 4rem;
  text-align: center;
  border-bottom: 1px solid var(--color-border);
  background:
    radial-gradient(circle at 50% 0%, rgba(79, 142, 247, 0.14), transparent 38%),
    linear-gradient(180deg, rgba(8, 16, 31, 0.92), rgba(3, 7, 17, 0.45));
}

.page-hero-title {
  font-family: var(--font-display);
  font-size: clamp(2rem, 5vw, 3.7rem);
  font-weight: 900;
}

.page-hero-sub {
  color: var(--color-text-secondary);
  margin-top: 0.75rem;
}

.filter-bar {
  display: flex;
  gap: 0.6rem;
  flex-wrap: wrap;
  margin-bottom: 2rem;
}

.filter-btn {
  padding: 8px 18px;
  border-radius: var(--radius-full);
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
  transition: all 0.2s ease;
}

.filter-btn:hover,
.filter-btn.active {
  background: rgba(79, 142, 247, 0.12);
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.activities-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.25rem;
}

.activity-card {
  cursor: pointer;
}

.act-cover {
  height: 184px;
  overflow: hidden;
  position: relative;
}

.act-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.activity-card:hover .act-cover img {
  transform: scale(1.05);
}

.cover-placeholder {
  height: 100%;
  display: grid;
  place-items: center;
  color: var(--color-primary);
  background: rgba(255, 255, 255, 0.035);
}

.act-type {
  position: absolute;
  top: 0.75rem;
  left: 0.75rem;
  padding: 3px 10px;
  border-radius: var(--radius-full);
  background: rgba(3, 7, 17, 0.76);
  backdrop-filter: blur(8px);
  font-size: 0.75rem;
  color: var(--color-primary);
  border: 1px solid var(--color-border);
}

.act-body {
  padding: 1.2rem;
  display: grid;
  gap: 0.65rem;
}

.act-body h3 {
  font-size: 1rem;
  font-weight: 600;
}

.act-meta {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.act-meta span,
.view-count {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  font-size: 0.78rem;
  color: var(--color-text-muted);
}

.act-body > p {
  font-size: 0.875rem;
  color: var(--color-text-secondary);
  line-height: 1.65;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.act-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
}

.activity-skeleton {
  height: 320px;
  border-radius: var(--radius-lg);
}

.empty-state {
  display: grid;
  justify-items: center;
  gap: 0.75rem;
  padding: 4rem 1rem;
  color: var(--color-text-secondary);
  text-align: center;
}

.empty-state svg {
  color: var(--color-primary);
}

@media (max-width: 900px) {
  .activities-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .activities-grid {
    grid-template-columns: 1fr;
  }
}
</style>
