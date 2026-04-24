<template>
  <div class="page-wrapper">
    <section class="page-hero">
      <div class="container hero-inner">
        <span class="section-label">CONTACT</span>
        <h1 class="page-hero-title">联系我们</h1>
        <p class="page-hero-sub">活动合作、招新咨询和观测交流都可以通过以下渠道联系社团。</p>
      </div>
    </section>

    <div class="container section">
      <div class="contact-grid">
        <article class="card contact-card" v-for="contact in contacts" :key="contact.title">
          <LineIcon :name="contact.icon" size="30" />
          <h3>{{ contact.title }}</h3>
          <p>{{ contact.value }}</p>
          <span>{{ contact.note }}</span>
        </article>
      </div>

      <section class="card location-card">
        <div class="location-title">
          <LineIcon name="location" size="24" />
          <h3>社团活动地点</h3>
        </div>
        <div class="location-grid">
          <div>
            <span>主要活动场所</span>
            <strong>大学天文台 / 理学楼 B101</strong>
          </div>
          <div>
            <span>野外观星基地</span>
            <strong>校外指定观星点，活动前公告具体地点</strong>
          </div>
          <div>
            <span>每周例会时间</span>
            <strong>周五 19:00 至 21:00</strong>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import LineIcon from '@/components/common/LineIcon.vue'

const contacts = [
  { icon: 'mail', title: '社团邮箱', value: 'tianwen@school.edu.cn', note: '工作日内回复' },
  { icon: 'message', title: 'QQ 群', value: '123456789', note: '招新与活动咨询' },
  { icon: 'phone', title: '微信公众号', value: 'tianwenastroclub', note: '发布最新活动资讯' },
  { icon: 'target', title: '微博', value: '@天问天文社', note: '日常观测动态分享' },
  { icon: 'user', title: '现任社长', value: '联系 QQ：87654321', note: '重要事项可直接联系' },
  { icon: 'book', title: '指导老师', value: '张教授 / 物理学院', note: '学术指导与咨询' }
]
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

.contact-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.contact-card {
  display: grid;
  justify-items: center;
  gap: 0.55rem;
  text-align: center;
  padding: 1.75rem;
}

.contact-card svg {
  color: var(--color-primary);
}

.contact-card h3 {
  font-size: 0.98rem;
}

.contact-card p {
  color: var(--color-primary);
  font-family: var(--font-display);
  font-weight: 700;
}

.contact-card span {
  color: var(--color-text-muted);
  font-size: 0.8rem;
}

.location-card {
  padding: 1.75rem;
}

.location-title {
  display: flex;
  align-items: center;
  gap: 0.65rem;
  margin-bottom: 1.2rem;
}

.location-title svg {
  color: var(--color-primary);
}

.location-title h3 {
  font-size: 1rem;
}

.location-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

.location-grid div {
  padding: 1rem;
  border: 1px solid rgba(79, 142, 247, 0.12);
  border-radius: var(--radius-md);
  background: rgba(255, 255, 255, 0.025);
}

.location-grid span,
.location-grid strong {
  display: block;
}

.location-grid span {
  color: var(--color-text-muted);
  font-size: 0.8rem;
  margin-bottom: 0.35rem;
}

.location-grid strong {
  color: var(--color-text-secondary);
  font-size: 0.9rem;
}

@media (max-width: 780px) {
  .contact-grid,
  .location-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 520px) {
  .contact-grid,
  .location-grid {
    grid-template-columns: 1fr;
  }
}
</style>
