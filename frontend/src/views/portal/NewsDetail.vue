<template>
  <div class="page-wrapper detail-page">
    <div class="container section" v-if="article">
      <router-link to="/news" class="back-link">
        <LineIcon name="arrow-left" size="17" />
        返回新闻列表
      </router-link>

      <article class="article-body">
        <header class="article-header">
          <span class="tag tag-primary">{{ typeLabel(article.articleType) }}</span>
          <h1>{{ article.title }}</h1>
          <div class="article-meta">
            <span v-if="article.author"><LineIcon name="user" size="16" /> {{ article.author }}</span>
            <span><LineIcon name="calendar" size="16" /> {{ formatDate(article.publishedAt) }}</span>
            <span><LineIcon name="eye" size="16" /> {{ article.viewCount || 0 }} 次阅读</span>
          </div>
          <div class="article-cover" v-if="article.coverUrl">
            <img :src="article.coverUrl" :alt="article.title" />
          </div>
        </header>
        <div class="article-content" v-html="articleHtml"></div>
      </article>
    </div>

    <div v-else-if="loading" class="container section">
      <div class="skeleton title-skeleton"></div>
      <div class="skeleton body-skeleton"></div>
    </div>

    <div v-else class="container section empty-state">
      <LineIcon name="clipboard" size="42" />
      <p>文章不存在或已删除。</p>
      <router-link to="/news" class="btn btn-outline">返回列表</router-link>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import LineIcon from '@/components/common/LineIcon.vue'
import { articleApi } from '@/api/index.js'

const route = useRoute()
const article = ref(null)
const loading = ref(true)

const typeOptions = {
  NEWS: '社团新闻',
  NOTICE: '活动通知',
  ASTRO_INFO: '天文资讯',
  SCIENCE: '科普文章'
}

const articleHtml = computed(() => toHtml(article.value?.content || '文章内容待补充。'))

function typeLabel(type) {
  return typeOptions[type] || type || '文章'
}

function formatDate(date) {
  return date ? new Date(date).toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' }) : ''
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

onMounted(async () => {
  try {
    article.value = (await articleApi.detail(route.params.id)).data
  } catch {
    article.value = null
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
  margin-bottom: 2rem;
  transition: color 0.2s ease;
}

.back-link:hover {
  color: var(--color-primary);
}

.article-body {
  max-width: 820px;
  margin: 0 auto;
}

.article-header {
  margin-bottom: 2rem;
}

.article-header h1 {
  font-size: clamp(1.6rem, 4vw, 2.5rem);
  line-height: 1.25;
  margin: 0.85rem 0 1rem;
}

.article-meta {
  display: flex;
  gap: 1.3rem;
  flex-wrap: wrap;
  color: var(--color-text-muted);
  font-size: 0.86rem;
  margin-bottom: 1.5rem;
}

.article-meta span {
  display: inline-flex;
  align-items: center;
  gap: 0.38rem;
}

.article-cover {
  border-radius: var(--radius-lg);
  overflow: hidden;
  max-height: 420px;
  border: 1px solid rgba(79, 142, 247, 0.14);
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.article-content {
  line-height: 1.95;
  color: var(--color-text-secondary);
  font-size: 1rem;
}

.article-content :deep(h2) {
  font-size: 1.35rem;
  color: var(--color-text-primary);
  margin: 2rem 0 1rem;
}

.article-content :deep(h3) {
  font-size: 1.12rem;
  color: var(--color-text-primary);
  margin: 1.5rem 0 0.75rem;
}

.article-content :deep(p) {
  margin-bottom: 1.15rem;
}

.article-content :deep(img) {
  max-width: 100%;
  border-radius: var(--radius-md);
  margin: 1rem 0;
}

.article-content :deep(blockquote) {
  border-left: 3px solid var(--color-primary);
  padding-left: 1rem;
  color: var(--color-text-muted);
  margin: 1.5rem 0;
}

.title-skeleton {
  height: 60px;
  border-radius: var(--radius-md);
  margin-bottom: 1rem;
}

.body-skeleton {
  height: 400px;
  border-radius: var(--radius-lg);
}

.empty-state {
  display: grid;
  justify-items: center;
  gap: 0.9rem;
  padding: 4rem 1rem;
  color: var(--color-text-secondary);
  text-align: center;
}

.empty-state svg {
  color: var(--color-primary);
}
</style>
