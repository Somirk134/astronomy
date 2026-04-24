<template>
  <div class="home-page" :class="{ 'motion-ready': motionReady }">
    <section class="hero" id="hero">
      <div class="hero-orbits" aria-hidden="true">
        <span class="orbit orbit-a" />
        <span class="orbit orbit-b" />
        <span class="orbit orbit-c" />
      </div>

      <div class="container hero-content">
        <div class="hero-kicker">天问天文社 · 官方网站</div>
        <h1 class="hero-title">
          仰望星空<br>
          <span>探索宇宙的奥秘</span>
        </h1>
        <p class="hero-desc">
          从校园夜空出发，连接观测、科普、摄影与探索。这里记录每一次观星，也欢迎每一个对宇宙好奇的人。
        </p>
        <div class="hero-btns">
          <router-link to="/recruit" class="btn btn-primary btn-lg">加入我们</router-link>
          <router-link to="/activities" class="btn btn-ghost btn-lg">查看活动</router-link>
        </div>
        <div class="hero-stats" aria-label="网站动态概览">
          <div class="stat" v-for="s in heroStats" :key="s.label">
            <span class="stat-num">{{ s.num }}</span>
            <span class="stat-label">{{ s.label }}</span>
          </div>
        </div>
      </div>

      <div class="hero-scanline" aria-hidden="true" />
      <button type="button" class="hero-scroll-hint" @click="scrollToNextSection">
        <span>向下探索</span>
        <i />
      </button>
    </section>

    <section class="section news-section reveal-section">
      <div class="container">
        <div class="section-header">
          <span class="section-label">NEWS</span>
          <h2 class="section-title">新闻公告</h2>
          <p class="section-subtitle">社团动态、活动通知和近期天文资讯集中发布。</p>
        </div>

        <div class="news-grid" v-if="homeData">
          <article
            class="card news-card news-featured"
            v-if="latestArticles[0]"
            @click="$router.push(`/news/${latestArticles[0].id}`)"
          >
            <div class="news-card-img">
              <img v-if="latestArticles[0].coverUrl" :src="latestArticles[0].coverUrl" :alt="latestArticles[0].title">
              <div v-else class="image-placeholder">NEWS</div>
            </div>
            <div class="news-card-body">
              <span class="tag tag-primary">置顶动态</span>
              <h3>{{ latestArticles[0].title }}</h3>
              <p>{{ latestArticles[0].summary || '点击查看公告详情。' }}</p>
              <span class="news-date">{{ formatDate(latestArticles[0].publishedAt || latestArticles[0].createdAt) }}</span>
            </div>
          </article>

          <div class="news-list">
            <div class="news-list-header">
              <span>最新公告</span>
              <em>{{ latestArticles.length }} 条动态</em>
            </div>
            <article
              class="card news-item"
              v-for="(article, index) in newsSideItems"
              :key="article.id"
              @click="$router.push(`/news/${article.id}`)"
            >
              <span class="news-index">{{ String(index + 1).padStart(2, '0') }}</span>
              <div class="news-item-content">
                <strong>{{ article.title }}</strong>
                <p>{{ newsSummary(article) }}</p>
              </div>
              <span class="news-item-date">{{ formatDate(article.publishedAt || article.createdAt) }}</span>
            </article>
            <article
              class="card news-item news-item-placeholder"
              v-for="index in newsPlaceholderCount"
              :key="`news-placeholder-${index}`"
            >
              <span class="news-index muted">{{ String(newsSideItems.length + index).padStart(2, '0') }}</span>
              <div class="news-item-content">
                <strong>更多公告整理中</strong>
                <p>后续活动通知、观测提示和社团动态会在这里更新。</p>
              </div>
              <span class="news-item-date">待发布</span>
            </article>
            <router-link to="/news" class="view-more">
              <span>查看全部公告</span>
              <span aria-hidden="true">→</span>
            </router-link>
          </div>
        </div>

        <div v-else class="skeleton-grid">
          <div class="skeleton block" />
          <div class="skeleton-list">
            <div class="skeleton row" v-for="i in 4" :key="i" />
          </div>
        </div>
      </div>
    </section>

    <section class="section activities-section reveal-section">
      <div class="container">
        <div class="section-header">
          <span class="section-label">EVENTS</span>
          <h2 class="section-title">近期活动</h2>
          <p class="section-subtitle">观星、讲座、摄影交流和科普课堂，按时间持续更新。</p>
        </div>

        <div class="activities-grid" v-if="upcomingActivities.length">
          <article
            class="card activity-card"
            v-for="activity in upcomingActivities.slice(0, 3)"
            :key="activity.id"
            @click="$router.push(`/activities/${activity.id}`)"
          >
            <div class="activity-cover">
              <img v-if="activity.coverUrl" :src="activity.coverUrl" :alt="activity.title">
              <div v-else class="image-placeholder">EVENT</div>
              <span class="activity-type-badge">{{ activityTypeLabel(activity.activityType) }}</span>
            </div>
            <div class="activity-body">
              <h3>{{ activity.title }}</h3>
              <div class="activity-meta">
                <span>{{ formatDate(activity.activityStart) }}</span>
                <span v-if="activity.location">{{ activity.location }}</span>
              </div>
              <p>{{ activity.summary || '活动详情正在整理中。' }}</p>
              <span class="tag" :class="signupTag(activity)">{{ signupStatus(activity) }}</span>
            </div>
          </article>
        </div>

        <div v-else-if="!homeData" class="activities-grid">
          <div class="skeleton activity-skeleton" v-for="i in 3" :key="i" />
        </div>
        <div v-else class="empty-state">
          <span>暂无近期活动</span>
          <p>请关注后续公告，新的观星计划会在这里发布。</p>
        </div>

        <div class="section-action">
          <router-link to="/activities" class="btn btn-outline">查看所有活动</router-link>
        </div>
      </div>
    </section>

    <section class="section works-section reveal-section">
      <div class="container">
        <div class="section-header">
          <span class="section-label">GALLERY</span>
          <h2 class="section-title">精选作品</h2>
          <p class="section-subtitle">社员用镜头记录月面、星轨、行星和校园夜空。</p>
        </div>

        <div class="works-masonry" v-if="recommendedWorks.length">
          <article
            class="card work-item"
            v-for="work in recommendedWorks.slice(0, 6)"
            :key="work.id"
            @click="$router.push('/works')"
          >
            <img :src="work.imageUrl" :alt="work.title">
            <div class="work-overlay">
              <h3>{{ work.title }}</h3>
              <span>{{ work.author }}</span>
            </div>
          </article>
        </div>

        <div v-else-if="!homeData" class="works-masonry">
          <div class="skeleton work-skeleton" v-for="i in 6" :key="i" />
        </div>

        <div class="section-action">
          <router-link to="/works" class="btn btn-outline">查看作品集</router-link>
        </div>
      </div>
    </section>

    <section class="section recruit-banner reveal-section" v-if="activeRecruit">
      <div class="container">
        <div class="recruit-cta">
          <div class="recruit-cta-text">
            <span class="section-label recruit-label">RECRUIT</span>
            <h2>{{ activeRecruit.title }}</h2>
            <p>{{ recruitIntro }}</p>
            <div class="recruit-time">
              招募时间：{{ formatDate(activeRecruit.startTime) }} - {{ formatDate(activeRecruit.endTime) }}
            </div>
          </div>
          <div class="recruit-cta-action">
            <div class="recruit-beacon" aria-hidden="true">
              <span />
              <i />
            </div>
            <router-link to="/recruit" class="btn btn-primary btn-lg">立即报名</router-link>
          </div>
        </div>
      </div>
    </section>

    <section class="section science-peek reveal-section">
      <div class="container">
        <div class="section-header">
          <span class="section-label">SCIENCE</span>
          <h2 class="section-title">天文科普</h2>
          <p class="section-subtitle">从基础概念到观星技巧，逐步建立自己的星空地图。</p>
        </div>
        <div class="science-grid">
          <router-link to="/science" class="card science-card" v-for="item in scienceItems" :key="item.title">
            <span class="science-index">{{ item.index }}</span>
            <h3>{{ item.title }}</h3>
            <p>{{ item.desc }}</p>
          </router-link>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted, nextTick } from 'vue'
import { homeApi, recruitApi } from '@/api/index.js'

const homeData = ref(null)
const motionReady = ref(false)

let cleanupHomeMotion = null
let refreshRevealSections = () => {}

onMounted(async () => {
  cleanupHomeMotion = setupHomeMotion()

  try {
    const home = (await homeApi.getData()).data || {}
    let activeRecruit = null
    try {
      activeRecruit = (await recruitApi.current()).data
    } catch {}
    homeData.value = {
      ...home,
      latestArticles: home.latestArticles || home.notices || [],
      upcomingActivities: home.upcomingActivities || home.latestActivities || [],
      recommendedWorks: home.recommendedWorks || home.featuredWorks || [],
      activeRecruit
    }
    await nextTick()
    refreshRevealSections()
  } catch {
    homeData.value = {
      latestArticles: [],
      upcomingActivities: [],
      recommendedWorks: [],
      activeRecruit: null
    }
    await nextTick()
    refreshRevealSections()
  }
})

onUnmounted(() => {
  cleanupHomeMotion?.()
})

const latestArticles = computed(() => homeData.value?.latestArticles || [])
const upcomingActivities = computed(() => homeData.value?.upcomingActivities || [])
const recommendedWorks = computed(() => homeData.value?.recommendedWorks || [])
const activeRecruit = computed(() => homeData.value?.activeRecruit || null)
const newsSideItems = computed(() => latestArticles.value.slice(1, 6))
const newsPlaceholderCount = computed(() => Math.max(0, 5 - newsSideItems.value.length))

const recruitIntro = computed(() => {
  const text = plainText(activeRecruit.value?.intro || '')
  return truncate(text, 118)
})

const heroStats = computed(() => [
  { num: `${latestArticles.value.length}+`, label: '最新公告' },
  { num: `${upcomingActivities.value.length}+`, label: '活动动态' },
  { num: `${recommendedWorks.value.length}+`, label: '精选作品' },
  { num: activeRecruit.value ? '开放中' : '待开放', label: '招新状态' },
])

const scienceItems = [
  { index: '01', title: '基础天文', desc: '理解恒星、行星、星系和天球坐标，建立观星的第一套知识框架。' },
  { index: '02', title: '四季星图', desc: '从春夏秋冬的代表星座开始，学会在真实夜空中定位方向。' },
  { index: '03', title: '流星雨日历', desc: '记录全年重要流星雨的极大期、观测条件和避光建议。' },
  { index: '04', title: '观星技巧', desc: '学习选址、暗适应、星图软件和基础设备使用。' },
  { index: '05', title: '日食月食', desc: '认识日月食的成因、类型，以及安全观测方法。' },
  { index: '06', title: '行星介绍', desc: '了解太阳系主要行星的特征和适合观测的时段。' },
]

function formatDate(value) {
  if (!value) return ''
  return new Date(value).toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

function newsSummary(article) {
  const text = plainText(article?.summary || article?.content || '点击查看公告详情。')
  return truncate(text, 48)
}

function activityTypeLabel(type) {
  const labels = {
    OFFLINE: '线下活动',
    ONLINE: '线上活动',
    OBSERVATION: '观星活动',
    LECTURE: '讲座',
    OTHER: '其他'
  }
  return labels[type] || type || '活动'
}

function signupStatus(activity) {
  if (!activity.signupEnabled) return '仅展示'
  const now = Date.now()
  if (activity.signupEnd && new Date(activity.signupEnd).getTime() < now) return '报名结束'
  if (activity.signupStart && new Date(activity.signupStart).getTime() > now) return '即将开放'
  return '报名中'
}

function signupTag(activity) {
  const status = signupStatus(activity)
  if (status === '报名中') return 'tag-success'
  if (status === '即将开放') return 'tag-warning'
  return 'tag-muted'
}

function plainText(html) {
  return String(html)
    .replace(/<style[\s\S]*?<\/style>/gi, '')
    .replace(/<script[\s\S]*?<\/script>/gi, '')
    .replace(/<[^>]+>/g, ' ')
    .replace(/&nbsp;/g, ' ')
    .replace(/&amp;/g, '&')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/\s+/g, ' ')
    .trim()
}

function truncate(text, length) {
  if (!text) return '招新信息正在整理中，欢迎关注天问天文社后续通知。'
  return text.length > length ? `${text.slice(0, length)}...` : text
}

function setupHomeMotion() {
  motionReady.value = true

  let revealObserver = null
  let mutationObserver = null
  const observedSections = new WeakSet()

  const observeRevealSections = () => {
    const sections = document.querySelectorAll('.home-page .reveal-section')

    sections.forEach((section) => {
      if (observedSections.has(section)) return

      observedSections.add(section)
      if (revealObserver) {
        revealObserver.observe(section)
      } else {
        section.classList.add('is-visible')
      }
    })
  }

  refreshRevealSections = observeRevealSections

  if ('IntersectionObserver' in window) {
    revealObserver = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting) return

        entry.target.classList.add('is-visible')
        revealObserver.unobserve(entry.target)
      })
    }, {
      threshold: 0.18,
      rootMargin: '0px 0px -12% 0px'
    })
  }

  requestAnimationFrame(observeRevealSections)

  const homeRoot = document.querySelector('.home-page')
  if ('MutationObserver' in window && homeRoot) {
    mutationObserver = new MutationObserver(observeRevealSections)
    mutationObserver.observe(homeRoot, { childList: true })
  }

  return () => {
    revealObserver?.disconnect()
    mutationObserver?.disconnect()
    refreshRevealSections = () => {}
    motionReady.value = false
  }
}

function scrollToNextSection() {
  const target = document.querySelector('.news-section')
  if (!target) return

  window.scrollTo({
    top: getTargetTop(target) - getNavOffset(),
    behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth'
  })
}

function getTargetTop(target) {
  return Math.round(target.getBoundingClientRect().top + window.scrollY)
}

function getNavOffset() {
  const navHeight = Number.parseInt(getComputedStyle(document.documentElement).getPropertyValue('--nav-height'), 10) || 64
  return navHeight + 18
}
</script>

<style scoped>
.home-page {
  position: relative;
  overflow: hidden;
}

.home-page.motion-ready .reveal-section {
  opacity: 0;
  transform: translateY(58px);
  transition:
    opacity .72s cubic-bezier(.22, .61, .36, 1),
    transform .72s cubic-bezier(.22, .61, .36, 1);
  will-change: opacity, transform;
}

.home-page.motion-ready .reveal-section.is-visible {
  opacity: 1;
  transform: translateY(0);
}

.hero {
  position: relative;
  min-height: 100vh;
  display: grid;
  place-items: center;
  overflow: hidden;
  padding: var(--nav-height) 0 4rem;
}

.home-page > .section {
  padding-top: calc(var(--sp-16) + var(--nav-height) + 1.25rem);
  scroll-margin-top: calc(var(--nav-height) + 1.5rem);
}

.hero::before {
  content: '';
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse at 50% 43%, rgba(2, 7, 18, .5) 0%, rgba(2, 7, 18, .26) 38%, transparent 70%),
    linear-gradient(180deg, rgba(3, 7, 17, .12), rgba(3, 7, 17, .66)),
    radial-gradient(ellipse at 50% 42%, rgba(79, 142, 247, .14), transparent 46%);
  pointer-events: none;
}

.hero-orbits {
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: .72;
}

.orbit {
  position: absolute;
  left: 50%;
  top: 48%;
  width: 74vw;
  max-width: 1040px;
  aspect-ratio: 2.8 / 1;
  border: 1px solid rgba(108, 166, 255, .16);
  border-radius: 50%;
  transform: translate(-50%, -50%) rotate(-14deg);
  animation: orbitDrift 18s ease-in-out infinite alternate;
}

.orbit-b {
  width: 56vw;
  top: 45%;
  transform: translate(-50%, -50%) rotate(16deg);
  animation-duration: 22s;
}

.orbit-c {
  width: 38vw;
  top: 52%;
  border-style: dashed;
  animation-duration: 26s;
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 920px;
  isolation: isolate;
  animation: heroEnter .9s ease both;
}

.hero-content::before {
  content: '';
  position: absolute;
  inset: -2.6rem -4.8rem -2.2rem;
  z-index: -1;
  background: radial-gradient(ellipse at center, rgba(2, 7, 18, .5), rgba(2, 7, 18, .2) 52%, transparent 74%);
  pointer-events: none;
}

.hero-kicker {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 38px;
  padding: 0 1.25rem;
  margin-bottom: 1.35rem;
  border: 1px solid rgba(79, 142, 247, .34);
  border-radius: var(--radius-full);
  background: rgba(9, 24, 52, .48);
  color: #bfdaff;
  font-size: .86rem;
  font-weight: 650;
  text-shadow: 0 1px 12px rgba(0, 0, 0, .42);
}

.hero-title {
  font-size: 4.8rem;
  line-height: 1.16;
  font-weight: 900;
  margin-bottom: 1.2rem;
  color: #f7fbff;
  text-shadow:
    0 2px 10px rgba(0, 0, 0, .64),
    0 0 52px rgba(79, 142, 247, .36);
}

.hero-title span {
  color: #b9c8ff;
}

.hero-desc {
  max-width: 680px;
  margin: 0 auto 2rem;
  color: #c2cdea;
  font-size: 1.04rem;
  font-weight: 500;
  text-shadow: 0 2px 14px rgba(0, 0, 0, .7);
}

.hero-btns {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 1rem;
  margin-bottom: 2.8rem;
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(120px, 1fr));
  gap: 1px;
  max-width: 720px;
  margin: 0 auto;
  border: 1px solid rgba(102, 164, 255, .24);
  background: rgba(79, 142, 247, .16);
  box-shadow: 0 18px 46px rgba(0, 0, 0, .18);
}

.stat {
  padding: 1.05rem .8rem;
  background: rgba(5, 12, 28, .76);
}

.stat-num {
  display: block;
  font-family: var(--font-display);
  font-size: 1.55rem;
  color: var(--color-primary);
  font-weight: 800;
}

.stat-label {
  display: block;
  margin-top: .25rem;
  color: #8fa4c9;
  font-size: .8rem;
}

.hero-scanline {
  position: absolute;
  left: 0;
  right: 0;
  top: 50%;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(132, 203, 255, .22), transparent);
  animation: scanMove 5s ease-in-out infinite;
}

.hero-scroll-hint {
  position: absolute;
  bottom: 2rem;
  left: 50%;
  transform: translateX(-50%);
  display: grid;
  justify-items: center;
  gap: .6rem;
  padding: .25rem .45rem;
  border: 0;
  background: transparent;
  color: #8295b6;
  cursor: pointer;
  font-size: .78rem;
  transition: color .22s ease, opacity .22s ease, transform .22s ease;
}

.hero-scroll-hint:hover {
  color: #bcd6ff;
  transform: translateX(-50%) translateY(-4px);
}

.hero-scroll-hint:focus-visible {
  outline: 1px solid rgba(132, 203, 255, .58);
  outline-offset: 8px;
  border-radius: var(--radius-full);
}

.hero-scroll-hint span {
  letter-spacing: .08em;
}

.hero-scroll-hint i {
  width: 1px;
  height: 42px;
  background: linear-gradient(to bottom, rgba(79,142,247,.55), transparent);
  animation: hintPulse 1.8s ease-in-out infinite;
}

.reveal-section {
  position: relative;
  z-index: 1;
}

.news-section,
.works-section {
  background: linear-gradient(180deg, transparent, rgba(9, 18, 36, .46), transparent);
}

.news-grid,
.skeleton-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.04fr) minmax(360px, .96fr);
  align-items: stretch;
  gap: 1.35rem;
}

.news-card,
.news-item,
.activity-card,
.work-item {
  cursor: pointer;
}

.news-card-img {
  height: 214px;
  overflow: hidden;
}

.news-card-img img,
.activity-cover img,
.work-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform .42s ease;
}

.news-card:hover img,
.activity-card:hover img,
.work-item:hover img {
  transform: scale(1.045);
}

.image-placeholder {
  height: 100%;
  display: grid;
  place-items: center;
  color: var(--color-text-muted);
  background: linear-gradient(135deg, rgba(79,142,247,.1), rgba(246,200,61,.08));
  font-family: var(--font-display);
}

.news-card-body,
.activity-body {
  padding: 1.2rem;
}

.news-card-body {
  min-height: 150px;
}

.news-card-body h3,
.activity-body h3 {
  margin: .65rem 0 .45rem;
  font-size: 1.05rem;
  line-height: 1.45;
}

.news-card-body p,
.activity-body p,
.science-card p,
.recruit-cta-text p {
  color: var(--color-text-secondary);
  font-size: .9rem;
  line-height: 1.7;
}

.news-date {
  display: inline-block;
  margin-top: .7rem;
  color: var(--color-text-muted);
  font-size: .78rem;
}

.news-list {
  display: flex;
  flex-direction: column;
  gap: .55rem;
  min-height: 100%;
}

.news-list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 34px;
  padding: 0 .15rem .2rem;
  color: #d9e8ff;
  font-weight: 700;
}

.news-list-header em {
  color: #7f91b2;
  font-size: .78rem;
  font-style: normal;
  font-weight: 500;
}

.news-item {
  display: flex;
  align-items: center;
  gap: .85rem;
  min-height: 58px;
  padding: .76rem .95rem;
  background: rgba(7, 16, 35, .7);
  border-color: rgba(91, 151, 240, .18);
}

.news-item:hover {
  background: rgba(13, 28, 58, .82);
}

.news-index {
  width: 28px;
  flex: 0 0 28px;
  color: #5da2ff;
  font-family: var(--font-display);
  font-size: .84rem;
  font-weight: 800;
  text-align: center;
}

.news-index.muted {
  color: rgba(93, 162, 255, .34);
}

.news-item-content {
  flex: 1;
  min-width: 0;
}

.news-item-content strong {
  display: block;
  overflow: hidden;
  color: #b9c9e8;
  font-size: .9rem;
  font-weight: 650;
  line-height: 1.35;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.news-item-content p {
  overflow: hidden;
  margin-top: .16rem;
  color: #647797;
  font-size: .76rem;
  line-height: 1.4;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.news-item-date {
  flex: 0 0 auto;
  color: #5d6f8f;
  font-size: .76rem;
  white-space: nowrap;
}

.news-item-placeholder {
  cursor: default;
  opacity: .68;
}

.news-item-placeholder:hover {
  transform: none;
  box-shadow: none;
  border-color: rgba(91, 151, 240, .18);
  background: rgba(7, 16, 35, .7);
}

.view-more {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: .45rem;
  min-height: 42px;
  margin-top: .25rem;
  padding: .7rem .85rem;
  border: 1px solid rgba(79,142,247,.22);
  border-radius: var(--radius-md);
  background: rgba(79, 142, 247, .07);
  color: var(--color-primary);
  font-size: .9rem;
  font-weight: 650;
  transition: background .2s ease, border-color .2s ease, transform .2s ease;
}

.view-more:hover {
  background: rgba(79, 142, 247, .13);
  border-color: rgba(79,142,247,.38);
  transform: translateY(-1px);
}

.activities-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 1.25rem;
}

.activity-cover {
  position: relative;
  height: 188px;
  overflow: hidden;
}

.activity-type-badge {
  position: absolute;
  top: .8rem;
  left: .8rem;
  padding: .22rem .65rem;
  border: 1px solid rgba(132,203,255,.26);
  border-radius: var(--radius-full);
  background: rgba(4,10,24,.72);
  color: #bcd6ff;
  font-size: .76rem;
}

.activity-meta {
  display: flex;
  flex-wrap: wrap;
  gap: .8rem;
  margin-bottom: .55rem;
  color: var(--color-text-muted);
  font-size: .78rem;
}

.activity-body .tag {
  margin-top: .85rem;
}

.works-masonry {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 1rem;
}

.work-item {
  position: relative;
  aspect-ratio: 16 / 9;
  min-height: 210px;
}

.work-overlay {
  position: absolute;
  inset: auto 0 0;
  padding: 2rem 1rem 1rem;
  background: linear-gradient(to top, rgba(3,7,17,.94), transparent);
}

.work-overlay h3 {
  font-size: .98rem;
  font-weight: 650;
}

.work-overlay span {
  color: var(--color-text-secondary);
  font-size: .78rem;
}

.recruit-cta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 2rem;
  padding: 2.8rem;
  border: 1px solid rgba(246, 200, 61, .28);
  border-radius: var(--radius-lg);
  background:
    linear-gradient(135deg, rgba(13, 22, 46, .9), rgba(18, 16, 52, .9)),
    repeating-linear-gradient(90deg, rgba(246,200,61,.07) 0 1px, transparent 1px 80px);
}

.recruit-label {
  color: var(--color-gold);
  border-color: rgba(246,200,61,.3);
  background: rgba(246,200,61,.08);
}

.recruit-cta-text {
  max-width: 660px;
}

.recruit-cta-text h2 {
  margin: 1rem 0 .85rem;
  color: var(--color-gold);
  font-size: 2rem;
  font-weight: 800;
}

.recruit-time {
  margin-top: 1rem;
  color: var(--color-text-muted);
  font-size: .86rem;
}

.recruit-cta-action {
  display: grid;
  justify-items: center;
  gap: 1.3rem;
}

.recruit-beacon {
  position: relative;
  width: 84px;
  height: 84px;
  display: grid;
  place-items: center;
}

.recruit-beacon span,
.recruit-beacon i {
  position: absolute;
  border-radius: 50%;
}

.recruit-beacon span {
  inset: 0;
  border: 1px solid rgba(246,200,61,.28);
  animation: beacon 2.4s ease-in-out infinite;
}

.recruit-beacon i {
  width: 14px;
  height: 14px;
  background: var(--color-gold);
  box-shadow: 0 0 26px rgba(246,200,61,.85);
}

.science-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 1rem;
}

.science-card {
  min-height: 168px;
  padding: 1.35rem;
  display: flex;
  flex-direction: column;
  gap: .7rem;
}

.science-index {
  color: var(--color-primary);
  font-family: var(--font-display);
  font-weight: 800;
}

.science-card h3 {
  font-size: 1.02rem;
}

.section-action {
  margin-top: 2rem;
  text-align: center;
}

.empty-state {
  padding: 3rem;
  text-align: center;
  color: var(--color-text-muted);
}

.empty-state span {
  display: block;
  margin-bottom: .5rem;
  color: var(--color-text-secondary);
  font-weight: 650;
}

.skeleton.block {
  height: 300px;
}

.skeleton-list {
  display: grid;
  gap: .8rem;
}

.skeleton.row {
  height: 68px;
}

.activity-skeleton {
  height: 330px;
}

.work-skeleton {
  height: 100%;
}

@keyframes heroEnter {
  from { opacity: 0; transform: translateY(26px) scale(.985); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

@keyframes orbitDrift {
  from { opacity: .45; }
  to { opacity: .78; }
}

@keyframes scanMove {
  0%, 100% { transform: translateY(-38vh); opacity: .12; }
  50% { transform: translateY(34vh); opacity: .42; }
}

@keyframes hintPulse {
  0%, 100% { opacity: .35; transform: scaleY(.72); }
  50% { opacity: 1; transform: scaleY(1); }
}

@keyframes beacon {
  0%, 100% { transform: scale(.9); opacity: .45; }
  50% { transform: scale(1.12); opacity: .95; }
}

@media (prefers-reduced-motion: reduce) {
  .home-page.motion-ready .reveal-section {
    opacity: 1;
    transform: none;
    transition: none;
  }
  .hero-scroll-hint {
    transition: none;
  }
  .hero-scroll-hint:hover {
    transform: translateX(-50%);
  }
}

@media (max-width: 980px) {
  .hero-title {
    font-size: 3.4rem;
  }
  .hero-stats,
  .activities-grid,
  .science-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .news-grid {
    grid-template-columns: 1fr;
  }
  .works-masonry {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .recruit-cta {
    align-items: flex-start;
    flex-direction: column;
  }
}

@media (max-width: 640px) {
  .hero {
    min-height: 760px;
  }
  .hero-title {
    font-size: 2.55rem;
  }
  .hero-stats,
  .news-grid,
  .activities-grid,
  .science-grid,
  .works-masonry {
    grid-template-columns: 1fr;
  }
  .work-item {
    min-height: 220px;
  }
  .news-item {
    align-items: flex-start;
    flex-wrap: wrap;
  }
  .news-item-date {
    margin-left: 2.7rem;
  }
  .recruit-cta {
    padding: 1.4rem;
  }
}
</style>
