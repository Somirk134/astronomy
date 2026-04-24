<template>
  <div class="page-wrapper">
    <section class="page-hero">
      <div class="container hero-inner">
        <span class="section-label">RESOURCES</span>
        <h1 class="page-hero-title">学习资源</h1>
        <p class="page-hero-sub">天文入门资料、设备建议、常用软件与学习文档下载。</p>
      </div>
    </section>

    <div class="container section">
      <div class="filter-bar">
        <button class="filter-btn" :class="{ active: activeCat === '' }" @click="setCat('')">全部资源</button>
        <button
          class="filter-btn"
          v-for="category in categories"
          :key="category.id"
          :class="{ active: activeCat === category.id }"
          @click="setCat(category.id)"
        >
          {{ category.name }}
        </button>
      </div>

      <div class="resources-list" v-if="!loading && resources.length">
        <article class="card resource-card" v-for="resource in resources" :key="resource.id">
          <div class="resource-icon">
            <LineIcon :name="fileIcon(resource.fileType)" size="28" />
          </div>
          <div class="resource-info">
            <h3>{{ resource.title }}</h3>
            <p v-if="resource.description">{{ resource.description }}</p>
            <div class="resource-meta">
              <span>{{ formatSize(resource.fileSize) }}</span>
              <span><LineIcon name="download" size="15" /> {{ resource.downloadCount || 0 }} 次下载</span>
            </div>
          </div>
          <button class="btn btn-outline btn-sm" type="button" @click="downloadResource(resource)">
            <LineIcon name="download" size="16" />
            下载
          </button>
        </article>
      </div>

      <div v-else-if="loading" class="resources-list">
        <div class="skeleton resource-skeleton" v-for="item in 6" :key="item"></div>
      </div>

      <div v-else class="empty-state">
        <LineIcon name="book" size="42" />
        <p>暂无资源。</p>
      </div>

      <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="load" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import LineIcon from '@/components/common/LineIcon.vue'
import Pagination from '@/components/common/Pagination.vue'
import { resourceApi } from '@/api/index.js'

const resources = ref([])
const categories = ref([])
const loading = ref(true)
const page = ref(1)
const pageSize = 10
const total = ref(0)
const activeCat = ref('')

const iconMap = {
  pdf: 'clipboard',
  doc: 'book',
  docx: 'book',
  ppt: 'image',
  pptx: 'image',
  xls: 'department',
  xlsx: 'department',
  jpg: 'image',
  jpeg: 'image',
  png: 'image',
  zip: 'download'
}

function fileIcon(type) {
  return iconMap[type?.toLowerCase()] || 'clipboard'
}

function formatSize(bytes) {
  if (!bytes) return '未知大小'
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1048576) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / 1048576).toFixed(1)} MB`
}

async function load() {
  loading.value = true
  try {
    const res = await resourceApi.list({ page: page.value, size: pageSize, categoryId: activeCat.value })
    resources.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || resources.value.length
  } catch {
    resources.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function setCat(id) {
  activeCat.value = id
  page.value = 1
  load()
}

async function downloadResource(resource) {
  const res = await resourceApi.download(resource.id)
  const file = res.data
  if (file?.fileUrl) window.open(file.fileUrl, '_blank', 'noopener')
  resource.downloadCount = (resource.downloadCount || 0) + 1
}

onMounted(async () => {
  try {
    categories.value = (await resourceApi.categories()).data || []
  } catch {
    categories.value = []
  }
  load()
})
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

.resources-list {
  display: grid;
  gap: 0.85rem;
}

.resource-card {
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: 1.25rem;
  align-items: center;
  padding: 1.25rem 1.5rem;
}

.resource-icon {
  width: 52px;
  height: 52px;
  display: grid;
  place-items: center;
  color: var(--color-primary);
  background: rgba(79, 142, 247, 0.08);
  border: 1px solid rgba(79, 142, 247, 0.18);
  border-radius: var(--radius-md);
}

.resource-info {
  display: grid;
  gap: 0.35rem;
}

.resource-info h3 {
  font-size: 0.98rem;
}

.resource-info p {
  font-size: 0.84rem;
  color: var(--color-text-secondary);
  line-height: 1.55;
}

.resource-meta {
  display: flex;
  gap: 1.25rem;
  flex-wrap: wrap;
}

.resource-meta span {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  color: var(--color-text-muted);
  font-size: 0.78rem;
}

.resource-skeleton {
  height: 102px;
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
  .resource-card {
    grid-template-columns: 1fr;
  }

  .resource-card .btn {
    justify-self: start;
  }
}
</style>
