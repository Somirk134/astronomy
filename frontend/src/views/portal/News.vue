<template>
  <div class="page-wrapper">
    <section class="page-hero">
      <div class="container hero-inner">
        <span class="section-label">NEWS</span>
        <h1 class="page-hero-title">新闻公告</h1>
        <p class="page-hero-sub">社团动态、活动通知、天文资讯和重要事项发布。</p>
      </div>
    </section>

    <div class="container section">
      <div class="filter-bar">
        <button class="filter-btn" :class="{ active: activeType === '' }" @click="setType('')">全部文章</button>
        <button
          class="filter-btn"
          v-for="type in typeOptions"
          :key="type.value"
          :class="{ active: activeType === type.value }"
          @click="setType(type.value)"
        >
          {{ type.label }}
        </button>
      </div>

      <div class="news-list" v-if="!loading && articles.length">
        <article class="card news-item" v-for="article in articles" :key="article.id" @click="$router.push(`/news/${article.id}`)">
          <div class="news-cover" v-if="article.coverUrl">
            <img :src="article.coverUrl" :alt="article.title" />
          </div>
          <div class="news-body">
            <div class="news-meta">
              <span class="tag tag-primary">{{ typeLabel(article.articleType) }}</span>
              <span class="news-date"><LineIcon name="calendar" size="15" /> {{ formatDate(article.publishedAt) }}</span>
            </div>
            <h2>{{ article.title }}</h2>
            <p>{{ article.summary || '点击查看详情。' }}</p>
            <div class="news-footer">
              <span v-if="article.author"><LineIcon name="user" size="15" /> {{ article.author }}</span>
              <span><LineIcon name="eye" size="15" /> {{ article.viewCount || 0 }}</span>
              <span class="read-more">阅读全文</span>
            </div>
          </div>
        </article>
      </div>

      <div v-else-if="loading" class="news-list">
        <div class="skeleton news-skeleton" v-for="item in 5" :key="item"></div>
      </div>

      <div v-else class="empty-state">
        <LineIcon name="clipboard" size="42" />
        <p>暂无相关文章。</p>
      </div>

      <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="load" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import LineIcon from '@/components/common/LineIcon.vue'
import Pagination from '@/components/common/Pagination.vue'
import { articleApi } from '@/api/index.js'

const articles = ref([])
const loading = ref(true)
const page = ref(1)
const pageSize = 8
const total = ref(0)
const activeType = ref('')

const typeOptions = [
  { value: 'NEWS', label: '社团新闻' },
  { value: 'NOTICE', label: '活动通知' },
  { value: 'ASTRO_INFO', label: '天文资讯' },
  { value: 'SCIENCE', label: '科普文章' }
]

function typeLabel(type) {
  return typeOptions.find(option => option.value === type)?.label || type || '文章'
}

function formatDate(date) {
  return date ? new Date(date).toLocaleDateString('zh-CN', { year: 'numeric', month: 'short', day: 'numeric' }) : ''
}

async function load() {
  loading.value = true
  try {
    const res = await articleApi.list({ page: page.value, size: pageSize, articleType: activeType.value, status: 'PUBLISHED' })
    articles.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || articles.value.length
  } catch {
    articles.value = []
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

.news-list {
  display: grid;
  gap: 1rem;
}

.news-item {
  display: grid;
  grid-template-columns: 180px 1fr;
  gap: 1.4rem;
  padding: 1.25rem;
  cursor: pointer;
}

.news-cover {
  height: 112px;
  border-radius: var(--radius-md);
  overflow: hidden;
}

.news-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.news-item:hover .news-cover img {
  transform: scale(1.05);
}

.news-body {
  display: grid;
  gap: 0.55rem;
}

.news-meta,
.news-footer {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.news-date,
.news-footer span {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  color: var(--color-text-muted);
  font-size: 0.8rem;
}

.news-body h2 {
  font-size: 1.08rem;
  line-height: 1.45;
}

.news-body p {
  color: var(--color-text-secondary);
  font-size: 0.88rem;
  line-height: 1.65;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.read-more {
  color: var(--color-primary) !important;
  margin-left: auto;
}

.news-skeleton {
  height: 142px;
  border-radius: var(--radius-lg);
}

.empty-state {
  display: grid;
  justify-items: center;
  gap: 0.75rem;
  color: var(--color-text-secondary);
  padding: 4rem 1rem;
  text-align: center;
}

.empty-state svg {
  color: var(--color-primary);
}

@media (max-width: 640px) {
  .news-item {
    grid-template-columns: 1fr;
  }

  .news-cover {
    display: none;
  }
}
</style>
