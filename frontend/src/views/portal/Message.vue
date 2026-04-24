<template>
  <div class="page-wrapper">
    <section class="page-hero">
      <div class="container hero-inner">
        <span class="section-label">INTERACTION</span>
        <h1 class="page-hero-title">留言互动</h1>
        <p class="page-hero-sub">提问、建议和活动咨询会进入后台审核，社团成员会统一答复。</p>
      </div>
    </section>

    <div class="container section">
      <section class="card compose-card">
        <div class="compose-heading">
          <LineIcon name="message" size="28" />
          <div>
            <h2>发起咨询</h2>
            <p>请留下清晰的问题或建议。联系方式为选填，仅用于后续沟通，不会公开展示。</p>
          </div>
        </div>

        <form @submit.prevent="submit" class="message-form">
          <div class="form-grid">
            <div class="form-group">
              <label class="form-label">昵称 *</label>
              <input class="form-control" v-model.trim="form.nickname" required placeholder="你的昵称" />
            </div>
            <div class="form-group">
              <label class="form-label">联系方式</label>
              <input class="form-control" v-model.trim="form.contact" placeholder="QQ / 微信 / 邮箱（选填）" />
            </div>
            <div class="form-group full">
              <label class="form-label">留言类型</label>
              <div class="type-options">
                <button
                  v-for="type in msgTypes"
                  :key="type.value"
                  type="button"
                  class="type-btn"
                  :class="{ active: form.messageType === type.value }"
                  @click="form.messageType = type.value"
                >
                  <LineIcon :name="type.icon" size="16" />
                  {{ type.label }}
                </button>
              </div>
            </div>
            <div class="form-group full">
              <label class="form-label">内容 *</label>
              <textarea class="form-control" v-model.trim="form.content" rows="6" required maxlength="1000" placeholder="请描述你的问题、建议或想了解的内容。" />
              <div class="char-count">{{ form.content.length }}/1000</div>
            </div>
          </div>
          <div class="form-actions">
            <button type="submit" class="btn btn-primary" :disabled="submitting">
              <LineIcon name="send" size="17" />
              {{ submitting ? '发送中...' : '提交留言' }}
            </button>
          </div>
        </form>
      </section>

      <section class="wall-section">
        <div class="wall-heading">
          <div>
            <span class="section-label">PUBLIC WALL</span>
            <h2>公开答疑墙</h2>
          </div>
          <span class="wall-count">{{ total }} 条已展示</span>
        </div>

        <div class="message-list" v-if="!loading && messages.length">
          <article class="card message-item" v-for="message in messages" :key="message.id">
            <div class="message-header">
              <div class="avatar">{{ avatarText(message.nickname) }}</div>
              <div class="message-title">
                <strong>{{ message.nickname }}</strong>
                <span class="tag" :class="typeClass(message.messageType)">{{ typeLabel(message.messageType) }}</span>
              </div>
              <time>{{ fmtDate(message.createdAt) }}</time>
            </div>
            <p class="message-content">{{ message.content }}</p>
            <div class="reply-box" v-if="message.replyContent">
              <span>社团回复</span>
              <p>{{ message.replyContent }}</p>
            </div>
          </article>
        </div>

        <div v-else-if="loading" class="message-list">
          <div class="skeleton message-skeleton" v-for="item in 3" :key="item"></div>
        </div>

        <div v-else class="empty-state">
          <LineIcon name="message" size="38" />
          <p>还没有公开留言，欢迎提交第一个问题。</p>
        </div>

        <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="load" />
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import LineIcon from '@/components/common/LineIcon.vue'
import Pagination from '@/components/common/Pagination.vue'
import { messageApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()
const messages = ref([])
const loading = ref(true)
const submitting = ref(false)
const page = ref(1)
const pageSize = 8
const total = ref(0)
const form = ref({ nickname: '', contact: '', messageType: 'QUESTION', content: '' })

const msgTypes = [
  { value: 'QUESTION', label: '提问', icon: 'message' },
  { value: 'SUGGESTION', label: '建议', icon: 'clipboard' },
  { value: 'PRAISE', label: '感谢', icon: 'star' },
  { value: 'OTHER', label: '其他', icon: 'info' }
]

function typeLabel(value) {
  return msgTypes.find(type => type.value === value)?.label || value
}

function typeClass(value) {
  const map = {
    QUESTION: 'tag-primary',
    SUGGESTION: 'tag-warning',
    PRAISE: 'tag-success',
    OTHER: 'tag-muted'
  }
  return map[value] || 'tag-muted'
}

function avatarText(name) {
  return (name || '?').slice(0, 1).toUpperCase()
}

function fmtDate(date) {
  return date ? new Date(date).toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' }) : ''
}

async function load() {
  loading.value = true
  try {
    const res = await messageApi.list({ page: page.value, size: pageSize, status: 'APPROVED' })
    messages.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || messages.value.length
  } catch {
    messages.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function submit() {
  submitting.value = true
  try {
    await messageApi.submit({ ...form.value })
    toast.success('留言已提交，审核通过后会公开展示。')
    form.value = { nickname: '', contact: '', messageType: 'QUESTION', content: '' }
    page.value = 1
    await load()
  } catch (error) {
    toast.error(error.response?.data?.message || '提交失败')
  } finally {
    submitting.value = false
  }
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

.compose-card {
  padding: 2rem;
}

.compose-heading {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.compose-heading svg {
  color: var(--color-primary);
}

.compose-heading h2,
.wall-heading h2 {
  font-size: 1.45rem;
}

.compose-heading p {
  color: var(--color-text-secondary);
  max-width: 720px;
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

.type-options {
  display: flex;
  gap: 0.6rem;
  flex-wrap: wrap;
}

.type-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 8px 14px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-full);
  color: var(--color-text-secondary);
  background: rgba(255, 255, 255, 0.04);
  transition: all 0.2s ease;
}

.type-btn.active {
  color: var(--color-primary);
  border-color: var(--color-primary);
  background: rgba(79, 142, 247, 0.12);
}

.char-count {
  text-align: right;
  color: var(--color-text-muted);
  font-size: 0.78rem;
  margin-top: 0.3rem;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 1.4rem;
}

.wall-section {
  margin-top: 3rem;
}

.wall-heading {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  align-items: end;
  margin-bottom: 1.2rem;
}

.wall-count {
  color: var(--color-text-muted);
  font-size: 0.86rem;
}

.message-list {
  display: grid;
  gap: 1rem;
}

.message-item {
  padding: 1.25rem;
}

.message-header {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 0.8rem;
  margin-bottom: 1rem;
}

.avatar {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: rgba(79, 142, 247, 0.12);
  border: 1px solid rgba(79, 142, 247, 0.28);
  color: var(--color-primary);
  font-weight: 700;
}

.message-title {
  display: flex;
  align-items: center;
  gap: 0.55rem;
  flex-wrap: wrap;
}

.message-header time {
  color: var(--color-text-muted);
  font-size: 0.8rem;
}

.message-content {
  color: var(--color-text-secondary);
  line-height: 1.8;
}

.reply-box {
  margin-top: 1rem;
  padding: 0.9rem 1rem;
  border-left: 3px solid var(--color-primary);
  background: rgba(79, 142, 247, 0.07);
  border-radius: 0 var(--radius-md) var(--radius-md) 0;
}

.reply-box span {
  color: var(--color-primary);
  font-size: 0.78rem;
  font-weight: 700;
}

.reply-box p {
  color: var(--color-text-secondary);
  margin-top: 0.3rem;
}

.message-skeleton {
  height: 132px;
  border-radius: var(--radius-lg);
}

.empty-state {
  display: grid;
  justify-items: center;
  gap: 0.75rem;
  padding: 3rem 1rem;
  color: var(--color-text-secondary);
  text-align: center;
}

.empty-state svg {
  color: var(--color-primary);
}

@media (max-width: 700px) {
  .compose-card {
    padding: 1.4rem;
  }

  .compose-heading,
  .wall-heading {
    display: grid;
  }

  .form-grid,
  .message-header {
    grid-template-columns: 1fr;
  }

  .message-header time {
    justify-self: start;
  }

  .form-actions .btn {
    width: 100%;
    justify-content: center;
  }
}
</style>
