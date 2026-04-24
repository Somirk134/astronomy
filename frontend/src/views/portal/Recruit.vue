<template>
  <div class="page-wrapper">
    <section class="page-hero recruit-hero">
      <div class="container hero-inner">
        <span class="section-label gold-label">RECRUIT</span>
        <h1 class="page-hero-title text-gold">招新专栏</h1>
        <p class="page-hero-sub">加入天问，把第一次认真看星空变成长期同行。</p>
      </div>
    </section>

    <div class="container section" v-if="batch">
      <section class="card recruit-overview">
        <div class="overview-main">
          <div class="overview-kicker">
            <span class="section-label gold-label">RECRUIT {{ currentYear }}</span>
            <span class="tag" :class="statusClass">{{ statusLabel }}</span>
          </div>
          <h2>{{ batch.title }}</h2>
          <div class="overview-meta">
            <span><LineIcon name="calendar" size="17" /> {{ fmtDate(batch.startTime) }} 至 {{ fmtDate(batch.endTime) }}</span>
            <span v-if="batch.qqGroup"><LineIcon name="message" size="17" /> 社团交流群 {{ batch.qqGroup }}</span>
          </div>
          <div class="intro-text">
            <p v-for="paragraph in introParagraphs" :key="paragraph">{{ paragraph }}</p>
          </div>
        </div>
        <div class="overview-panel">
          <LineIcon name="orbit" size="38" />
          <strong>报名流程</strong>
          <span>填写申请</span>
          <span>管理端审核</span>
          <span>通过后按设置公示姓名</span>
        </div>
      </section>

      <section class="recruit-directions">
        <article class="card direction-card" v-for="item in directions" :key="item.title">
          <LineIcon :name="item.icon" size="24" />
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
        </article>
      </section>

      <section class="card signup-section" id="recruit-form">
        <div class="form-heading">
          <span class="section-label">APPLICATION</span>
          <h2>报名申请</h2>
          <p>信息只用于社团招新审核。审核通过后，若你勾选同意，姓名会按当前招新批次设置公开展示。</p>
        </div>

        <div v-if="statusLabel !== '报名进行中'" class="form-unavailable">
          <LineIcon :name="statusLabel === '即将开放' ? 'calendar' : 'check'" size="34" />
          <strong>{{ statusLabel }}</strong>
          <p>{{ statusLabel === '即将开放' ? `开放时间：${fmtDate(batch.startTime)}` : '本期招新已结束，请关注下一期公告。' }}</p>
        </div>

        <form v-else @submit.prevent="submit" class="recruit-form">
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
              <label class="form-label">年级</label>
              <input class="form-control" v-model.trim="form.grade" placeholder="例如：2026级" />
            </div>
            <div class="form-group">
              <label class="form-label">班级</label>
              <input class="form-control" v-model.trim="form.className" placeholder="例如：计算机2班" />
            </div>
            <div class="form-group">
              <label class="form-label">联系方式（QQ / 微信）</label>
              <input class="form-control" v-model.trim="form.contactAccount" placeholder="便于审核后联系" />
            </div>
            <div class="form-group">
              <label class="form-label">意向部门</label>
              <select class="form-control" v-model="form.targetDepartment">
                <option value="">暂不确定</option>
                <option v-for="dept in depts" :key="dept" :value="dept">{{ dept }}</option>
              </select>
            </div>
            <div class="form-group">
              <label class="form-label">天文基础</label>
              <select class="form-control" v-model="form.hasBasis">
                <option v-for="item in basisOptions" :key="item" :value="item">{{ item }}</option>
              </select>
            </div>
            <div class="form-group">
              <label class="form-label">感兴趣的方向</label>
              <input class="form-control" v-model.trim="form.interestDirection" placeholder="例如：观测、摄影、科普、器材" />
            </div>
            <div class="form-group full">
              <label class="form-label">自我介绍</label>
              <textarea class="form-control" v-model.trim="form.selfIntro" rows="5" placeholder="简单介绍你为什么想加入天问，以及希望尝试的方向。" />
            </div>
          </div>
          <label class="form-check">
            <input type="checkbox" v-model="form.agreePublicName" />
            <span>同意在审核通过后公开显示我的姓名</span>
          </label>
          <div class="form-actions">
            <button type="submit" class="btn btn-primary" :disabled="submitting">
              <LineIcon name="send" size="17" />
              {{ submitting ? '提交中...' : '提交报名' }}
            </button>
          </div>
        </form>
      </section>

      <section class="recruit-bottom">
        <article class="card contact-card" v-if="hasContact">
          <div class="card-title">
            <LineIcon name="phone" size="22" />
            <h3>联系方式</h3>
          </div>
          <div class="contact-row" v-if="batch.contactName">
            <span>负责人</span>
            <strong>{{ batch.contactName }}</strong>
          </div>
          <div class="contact-row" v-if="batch.contactAccount">
            <span>联系账号</span>
            <strong>{{ batch.contactAccount }}</strong>
          </div>
          <div class="contact-row" v-if="batch.qqGroup">
            <span>QQ群</span>
            <strong>{{ batch.qqGroup }}</strong>
          </div>
        </article>

        <article class="card accepted-list" v-if="publicNames.length">
          <div class="card-title">
            <LineIcon name="check" size="22" />
            <h3>已通过名单</h3>
          </div>
          <div class="names-grid">
            <span class="name-badge" v-for="name in publicNames" :key="name">{{ name }}</span>
          </div>
        </article>
      </section>
    </div>

    <div v-else-if="loading" class="container section">
      <div class="skeleton loading-card"></div>
    </div>

    <div v-else class="container section empty-state">
      <LineIcon name="planet" size="42" />
      <h2>暂无开放中的招新</h2>
      <p>请关注新闻公告，我们会在新一期招新开始前发布通知。</p>
      <router-link to="/news" class="btn btn-outline">查看公告</router-link>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import LineIcon from '@/components/common/LineIcon.vue'
import { recruitApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()
const batch = ref(null)
const loading = ref(true)
const submitting = ref(false)
const publicNames = ref([])
const currentYear = new Date().getFullYear()

const depts = ['秘书部', '宣传部', '观测部', '摄影部', '科普部', '财务部']
const basisOptions = ['无基础，从零开始', '略有了解', '有一定基础', '基础较强']
const directions = [
  { icon: 'telescope', title: '观测记录', desc: '参与月面、行星、流星雨和深空目标观测，学习记录方法。' },
  { icon: 'camera', title: '天文摄影', desc: '尝试相机、手机、望远镜和后期处理，整理自己的星空作品。' },
  { icon: 'book', title: '科普表达', desc: '撰写推文、制作讲座内容，把复杂天文知识讲清楚。' },
  { icon: 'department', title: '活动组织', desc: '参与招新、观星夜、讲座和校内联动活动的执行。' }
]

const form = ref({
  realName: '',
  grade: '',
  className: '',
  phone: '',
  contactAccount: '',
  targetDepartment: '',
  hasBasis: basisOptions[0],
  interestDirection: '',
  selfIntro: '',
  agreePublicName: false
})

const statusLabel = computed(() => {
  if (!batch.value) return ''
  const now = Date.now()
  if (batch.value.endTime && new Date(batch.value.endTime).getTime() < now) return '招新已结束'
  if (batch.value.startTime && new Date(batch.value.startTime).getTime() > now) return '即将开放'
  return '报名进行中'
})

const statusClass = computed(() => {
  if (statusLabel.value === '报名进行中') return 'tag-success'
  if (statusLabel.value === '即将开放') return 'tag-warning'
  return 'tag-muted'
})

const introParagraphs = computed(() => {
  const fallback = '天问天文社欢迎对宇宙、科学、摄影和科普感兴趣的同学加入。没有基础也没关系，我们会从星图、望远镜和基础天文知识开始。'
  const text = cleanRichText(batch.value?.intro || fallback)
  return text.split(/\n+/).map(item => item.trim()).filter(Boolean)
})

const hasContact = computed(() => Boolean(batch.value?.contactName || batch.value?.contactAccount || batch.value?.qqGroup))

function decodeHtml(value) {
  return String(value || '')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&amp;/g, '&')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&nbsp;/g, ' ')
}

function cleanRichText(value) {
  return decodeHtml(value)
    .replace(/<br\s*\/?>/gi, '\n')
    .replace(/<\/p>/gi, '\n')
    .replace(/<[^>]+>/g, '')
    .replace(/\r/g, '')
    .replace(/\n{2,}/g, '\n')
    .trim()
}

function fmtDate(date) {
  return date ? new Date(date).toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' }) : '待定'
}

function resetForm() {
  form.value = {
    realName: '',
    grade: '',
    className: '',
    phone: '',
    contactAccount: '',
    targetDepartment: '',
    hasBasis: basisOptions[0],
    interestDirection: '',
    selfIntro: '',
    agreePublicName: false
  }
}

async function loadPublicNames() {
  if (!batch.value?.id) return
  try {
    publicNames.value = (await recruitApi.getPublicNames(batch.value.id)).data || []
  } catch {
    publicNames.value = []
  }
}

async function submit() {
  submitting.value = true
  try {
    await recruitApi.signup(batch.value.id, { ...form.value })
    toast.success('报名已提交，请等待管理员审核。')
    resetForm()
    loadPublicNames()
  } catch (error) {
    toast.error(error.response?.data?.message || '提交失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  try {
    batch.value = (await recruitApi.current()).data
    if (batch.value?.publicNameMode !== 'NONE') await loadPublicNames()
  } catch {
    batch.value = null
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.page-hero {
  padding: calc(var(--nav-height) + 4rem) 0 4rem;
  border-bottom: 1px solid var(--color-border);
  background:
    radial-gradient(circle at 50% 0%, rgba(246, 200, 61, 0.12), transparent 36%),
    linear-gradient(180deg, rgba(10, 18, 34, 0.92), rgba(3, 7, 17, 0.5));
}

.hero-inner {
  text-align: center;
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

.gold-label {
  color: var(--color-gold);
  border-color: rgba(246, 200, 61, 0.28);
  background: rgba(246, 200, 61, 0.08);
}

.recruit-overview {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 2rem;
  padding: 2rem;
}

.overview-kicker,
.overview-meta {
  display: flex;
  gap: 0.8rem;
  align-items: center;
  flex-wrap: wrap;
}

.overview-main h2 {
  font-size: clamp(1.6rem, 3vw, 2.35rem);
  margin: 0.7rem 0 0.8rem;
}

.overview-meta span {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  color: var(--color-text-secondary);
  font-size: 0.9rem;
}

.intro-text {
  margin-top: 1.4rem;
  display: grid;
  gap: 0.8rem;
}

.intro-text p {
  color: var(--color-text-secondary);
  line-height: 1.9;
}

.overview-panel {
  display: grid;
  align-content: center;
  gap: 0.7rem;
  padding: 1.4rem;
  border: 1px solid rgba(246, 200, 61, 0.2);
  background: rgba(246, 200, 61, 0.05);
  border-radius: var(--radius-lg);
}

.overview-panel svg {
  color: var(--color-gold);
}

.overview-panel strong {
  font-size: 1.05rem;
}

.overview-panel span {
  color: var(--color-text-secondary);
  font-size: 0.86rem;
}

.recruit-directions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
  margin-top: 1.25rem;
}

.direction-card {
  padding: 1.25rem;
}

.direction-card svg {
  color: var(--color-primary);
  margin-bottom: 0.9rem;
}

.direction-card h3 {
  font-size: 1rem;
  margin-bottom: 0.5rem;
}

.direction-card p {
  color: var(--color-text-secondary);
  font-size: 0.84rem;
  line-height: 1.7;
}

.signup-section {
  margin-top: 1.5rem;
  padding: 2rem;
}

.form-heading {
  max-width: 720px;
  margin-bottom: 1.5rem;
}

.form-heading h2 {
  font-size: 1.5rem;
  margin-bottom: 0.55rem;
}

.form-heading p,
.form-unavailable p {
  color: var(--color-text-secondary);
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 1rem 1.25rem;
}

.form-group {
  margin-bottom: 0;
}

.form-group.full {
  grid-column: 1 / -1;
}

.form-check {
  display: inline-flex;
  gap: 0.55rem;
  align-items: center;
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
  margin-top: 1.4rem;
}

.form-unavailable {
  display: grid;
  justify-items: center;
  gap: 0.55rem;
  padding: 3rem 1rem;
  text-align: center;
}

.form-unavailable svg {
  color: var(--color-gold);
}

.recruit-bottom {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: 1rem;
  margin-top: 1.25rem;
}

.contact-card,
.accepted-list {
  padding: 1.25rem;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 0.65rem;
  margin-bottom: 1rem;
}

.card-title svg {
  color: var(--color-primary);
}

.card-title h3 {
  font-size: 1rem;
}

.contact-row {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  padding: 0.8rem 0;
  border-top: 1px solid rgba(79, 142, 247, 0.12);
}

.contact-row span {
  color: var(--color-text-muted);
}

.contact-row strong {
  color: var(--color-text-primary);
  text-align: right;
}

.names-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.name-badge {
  padding: 4px 12px;
  border-radius: var(--radius-full);
  border: 1px solid rgba(52, 211, 153, 0.25);
  background: rgba(52, 211, 153, 0.08);
  color: var(--color-success);
  font-size: 0.82rem;
}

.empty-state {
  display: grid;
  justify-items: center;
  gap: 0.8rem;
  text-align: center;
  color: var(--color-text-secondary);
}

.empty-state svg {
  color: var(--color-primary);
}

.loading-card {
  height: 420px;
  border-radius: var(--radius-lg);
}

@media (max-width: 980px) {
  .recruit-overview,
  .recruit-bottom {
    grid-template-columns: 1fr;
  }

  .recruit-directions {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .recruit-overview,
  .signup-section {
    padding: 1.4rem;
  }

  .recruit-directions,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .form-actions {
    justify-content: stretch;
  }

  .form-actions .btn {
    width: 100%;
    justify-content: center;
  }
}
</style>
