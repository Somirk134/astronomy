<template>
  <div class="page-wrapper">
    <section class="page-hero about-hero">
      <div class="container hero-inner">
        <span class="section-label">ABOUT TIANWEN</span>
        <h1 class="page-hero-title">{{ aboutProfile.heroTitle }}</h1>
        <p class="page-hero-sub">{{ aboutProfile.heroSubtitle }}</p>
      </div>
    </section>

    <div class="container section">
      <section class="about-intro card">
        <div class="about-copy">
          <span class="section-label">CLUB PROFILE</span>
          <h2>{{ aboutProfile.clubName }}</h2>
          <p v-for="(paragraph, index) in profileParagraphs" :key="index">
            {{ paragraph }}
          </p>
          <div class="stat-grid">
            <div class="stat-item" v-for="item in profileStats" :key="item.label">
              <strong>{{ item.value }}</strong>
              <span>{{ item.label }}</span>
            </div>
          </div>
        </div>
        <div class="mission-visual" aria-hidden="true">
          <div class="orbit orbit-a"></div>
          <div class="orbit orbit-b"></div>
          <div class="planet-core"></div>
          <div class="station-line"></div>
        </div>
      </section>

      <section class="content-block">
        <div class="section-header">
          <span class="section-label">MISSION</span>
          <h2 class="section-title">成立宗旨</h2>
          <p class="section-subtitle">让天文学习从“听说过”走向“看见过、记录过、分享过”。</p>
        </div>
        <div class="mission-grid">
          <article class="card mission-card" v-for="item in missions" :key="item.title">
            <LineIcon :name="item.icon" size="28" />
            <h3>{{ item.title }}</h3>
            <p>{{ item.desc }}</p>
          </article>
        </div>
      </section>

      <section class="content-block">
        <div class="section-header">
          <span class="section-label">STRUCTURE</span>
          <h2 class="section-title">组织结构</h2>
        </div>
        <div class="org-chart">
          <div class="org-president card">
            <LineIcon name="users" size="26" />
            <div>
              <strong>社长团</strong>
              <span>统筹社团事务、活动安排与跨部门协作</span>
            </div>
          </div>
          <div class="org-depts">
            <article class="card org-node" v-for="dept in departments" :key="dept.name">
              <LineIcon :name="dept.icon" size="24" />
              <h3>{{ dept.name }}</h3>
              <p>{{ dept.desc }}</p>
            </article>
          </div>
        </div>
      </section>

      <section class="content-block">
        <div class="section-header">
          <span class="section-label">CURRENT TEAM</span>
          <h2 class="section-title">负责人团队</h2>
          <p class="section-subtitle">这里展示当前负责社团日常运行、活动组织与内容建设的核心成员。</p>
        </div>

        <div class="member-grid" v-if="teamMembersLoading">
          <div class="skeleton member-skeleton" v-for="i in 3" :key="i" />
        </div>

        <div class="member-grid" v-else-if="teamMembers.length">
          <article
            class="card member-card"
            v-for="(member, index) in teamMembers"
            :key="member.id || `${member.name}-${member.positionTitle}`"
            :class="{ lead: index === 0 }"
          >
            <div class="member-photo">
              <img v-if="member.photoUrl" :src="member.photoUrl" :alt="member.name">
              <div v-else class="member-photo-placeholder">
                <span>{{ initials(member.name || '成员') }}</span>
                <em>证件照</em>
              </div>
            </div>
            <div class="member-info">
              <span class="tag" :class="index === 0 ? 'tag-warning' : 'tag-primary'">{{ member.positionTitle }}</span>
              <h3>{{ member.name }}</h3>
              <div class="member-meta">
                <span v-if="member.departmentName">{{ member.departmentName }}</span>
                <span v-if="member.grade">{{ member.grade }}</span>
              </div>
              <p class="member-duty" v-if="member.responsibility">{{ member.responsibility }}</p>
              <p class="member-profile" v-if="member.profile">{{ member.profile }}</p>
              <div class="member-contact" v-if="member.contact">
                <LineIcon name="message" size="16" />
                <span>{{ member.contact }}</span>
              </div>
            </div>
          </article>
        </div>

        <div class="empty-state" v-else>
          <span>负责人信息整理中</span>
        </div>
      </section>

      <section class="content-block two-column">
        <div>
          <div class="section-header align-left">
            <span class="section-label">ADVISORS</span>
            <h2 class="section-title">指导老师</h2>
          </div>
          <div class="teacher-list">
            <article class="card teacher-card" v-for="teacher in teachers" :key="teacher.name">
              <div class="avatar">{{ initials(teacher.name) }}</div>
              <div class="teacher-info">
                <h3>{{ teacher.name }}</h3>
                <span class="tag tag-primary">{{ teacher.school }}</span>
                <p>{{ teacher.desc }}</p>
              </div>
            </article>
          </div>
        </div>

        <div>
          <div class="section-header align-left">
            <span class="section-label">PAST PRESIDENTS</span>
            <h2 class="section-title">往届社长</h2>
          </div>
          <div class="president-list card">
            <div class="president-row" v-for="president in presidents" :key="president.year">
              <span>{{ president.year }}</span>
              <strong>{{ president.name }}</strong>
              <em>{{ president.focus }}</em>
            </div>
          </div>
        </div>
      </section>

      <section class="content-block">
        <div class="section-header">
          <span class="section-label">HONORS</span>
          <h2 class="section-title">社团荣誉</h2>
        </div>
        <div class="honor-list">
          <article class="card honor-item" v-for="honor in honors" :key="honor.title">
            <LineIcon name="award" size="24" />
            <span class="honor-year">{{ honor.year }}</span>
            <div>
              <h3>{{ honor.title }}</h3>
              <p>{{ honor.org }}</p>
            </div>
          </article>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import LineIcon from '@/components/common/LineIcon.vue'
import { aboutApi, teamMemberApi } from '@/api/index.js'

const defaultAboutProfile = () => ({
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

const aboutProfile = ref(defaultAboutProfile())
const teamMembers = ref([])
const teamMembersLoading = ref(false)

const profileParagraphs = computed(() => (
  Array.isArray(aboutProfile.value.introParagraphs) && aboutProfile.value.introParagraphs.length
    ? aboutProfile.value.introParagraphs
    : defaultAboutProfile().introParagraphs
))

const profileStats = computed(() => (
  Array.isArray(aboutProfile.value.stats) && aboutProfile.value.stats.length
    ? aboutProfile.value.stats
    : defaultAboutProfile().stats
))

async function loadAboutProfile() {
  try {
    const res = await aboutApi.detail()
    aboutProfile.value = { ...defaultAboutProfile(), ...(res.data || {}) }
  } catch {
    aboutProfile.value = defaultAboutProfile()
  }
}

async function loadTeamMembers() {
  teamMembersLoading.value = true
  try {
    const res = await teamMemberApi.list()
    teamMembers.value = Array.isArray(res.data) ? res.data : []
  } catch {
    teamMembers.value = []
  } finally {
    teamMembersLoading.value = false
  }
}

onMounted(() => {
  loadAboutProfile()
  loadTeamMembers()
})

const missions = [
  { icon: 'book', title: '普及天文知识', desc: '通过讲座、文章、星图解读和公开答疑，降低同学了解天文的门槛。' },
  { icon: 'telescope', title: '组织真实观测', desc: '开展月面、行星、流星雨和深空目标观测，让学习落到可验证的夜空。' },
  { icon: 'camera', title: '沉淀影像作品', desc: '记录星轨、银河、月球和行星影像，形成社团自己的作品档案。' },
  { icon: 'megaphone', title: '建设校园科普', desc: '把天文活动带入校园公共空间，让科学表达更清晰、更有感染力。' }
]

const departments = [
  { icon: 'clipboard', name: '秘书部', desc: '日常事务、资料归档与活动排期' },
  { icon: 'megaphone', name: '宣传部', desc: '社团品牌、海报内容与新媒体运营' },
  { icon: 'telescope', name: '观测部', desc: '观星计划、目标记录与现场组织' },
  { icon: 'camera', name: '摄影部', desc: '拍摄实践、后期交流与作品整理' },
  { icon: 'book', name: '科普部', desc: '讲座策划、知识文章与公开分享' },
  { icon: 'wallet', name: '财务部', desc: '经费记录、物资采购与器材借用' }
]

const teachers = [
  { name: '张教授', school: '物理学院', desc: '长期指导社团开展月面、行星与流星雨观测，负责活动安全与观测方案把关。' },
  { name: '李老师', school: '理学院', desc: '负责望远镜、相机和赤道仪等设备的选型、使用培训与维护建议。' }
]

const presidents = [
  { year: '2024-2025', name: '林同学', focus: '建设天文摄影小组' },
  { year: '2023-2024', name: '周同学', focus: '恢复固定观星夜活动' },
  { year: '2022-2023', name: '王同学', focus: '拓展校园科普讲座' }
]

const honors = [
  { year: '2025', title: '校级优秀学生社团', org: '学生社团管理中心' },
  { year: '2024', title: '校园科普活动优秀项目', org: '校团委' },
  { year: '2023', title: '大学生天文摄影交流优秀作品奖', org: '省级科普活动组委会' },
  { year: '2022', title: '校园文化建设优秀组织', org: '学生工作部' }
]

function initials(name) {
  return name.slice(0, 1)
}
</script>

<style scoped>
.page-hero {
  padding: calc(var(--nav-height) + 4rem) 0 4rem;
  border-bottom: 1px solid var(--color-border);
  background:
    radial-gradient(circle at 50% 0%, rgba(79, 142, 247, 0.16), transparent 42%),
    linear-gradient(180deg, rgba(9, 18, 36, 0.88), rgba(3, 7, 17, 0.4));
}

.hero-inner {
  text-align: center;
}

.page-hero-title {
  font-family: var(--font-display);
  font-size: clamp(2.1rem, 5vw, 3.8rem);
  font-weight: 900;
}

.page-hero-sub {
  color: var(--color-text-secondary);
  margin-top: 0.75rem;
}

.about-intro {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 2rem;
  padding: 2.25rem;
  align-items: center;
}

.about-copy h2 {
  font-size: clamp(1.6rem, 3vw, 2.4rem);
  margin-bottom: 1rem;
}

.about-copy p {
  color: var(--color-text-secondary);
  line-height: 1.9;
  margin-top: 0.85rem;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
  margin-top: 1.75rem;
  padding-top: 1.5rem;
  border-top: 1px solid var(--color-border);
}

.stat-item strong {
  display: block;
  color: var(--color-primary);
  font-family: var(--font-display);
  font-size: 1.35rem;
}

.stat-item span {
  color: var(--color-text-muted);
  font-size: 0.82rem;
}

.mission-visual {
  position: relative;
  height: 260px;
  border: 1px solid rgba(79, 142, 247, 0.16);
  border-radius: var(--radius-lg);
  overflow: hidden;
  background:
    radial-gradient(circle at 50% 45%, rgba(246, 200, 61, 0.24), transparent 7%),
    radial-gradient(circle at 50% 45%, rgba(79, 142, 247, 0.16), transparent 34%);
}

.orbit {
  position: absolute;
  left: 50%;
  top: 50%;
  border: 1px solid rgba(143, 168, 208, 0.26);
  border-radius: 50%;
  transform: translate(-50%, -50%) rotate(-18deg);
}

.orbit-a {
  width: 240px;
  height: 92px;
}

.orbit-b {
  width: 300px;
  height: 138px;
  border-style: dashed;
  opacity: 0.65;
}

.planet-core {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 58px;
  height: 58px;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  background: radial-gradient(circle at 35% 28%, #f7df88 0 8%, #f6c83d 9% 34%, #9f6b15 35% 100%);
  box-shadow: 0 0 36px rgba(246, 200, 61, 0.22);
}

.station-line {
  position: absolute;
  right: 42px;
  top: 58px;
  width: 86px;
  height: 22px;
  border: 1px solid rgba(143, 168, 208, 0.38);
  transform: rotate(-12deg);
}

.station-line::before,
.station-line::after {
  content: '';
  position: absolute;
  top: 7px;
  width: 28px;
  height: 8px;
  border: 1px solid rgba(143, 168, 208, 0.32);
}

.station-line::before {
  left: -34px;
}

.station-line::after {
  right: -34px;
}

.content-block {
  margin-top: 4rem;
}

.mission-grid,
.org-depts {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

.mission-card,
.org-node {
  padding: 1.4rem;
}

.mission-card svg,
.org-node svg {
  color: var(--color-primary);
  margin-bottom: 1rem;
}

.mission-card h3,
.org-node h3 {
  font-size: 1rem;
  margin-bottom: 0.55rem;
}

.mission-card p,
.org-node p {
  color: var(--color-text-secondary);
  font-size: 0.88rem;
  line-height: 1.75;
}

.org-chart {
  display: grid;
  gap: 1.2rem;
}

.org-president {
  display: inline-flex;
  justify-self: center;
  align-items: center;
  gap: 1rem;
  padding: 1.2rem 1.5rem;
  min-width: 320px;
  border-color: rgba(246, 200, 61, 0.32);
  background: rgba(246, 200, 61, 0.06);
}

.org-president svg {
  color: var(--color-gold);
}

.org-president strong,
.org-president span {
  display: block;
}

.org-president span {
  color: var(--color-text-secondary);
  font-size: 0.86rem;
}

.member-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 1rem;
}

.member-card {
  display: grid;
  grid-template-columns: 118px minmax(0, 1fr);
  gap: 1.1rem;
  min-height: 252px;
  padding: 1.1rem;
}

.member-card.lead {
  border-color: rgba(246, 200, 61, 0.32);
  background:
    linear-gradient(135deg, rgba(246, 200, 61, 0.07), transparent 48%),
    var(--color-bg-card);
}

.member-photo {
  aspect-ratio: 3 / 4;
  width: 118px;
  align-self: start;
  overflow: hidden;
  border: 1px solid rgba(143, 168, 208, 0.28);
  border-radius: var(--radius-md);
  background: rgba(255, 255, 255, 0.04);
}

.member-photo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.member-photo-placeholder {
  height: 100%;
  display: grid;
  place-items: center;
  align-content: center;
  gap: 0.55rem;
  color: var(--color-text-muted);
  background:
    linear-gradient(180deg, rgba(79, 142, 247, 0.14), rgba(255, 255, 255, 0.03)),
    repeating-linear-gradient(135deg, rgba(255, 255, 255, 0.05) 0 1px, transparent 1px 12px);
}

.member-photo-placeholder span {
  width: 54px;
  height: 54px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  color: var(--color-primary);
  border: 1px solid rgba(79, 142, 247, 0.3);
  background: rgba(79, 142, 247, 0.1);
  font-weight: 800;
  font-size: 1.35rem;
}

.member-photo-placeholder em {
  color: var(--color-text-muted);
  font-size: 0.76rem;
  font-style: normal;
}

.member-info {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 0.55rem;
}

.member-info h3 {
  font-size: 1.08rem;
  font-weight: 700;
}

.member-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  color: var(--color-text-muted);
  font-size: 0.78rem;
}

.member-duty {
  color: var(--color-text-primary);
  font-size: 0.88rem;
  line-height: 1.7;
}

.member-profile {
  color: var(--color-text-secondary);
  font-size: 0.84rem;
  line-height: 1.7;
}

.member-contact {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  width: fit-content;
  margin-top: auto;
  padding: 0.28rem 0.62rem;
  border: 1px solid rgba(79, 142, 247, 0.2);
  border-radius: var(--radius-full);
  color: var(--color-primary);
  background: rgba(79, 142, 247, 0.08);
  font-size: 0.78rem;
}

.member-skeleton {
  min-height: 252px;
}

.empty-state {
  padding: 2.4rem;
  text-align: center;
  color: var(--color-text-muted);
  border: 1px solid rgba(79, 142, 247, 0.12);
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.03);
}

.two-column {
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  gap: 2rem;
  align-items: start;
}

.align-left {
  text-align: left;
  margin-bottom: 1.25rem;
}

.teacher-list {
  display: grid;
  gap: 1rem;
}

.teacher-card {
  display: flex;
  gap: 1rem;
  padding: 1.25rem;
}

.avatar {
  width: 54px;
  height: 54px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: rgba(79, 142, 247, 0.12);
  color: var(--color-primary);
  border: 1px solid rgba(79, 142, 247, 0.28);
  font-weight: 700;
  flex-shrink: 0;
}

.teacher-info h3 {
  font-size: 1rem;
  margin-bottom: 0.35rem;
}

.teacher-info p {
  color: var(--color-text-secondary);
  font-size: 0.86rem;
  line-height: 1.7;
  margin-top: 0.55rem;
}

.president-list {
  padding: 0.5rem 1.25rem;
}

.president-row {
  display: grid;
  grid-template-columns: 96px 70px 1fr;
  gap: 1rem;
  padding: 1rem 0;
  border-bottom: 1px solid rgba(79, 142, 247, 0.12);
}

.president-row:last-child {
  border-bottom: 0;
}

.president-row span {
  color: var(--color-primary);
  font-family: var(--font-display);
  font-size: 0.78rem;
}

.president-row em {
  color: var(--color-text-secondary);
  font-style: normal;
  font-size: 0.86rem;
}

.honor-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.honor-item {
  display: grid;
  grid-template-columns: auto 64px 1fr;
  gap: 1rem;
  align-items: center;
  padding: 1.25rem;
}

.honor-item svg {
  color: var(--color-gold);
}

.honor-year {
  color: var(--color-gold);
  font-family: var(--font-display);
  font-size: 0.85rem;
}

.honor-item h3 {
  font-size: 0.95rem;
}

.honor-item p {
  color: var(--color-text-muted);
  font-size: 0.8rem;
}

@media (max-width: 980px) {
  .about-intro,
  .two-column {
    grid-template-columns: 1fr;
  }

  .mission-visual {
    min-height: 220px;
  }

  .mission-grid,
  .org-depts,
  .member-grid,
  .honor-list {
    grid-template-columns: repeat(2, 1fr);
  }

  .member-card {
    grid-template-columns: 112px minmax(0, 1fr);
  }
}

@media (max-width: 640px) {
  .about-intro {
    padding: 1.4rem;
  }

  .stat-grid,
  .mission-grid,
  .org-depts,
  .member-grid,
  .honor-list {
    grid-template-columns: 1fr;
  }

  .org-president,
  .teacher-card,
  .honor-item {
    width: 100%;
  }

  .president-row {
    grid-template-columns: 1fr;
    gap: 0.25rem;
  }

  .member-card {
    grid-template-columns: 96px minmax(0, 1fr);
    padding: 0.95rem;
  }

  .member-photo {
    width: 96px;
  }
}
</style>
