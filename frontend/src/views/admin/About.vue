<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <div class="toolbar-heading">
        <strong>关于我们</strong>
        <span>前台简介、标语与数据指标</span>
      </div>
      <button class="btn btn-primary" type="button" :disabled="loading || saving" @click="save">
        {{ saving ? '保存中...' : '保存配置' }}
      </button>
    </div>

    <div v-if="loading" class="card loading-card">加载中...</div>

    <form v-else class="config-layout" @submit.prevent="save">
      <section class="card form-card">
        <div class="card-header">
          <h3>基础信息</h3>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">页面标题 *</label>
            <input class="form-control" v-model="form.heroTitle" required />
          </div>
          <div class="form-group">
            <label class="form-label">社团名称 *</label>
            <input class="form-control" v-model="form.clubName" required />
          </div>
        </div>
        <div class="form-group">
          <label class="form-label">顶部副标题 *</label>
          <input class="form-control" v-model="form.heroSubtitle" required />
        </div>
      </section>

      <section class="card form-card">
        <div class="card-header">
          <h3>我们简介</h3>
          <button class="action-btn" type="button" @click="addParagraph">新增段落</button>
        </div>
        <div class="paragraph-list">
          <div class="paragraph-editor" v-for="(paragraph, index) in form.introParagraphs" :key="index">
            <textarea
              class="form-control"
              v-model="form.introParagraphs[index]"
              rows="4"
              :placeholder="`简介段落 ${index + 1}`"
            />
            <button
              class="icon-btn danger"
              type="button"
              title="删除段落"
              :disabled="form.introParagraphs.length <= 1"
              @click="removeParagraph(index)"
            >
              ×
            </button>
          </div>
        </div>
      </section>

      <section class="card form-card">
        <div class="card-header">
          <h3>数据指标</h3>
          <button class="action-btn" type="button" @click="addStat">添加指标</button>
        </div>
        <div class="stat-list">
          <div class="stat-row" v-for="(item, index) in form.stats" :key="index">
            <input class="form-control stat-value" v-model="item.value" placeholder="数值，如 200+" />
            <input class="form-control" v-model="item.label" placeholder="名称，如 累计成员" />
            <button
              class="icon-btn danger"
              type="button"
              title="删除指标"
              :disabled="form.stats.length <= 1"
              @click="removeStat(index)"
            >
              ×
            </button>
          </div>
        </div>
      </section>

      <section class="card preview-card">
        <div class="card-header">
          <h3>前台预览</h3>
        </div>
        <div class="preview-hero">
          <span class="section-label">ABOUT TIANWEN</span>
          <h2>{{ form.heroTitle || '关于我们' }}</h2>
          <p>{{ form.heroSubtitle || '以观测连接科学，以社团凝聚热爱。' }}</p>
        </div>
        <div class="preview-profile">
          <span class="section-label">CLUB PROFILE</span>
          <h3>{{ form.clubName || '天问天文社' }}</h3>
          <p v-for="(paragraph, index) in cleanedParagraphs" :key="index">{{ paragraph }}</p>
          <div class="preview-stats">
            <div v-for="(item, index) in cleanedStats" :key="index">
              <strong>{{ item.value }}</strong>
              <span>{{ item.label }}</span>
            </div>
          </div>
        </div>
      </section>

      <div class="form-footer">
        <button class="btn btn-ghost" type="button" :disabled="saving" @click="loadConfig">重置</button>
        <button class="btn btn-primary" type="submit" :disabled="saving">
          {{ saving ? '保存中...' : '保存配置' }}
        </button>
      </div>
    </form>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { aboutApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()
const loading = ref(false)
const saving = ref(false)

const defaultForm = () => ({
  heroTitle: '关于我们',
  heroSubtitle: '以观测连接科学，以社团凝聚热爱。',
  clubName: '天问天文社',
  introParagraphs: [
    '天问天文社是面向全校学生开放的天文与科学实践社团，长期组织观星、讲座、天文摄影、科普创作和器材实践活动。我们希望把看似遥远的星空，变成每一位同学都能亲自观察、记录和讨论的真实经验。',
    '社团以“仰望星空，探索宇宙，追光同行”为核心标语，重视基础学习，也鼓励成员在摄影、科普、活动策划和设备维护中找到自己的位置。'
  ],
  stats: [
    { value: '2019', label: '成立时间' },
    { value: '200+', label: '累计成员' },
    { value: '6', label: '职能方向' },
    { value: '30+', label: '年度活动' }
  ]
})

const form = ref(defaultForm())

const cleanedParagraphs = computed(() => normalizeParagraphs(form.value.introParagraphs))
const cleanedStats = computed(() => normalizeStats(form.value.stats))

function normalizeConfig(data = {}) {
  const defaults = defaultForm()
  return {
    heroTitle: data.heroTitle || defaults.heroTitle,
    heroSubtitle: data.heroSubtitle || defaults.heroSubtitle,
    clubName: data.clubName || defaults.clubName,
    introParagraphs: normalizeParagraphs(data.introParagraphs).length
      ? normalizeParagraphs(data.introParagraphs)
      : defaults.introParagraphs,
    stats: normalizeStats(data.stats).length ? normalizeStats(data.stats) : defaults.stats
  }
}

function normalizeParagraphs(paragraphs = []) {
  return Array.isArray(paragraphs)
    ? paragraphs.map(item => String(item || '').trim()).filter(Boolean)
    : []
}

function normalizeStats(stats = []) {
  return Array.isArray(stats)
    ? stats
      .map(item => ({
        value: String(item?.value || '').trim(),
        label: String(item?.label || '').trim()
      }))
      .filter(item => item.value && item.label)
    : []
}

async function loadConfig() {
  loading.value = true
  try {
    const res = await aboutApi.adminDetail()
    form.value = normalizeConfig(res.data || {})
  } catch (e) {
    toast.error(e.response?.data?.message || '加载失败')
    form.value = defaultForm()
  } finally {
    loading.value = false
  }
}

function addParagraph() {
  form.value.introParagraphs.push('')
}

function removeParagraph(index) {
  if (form.value.introParagraphs.length <= 1) return
  form.value.introParagraphs.splice(index, 1)
}

function addStat() {
  form.value.stats.push({ value: '', label: '' })
}

function removeStat(index) {
  if (form.value.stats.length <= 1) return
  form.value.stats.splice(index, 1)
}

async function save() {
  const introParagraphs = normalizeParagraphs(form.value.introParagraphs)
  const stats = normalizeStats(form.value.stats)
  if (!introParagraphs.length) {
    toast.error('请至少填写一段简介')
    return
  }
  if (!stats.length) {
    toast.error('请至少填写一个数据指标')
    return
  }

  const defaults = defaultForm()
  const payload = {
    heroTitle: String(form.value.heroTitle || '').trim() || defaults.heroTitle,
    heroSubtitle: String(form.value.heroSubtitle || '').trim() || defaults.heroSubtitle,
    clubName: String(form.value.clubName || '').trim() || defaults.clubName,
    introParagraphs,
    stats
  }

  saving.value = true
  try {
    const res = await aboutApi.update(payload)
    form.value = normalizeConfig(res.data || payload)
    toast.success('关于我们已更新')
  } catch (e) {
    toast.error(e.response?.data?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(loadConfig)
</script>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.page-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.toolbar-heading {
  display: grid;
  gap: .2rem;
}

.toolbar-heading strong {
  color: var(--color-text-primary);
  font-size: 1rem;
}

.toolbar-heading span {
  color: var(--color-text-muted);
  font-size: .82rem;
}

.loading-card {
  padding: 3rem;
  text-align: center;
  color: var(--color-text-muted);
}

.config-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 360px;
  gap: 1rem;
  align-items: start;
}

.form-card {
  padding: 1.4rem;
}

.form-card:nth-of-type(1),
.form-card:nth-of-type(2),
.form-card:nth-of-type(3),
.form-footer {
  grid-column: 1;
}

.preview-card {
  grid-column: 2;
  grid-row: 1 / span 4;
  padding: 1.4rem;
  position: sticky;
  top: 84px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1rem;
}

.card-header h3 {
  font-size: .98rem;
  font-weight: 600;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.paragraph-list,
.stat-list {
  display: grid;
  gap: .8rem;
}

.paragraph-editor {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 36px;
  gap: .65rem;
  align-items: start;
}

.stat-row {
  display: grid;
  grid-template-columns: 140px minmax(0, 1fr) 36px;
  gap: .65rem;
  align-items: center;
}

.action-btn {
  padding: 6px 12px;
  border-radius: var(--radius-sm);
  background: rgba(79,142,247,.1);
  border: 1px solid rgba(79,142,247,.2);
  color: var(--color-primary);
  font-size: .8rem;
  cursor: pointer;
}

.action-btn:hover {
  background: rgba(79,142,247,.18);
}

.icon-btn {
  width: 36px;
  height: 36px;
  display: grid;
  place-items: center;
  border-radius: var(--radius-sm);
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
  background: rgba(255,255,255,.04);
  font-size: 1.1rem;
  transition: all .2s;
}

.icon-btn:hover:not(:disabled) {
  color: var(--color-text-primary);
  border-color: var(--color-border-hover);
}

.icon-btn.danger:hover:not(:disabled) {
  color: var(--color-danger);
  border-color: rgba(248,113,113,.35);
  background: rgba(248,113,113,.1);
}

.icon-btn:disabled {
  opacity: .35;
  cursor: not-allowed;
}

.preview-hero {
  padding-bottom: 1.2rem;
  border-bottom: 1px solid var(--color-border);
  text-align: center;
}

.preview-hero h2 {
  font-family: var(--font-display);
  font-size: 1.55rem;
  margin-bottom: .35rem;
}

.preview-hero p,
.preview-profile p {
  color: var(--color-text-secondary);
  font-size: .86rem;
  line-height: 1.8;
}

.preview-profile {
  padding-top: 1.2rem;
}

.preview-profile h3 {
  font-size: 1.25rem;
  margin-bottom: .75rem;
}

.preview-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: .8rem;
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid var(--color-border);
}

.preview-stats strong {
  display: block;
  color: var(--color-primary);
  font-family: var(--font-display);
  font-size: 1.1rem;
}

.preview-stats span {
  color: var(--color-text-muted);
  font-size: .78rem;
}

.form-footer {
  display: flex;
  justify-content: flex-end;
  gap: .75rem;
}

@media (max-width: 1100px) {
  .config-layout {
    grid-template-columns: 1fr;
  }

  .form-card:nth-of-type(1),
  .form-card:nth-of-type(2),
  .form-card:nth-of-type(3),
  .preview-card,
  .form-footer {
    grid-column: 1;
  }

  .preview-card {
    grid-row: auto;
    position: static;
  }
}

@media (max-width: 640px) {
  .form-row,
  .stat-row,
  .paragraph-editor {
    grid-template-columns: 1fr;
  }

  .icon-btn {
    width: 100%;
  }
}
</style>
