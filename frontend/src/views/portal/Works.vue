<template>
  <div class="page-wrapper">
    <section class="page-hero">
      <div class="container hero-inner">
        <span class="section-label">GALLERY</span>
        <h1 class="page-hero-title">作品展示</h1>
        <p class="page-hero-sub">社员用镜头、星图和手绘记录对宇宙的观察。</p>
      </div>
    </section>

    <div class="container section">
      <div class="filter-bar">
        <button class="filter-btn" :class="{ active: activeCat === '' }" @click="setCat('')">全部作品</button>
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

      <div class="works-grid" v-if="!loading && works.length">
        <article
          class="work-card"
          v-for="(work, index) in works"
          :key="work.id"
          :class="{ tall: index % 5 === 0 || index % 5 === 3 }"
          @click="openWork(work)"
        >
          <img :src="work.imageUrl" :alt="work.title" loading="lazy" />
          <div class="work-overlay">
            <div>
              <h3>{{ work.title }}</h3>
              <p>{{ work.author }}</p>
            </div>
            <span v-if="work.shootingTarget"><LineIcon name="target" size="15" /> {{ work.shootingTarget }}</span>
          </div>
        </article>
      </div>

      <div v-else-if="loading" class="works-grid">
        <div class="skeleton work-skeleton" :class="{ tall: item % 5 === 0 || item % 5 === 3 }" v-for="item in 9" :key="item"></div>
      </div>

      <div v-else class="empty-state">
        <LineIcon name="image" size="42" />
        <p>暂无公开作品。</p>
      </div>

      <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="load" />
    </div>

    <div class="lightbox" v-if="selected" @click.self="selected = null">
      <button class="lightbox-close" type="button" aria-label="关闭" @click="selected = null">
        <LineIcon name="close" size="22" />
      </button>
      <div class="lightbox-content">
        <div class="lightbox-image">
          <img :src="selected.imageUrl" :alt="selected.title" />
        </div>
        <aside class="lightbox-info">
          <span class="section-label">WORK DETAIL</span>
          <h2>{{ selected.title }}</h2>
          <p class="work-desc" v-if="selected.description">{{ selected.description }}</p>
          <dl class="detail-list">
            <div>
              <dt><LineIcon name="user" size="16" /> 作者</dt>
              <dd>{{ selected.author || '未填写' }}</dd>
            </div>
            <div v-if="selected.shootingTarget">
              <dt><LineIcon name="target" size="16" /> 拍摄目标</dt>
              <dd>{{ selected.shootingTarget }}</dd>
            </div>
            <div v-if="selected.shootingTime">
              <dt><LineIcon name="calendar" size="16" /> 拍摄时间</dt>
              <dd>{{ fmtDate(selected.shootingTime) }}</dd>
            </div>
            <div v-if="selected.shootingLocation">
              <dt><LineIcon name="location" size="16" /> 拍摄地点</dt>
              <dd>{{ selected.shootingLocation }}</dd>
            </div>
            <div v-if="selected.equipment">
              <dt><LineIcon name="telescope" size="16" /> 使用设备</dt>
              <dd>{{ selected.equipment }}</dd>
            </div>
          </dl>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import LineIcon from '@/components/common/LineIcon.vue'
import Pagination from '@/components/common/Pagination.vue'
import { workApi } from '@/api/index.js'

const works = ref([])
const categories = ref([])
const loading = ref(true)
const page = ref(1)
const pageSize = 12
const total = ref(0)
const activeCat = ref('')
const selected = ref(null)

function fmtDate(date) {
  return date ? new Date(date).toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' }) : ''
}

async function load() {
  loading.value = true
  try {
    const res = await workApi.list({ page: page.value, size: pageSize, categoryId: activeCat.value, status: 'PUBLISHED' })
    works.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || works.value.length
  } catch {
    works.value = []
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

function openWork(work) {
  selected.value = work
}

onMounted(async () => {
  try {
    categories.value = (await workApi.categories()).data || []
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
  flex-wrap: wrap;
  gap: 0.6rem;
  margin-bottom: 2rem;
}

.filter-btn {
  padding: 8px 18px;
  border-radius: var(--radius-full);
  border: 1px solid var(--color-border);
  background: rgba(255, 255, 255, 0.04);
  color: var(--color-text-secondary);
  transition: all 0.2s ease;
}

.filter-btn.active,
.filter-btn:hover {
  color: var(--color-primary);
  border-color: var(--color-primary);
  background: rgba(79, 142, 247, 0.12);
}

.works-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  grid-auto-rows: 190px;
  gap: 0.85rem;
}

.work-card {
  position: relative;
  overflow: hidden;
  border-radius: var(--radius-lg);
  border: 1px solid rgba(79, 142, 247, 0.12);
  cursor: pointer;
  background: rgba(255, 255, 255, 0.03);
}

.work-card.tall {
  grid-row: span 2;
}

.work-card img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.45s ease;
}

.work-card:hover img {
  transform: scale(1.06);
}

.work-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  gap: 0.65rem;
  padding: 1rem;
  background: linear-gradient(to top, rgba(3, 7, 17, 0.92), rgba(3, 7, 17, 0.12) 62%, transparent);
  opacity: 0;
  transition: opacity 0.25s ease;
}

.work-card:hover .work-overlay {
  opacity: 1;
}

.work-overlay h3 {
  font-size: 0.98rem;
  color: #fff;
}

.work-overlay p {
  color: rgba(232, 238, 255, 0.72);
  font-size: 0.82rem;
}

.work-overlay span {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  color: var(--color-primary);
  font-size: 0.8rem;
}

.work-skeleton {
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

.lightbox {
  position: fixed;
  inset: 0;
  z-index: 3000;
  display: grid;
  place-items: center;
  padding: 2rem;
  background: rgba(3, 7, 17, 0.94);
  backdrop-filter: blur(12px);
}

.lightbox-close {
  position: fixed;
  right: 1.5rem;
  top: 1.5rem;
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border-radius: 50%;
  color: var(--color-text-primary);
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.lightbox-content {
  width: min(1120px, 100%);
  max-height: 86vh;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 1.5rem;
}

.lightbox-image {
  min-height: 0;
  display: grid;
  place-items: center;
  border-radius: var(--radius-lg);
  overflow: hidden;
  background: rgba(255, 255, 255, 0.03);
}

.lightbox-image img {
  max-height: 86vh;
  width: 100%;
  object-fit: contain;
}

.lightbox-info {
  align-self: stretch;
  overflow: auto;
  padding: 1.5rem;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  background: rgba(8, 16, 31, 0.9);
}

.lightbox-info h2 {
  font-size: 1.45rem;
  margin-bottom: 0.8rem;
}

.work-desc {
  color: var(--color-text-secondary);
  line-height: 1.75;
  margin-bottom: 1.2rem;
}

.detail-list {
  display: grid;
  gap: 0.9rem;
}

.detail-list div {
  display: grid;
  gap: 0.25rem;
  padding-top: 0.9rem;
  border-top: 1px solid rgba(79, 142, 247, 0.12);
}

.detail-list dt {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  color: var(--color-text-muted);
  font-size: 0.78rem;
}

.detail-list dd {
  color: var(--color-text-primary);
  font-size: 0.9rem;
}

@media (max-width: 980px) {
  .works-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .lightbox-content {
    grid-template-columns: 1fr;
    overflow: auto;
  }
}

@media (max-width: 640px) {
  .works-grid {
    grid-template-columns: repeat(2, 1fr);
    grid-auto-rows: 160px;
  }

  .lightbox {
    padding: 1rem;
  }
}
</style>
