<template>
  <div class="page-wrapper">
    <section class="page-hero">
      <div class="container hero-inner">
        <span class="section-label">SCIENCE</span>
        <h1 class="page-hero-title">天文科普</h1>
        <p class="page-hero-sub">从基础概念到观测实践，建立清晰、可查、可执行的天文学习入口。</p>
      </div>
    </section>

    <div class="container section">
      <section class="science-articles" v-if="scienceArticles.length">
        <div class="section-header compact">
          <span class="section-label">ARTICLES</span>
          <h2 class="section-title">最新科普文章</h2>
        </div>
        <div class="article-grid">
          <router-link class="card article-card" v-for="article in scienceArticles" :key="article.id" :to="`/news/${article.id}`">
            <img v-if="article.coverUrl" :src="article.coverUrl" :alt="article.title" />
            <div class="article-card-body">
              <h3>{{ article.title }}</h3>
              <p>{{ article.summary || '点击查看完整科普内容。' }}</p>
            </div>
          </router-link>
        </div>
      </section>

      <nav class="science-nav" aria-label="天文科普分类">
        <button
          class="sci-tab"
          v-for="tab in tabs"
          :key="tab.key"
          :class="{ active: activeTab === tab.key }"
          @click="activeTab = tab.key"
        >
          <LineIcon :name="tab.icon" size="17" />
          {{ tab.label }}
        </button>
      </nav>

      <section class="sci-content">
        <div v-if="activeTab === 'basics'" class="knowledge-grid">
          <article class="card knowledge-card" v-for="item in basics" :key="item.title">
            <LineIcon :name="item.icon" size="28" />
            <h3>{{ item.title }}</h3>
            <p>{{ item.desc }}</p>
          </article>
        </div>

        <div v-if="activeTab === 'starmap'" class="season-grid">
          <article class="card season-card" v-for="season in seasons" :key="season.name">
            <div class="season-header" :class="season.tone">
              <LineIcon name="star" size="24" />
              <h3>{{ season.name }}</h3>
            </div>
            <div class="season-body">
              <p>{{ season.desc }}</p>
              <div class="constellation-list">
                <span v-for="name in season.constellations" :key="name">{{ name }}</span>
              </div>
            </div>
          </article>
        </div>

        <div v-if="activeTab === 'meteor'" class="meteor-timeline">
          <article class="card meteor-item" v-for="meteor in meteors" :key="meteor.name" :class="{ active: meteor.active }">
            <div class="meteor-date">
              <span>{{ meteor.month }}</span>
              <strong>{{ meteor.peak }}</strong>
            </div>
            <div class="meteor-info">
              <div class="meteor-title">
                <h3>{{ meteor.name }}</h3>
                <span v-if="meteor.active" class="tag tag-danger">推荐关注</span>
              </div>
              <div class="meteor-stats">
                <span><LineIcon name="target" size="15" /> ZHR {{ meteor.zhr }} 颗/小时</span>
                <span><LineIcon name="location" size="15" /> 辐射点：{{ meteor.radiant }}</span>
              </div>
              <p>{{ meteor.desc }}</p>
            </div>
          </article>
        </div>

        <div v-if="activeTab === 'planets'" class="planets-grid">
          <article class="card planet-card" v-for="planet in planets" :key="planet.name">
            <div class="planet-dot" :class="planet.tone"></div>
            <div class="planet-info">
              <h3>{{ planet.name }} <span>{{ planet.en }}</span></h3>
              <div class="planet-facts">
                <span>距日：{{ planet.distance }}</span>
                <span>公转：{{ planet.orbit }}</span>
              </div>
              <p>{{ planet.desc }}</p>
            </div>
          </article>
        </div>

        <div v-if="activeTab === 'tips'" class="tips-list">
          <article class="card tip-card" v-for="(tip, index) in tips" :key="tip.title">
            <strong>{{ String(index + 1).padStart(2, '0') }}</strong>
            <LineIcon :name="tip.icon" size="24" />
            <div>
              <h3>{{ tip.title }}</h3>
              <p>{{ tip.desc }}</p>
            </div>
          </article>
        </div>

        <div v-if="activeTab === 'eclipse'" class="eclipse-grid">
          <article class="card eclipse-card">
            <div class="eclipse-visual solar">
              <div class="eclipse-outer"></div>
              <div class="eclipse-inner"></div>
            </div>
            <h3>日食</h3>
            <p>日食发生在月球运行到太阳与地球之间，遮挡太阳光的天文现象。按遮挡程度可分为日全食、日偏食和日环食。</p>
          </article>
          <article class="card eclipse-card">
            <div class="eclipse-visual lunar">
              <div class="eclipse-moon"></div>
              <div class="eclipse-shadow"></div>
            </div>
            <h3>月食</h3>
            <p>月食发生在地球运行到太阳与月球之间，地球影子落在月面上。月全食时月面常呈现暗红色，是适合公众观测的天象。</p>
          </article>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import LineIcon from '@/components/common/LineIcon.vue'
import { articleApi } from '@/api/index.js'

const activeTab = ref('basics')
const scienceArticles = ref([])

const tabs = [
  { key: 'basics', icon: 'book', label: '基础天文' },
  { key: 'starmap', icon: 'star', label: '四季星图' },
  { key: 'meteor', icon: 'orbit', label: '流星雨日历' },
  { key: 'planets', icon: 'planet', label: '行星介绍' },
  { key: 'tips', icon: 'telescope', label: '观星技巧' },
  { key: 'eclipse', icon: 'sun', label: '日食月食' }
]

const basics = [
  { icon: 'sun', title: '恒星', desc: '恒星是能够通过核聚变自行发光发热的天体，太阳是距离地球最近的恒星。' },
  { icon: 'planet', title: '行星', desc: '行星围绕恒星运行，不会自行发光，主要依靠反射恒星光被我们看见。' },
  { icon: 'moon', title: '卫星', desc: '卫星围绕行星运行，月球是地球唯一的天然卫星，也是最适合入门观测的目标之一。' },
  { icon: 'orbit', title: '星系', desc: '星系由恒星、气体、尘埃和暗物质组成，银河系是太阳所在的星系。' },
  { icon: 'target', title: '黑洞', desc: '黑洞是引力极强的天体，连光也无法逃逸，通常由大质量恒星演化或星系中心活动形成。' },
  { icon: 'star', title: '星云', desc: '星云由气体和尘埃组成，既可能孕育新恒星，也可能是恒星演化后的遗迹。' }
]

const seasons = [
  { name: '春季星空', tone: 'spring', desc: '春季夜空以狮子座、室女座和牧夫座为代表，适合寻找星系和明亮恒星。', constellations: ['狮子座', '室女座', '牧夫座', '乌鸦座', '后发座'] },
  { name: '夏季星空', tone: 'summer', desc: '夏季银河最为壮观，天琴、天鹰、天鹅三座构成醒目的夏季大三角。', constellations: ['天琴座', '天鹰座', '天鹅座', '人马座', '天蝎座'] },
  { name: '秋季星空', tone: 'autumn', desc: '秋季适合识别飞马座四边形，也能观测仙女座星系等深空目标。', constellations: ['飞马座', '仙女座', '英仙座', '鲸鱼座', '宝瓶座'] },
  { name: '冬季星空', tone: 'winter', desc: '冬季猎户座非常醒目，冬季六边形包含多颗明亮恒星，适合新手入门。', constellations: ['猎户座', '金牛座', '双子座', '御夫座', '大犬座'] }
]

const meteors = [
  { month: '1月', peak: '3日', name: '象限仪座流星雨', zhr: 120, radiant: '牧夫座附近', desc: '每年首个重要流星雨，峰值短而集中，需要提前查看极大期时间。', active: false },
  { month: '4月', peak: '22日', name: '天琴座流星雨', zhr: 18, radiant: '天琴座', desc: '春季较稳定的流星雨，偶尔会出现短时增强。', active: true },
  { month: '8月', peak: '12日', name: '英仙座流星雨', zhr: 100, radiant: '英仙座', desc: '夏季最受欢迎的流星雨之一，亮流星较多，适合公众观测。', active: false },
  { month: '11月', peak: '17日', name: '狮子座流星雨', zhr: 15, radiant: '狮子座', desc: '历史上曾出现流星暴，现在整体较平稳，但仍值得记录。', active: false },
  { month: '12月', peak: '14日', name: '双子座流星雨', zhr: 150, radiant: '双子座', desc: '全年强度最高的流星雨之一，冬季观测需注意保暖。', active: false }
]

const planets = [
  { name: '水星', en: 'Mercury', tone: 'mercury', distance: '0.39 AU', orbit: '88天', desc: '太阳系最小且最靠近太阳的行星，常出现在日出前或日落后的低空。' },
  { name: '金星', en: 'Venus', tone: 'venus', distance: '0.72 AU', orbit: '225天', desc: '夜空中非常明亮的行星，厚重大气造成强烈温室效应。' },
  { name: '地球', en: 'Earth', tone: 'earth', distance: '1.00 AU', orbit: '365天', desc: '目前已知唯一存在生命的行星，拥有液态水和富氧大气。' },
  { name: '火星', en: 'Mars', tone: 'mars', distance: '1.52 AU', orbit: '687天', desc: '红色行星，冲日期间适合望远镜观测表面暗纹和极冠。' },
  { name: '木星', en: 'Jupiter', tone: 'jupiter', distance: '5.20 AU', orbit: '12年', desc: '太阳系最大的行星，可观测云带、大红斑和伽利略卫星。' },
  { name: '土星', en: 'Saturn', tone: 'saturn', distance: '9.58 AU', orbit: '29年', desc: '拥有醒目的环系统，是望远镜观测中最具辨识度的目标之一。' },
  { name: '天王星', en: 'Uranus', tone: 'uranus', distance: '19.2 AU', orbit: '84年', desc: '自转轴倾斜极大，在良好环境下可借助双筒或望远镜寻找。' },
  { name: '海王星', en: 'Neptune', tone: 'neptune', distance: '30.1 AU', orbit: '165年', desc: '距离太阳最远的行星，亮度较暗，通常需要望远镜和星图辅助定位。' }
]

const tips = [
  { icon: 'location', title: '选择暗夜地点', desc: '尽量远离城市光污染，选择视野开阔、地面安全、交通可控的位置。' },
  { icon: 'eye', title: '保留暗适应', desc: '进入黑暗环境后给眼睛15到30分钟适应，避免反复直视白光。' },
  { icon: 'target', title: '从亮目标开始', desc: '新手先观察月球、金星、木星、土星和亮星，再逐步尝试深空目标。' },
  { icon: 'book', title: '提前准备星图', desc: '使用纸质星图或 Stellarium 等软件，提前确认目标方位和升落时间。' },
  { icon: 'info', title: '检查天气条件', desc: '观测前关注云量、透明度、月相和风力，活动组织还需准备备用方案。' },
  { icon: 'telescope', title: '器材先轻后重', desc: '先学会裸眼和双筒观测，再使用望远镜，效果往往更稳定。' }
]

onMounted(async () => {
  try {
    const res = await articleApi.list({ articleType: 'SCIENCE', page: 1, size: 6 })
    scienceArticles.value = res.data?.records || []
  } catch {
    scienceArticles.value = []
  }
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

.science-articles {
  margin-bottom: 2.4rem;
}

.section-header.compact {
  margin-bottom: 1.2rem;
}

.article-grid,
.knowledge-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

.article-card {
  min-height: 260px;
}

.article-card img {
  width: 100%;
  height: 142px;
  object-fit: cover;
}

.article-card-body {
  padding: 1rem;
}

.article-card-body h3 {
  font-size: 1rem;
  line-height: 1.45;
}

.article-card-body p {
  color: var(--color-text-secondary);
  font-size: 0.86rem;
  line-height: 1.7;
  margin-top: 0.5rem;
}

.science-nav {
  display: flex;
  flex-wrap: wrap;
  gap: 0.55rem;
  padding: 0.7rem;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.025);
  margin-bottom: 2rem;
}

.sci-tab {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 8px 15px;
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  transition: all 0.2s ease;
}

.sci-tab:hover,
.sci-tab.active {
  color: var(--color-primary);
  background: rgba(79, 142, 247, 0.12);
}

.knowledge-card {
  padding: 1.4rem;
}

.knowledge-card svg,
.tip-card svg {
  color: var(--color-primary);
  margin-bottom: 0.9rem;
}

.knowledge-card h3,
.season-card h3,
.meteor-info h3,
.planet-info h3,
.tip-card h3,
.eclipse-card h3 {
  font-size: 1rem;
}

.knowledge-card p,
.season-body p,
.meteor-info p,
.planet-info p,
.tip-card p,
.eclipse-card p {
  color: var(--color-text-secondary);
  font-size: 0.88rem;
  line-height: 1.75;
}

.season-grid,
.planets-grid,
.eclipse-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.season-card {
  overflow: hidden;
}

.season-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1.3rem;
}

.season-header.spring { background: linear-gradient(135deg, rgba(167, 139, 250, 0.22), rgba(79, 142, 247, 0.12)); }
.season-header.summer { background: linear-gradient(135deg, rgba(246, 200, 61, 0.22), rgba(248, 113, 113, 0.12)); }
.season-header.autumn { background: linear-gradient(135deg, rgba(251, 191, 36, 0.2), rgba(52, 211, 153, 0.1)); }
.season-header.winter { background: linear-gradient(135deg, rgba(56, 189, 248, 0.22), rgba(79, 142, 247, 0.12)); }

.season-body {
  padding: 1.2rem;
}

.constellation-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.45rem;
  margin-top: 1rem;
}

.constellation-list span {
  padding: 4px 10px;
  border-radius: var(--radius-full);
  background: rgba(79, 142, 247, 0.1);
  color: var(--color-primary);
  font-size: 0.78rem;
}

.meteor-timeline,
.tips-list {
  display: grid;
  gap: 0.9rem;
}

.meteor-item {
  display: grid;
  grid-template-columns: 70px 1fr;
  gap: 1.2rem;
  padding: 1.25rem;
}

.meteor-item.active {
  border-color: rgba(248, 113, 113, 0.35);
  background: rgba(248, 113, 113, 0.045);
}

.meteor-date {
  text-align: center;
  padding-top: 0.2rem;
}

.meteor-date span {
  display: block;
  color: var(--color-text-muted);
  font-size: 0.76rem;
}

.meteor-date strong {
  color: var(--color-primary);
  font-family: var(--font-display);
  font-size: 1.2rem;
}

.meteor-title,
.meteor-stats {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.meteor-stats {
  margin: 0.5rem 0;
}

.meteor-stats span {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  color: var(--color-text-muted);
  font-size: 0.8rem;
}

.planet-card {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 1rem;
  padding: 1.25rem;
}

.planet-dot {
  width: 54px;
  height: 54px;
  border-radius: 50%;
  box-shadow: inset -12px -12px 18px rgba(0, 0, 0, 0.24);
}

.planet-dot.mercury { background: linear-gradient(135deg, #c9c2b8, #69625b); }
.planet-dot.venus { background: linear-gradient(135deg, #f5d68a, #b6782d); }
.planet-dot.earth { background: linear-gradient(135deg, #3aa4ff, #2b8a5f); }
.planet-dot.mars { background: linear-gradient(135deg, #d77a44, #7d2d20); }
.planet-dot.jupiter { background: linear-gradient(135deg, #e7c391, #8d6144); }
.planet-dot.saturn { background: linear-gradient(135deg, #dbc58d, #8c7544); }
.planet-dot.uranus { background: linear-gradient(135deg, #9be4e5, #4e8fa4); }
.planet-dot.neptune { background: linear-gradient(135deg, #5b87ff, #233a97); }

.planet-info h3 span {
  color: var(--color-text-muted);
  font-family: var(--font-display);
  font-size: 0.75rem;
  margin-left: 0.35rem;
}

.planet-facts {
  display: flex;
  gap: 0.8rem;
  flex-wrap: wrap;
  margin: 0.45rem 0;
}

.planet-facts span {
  color: var(--color-text-muted);
  font-size: 0.78rem;
}

.tip-card {
  display: grid;
  grid-template-columns: 48px 34px 1fr;
  gap: 1rem;
  align-items: start;
  padding: 1.25rem;
}

.tip-card strong {
  color: rgba(79, 142, 247, 0.34);
  font-family: var(--font-display);
  font-size: 1.35rem;
}

.eclipse-card {
  padding: 2rem;
  display: grid;
  justify-items: center;
  gap: 1rem;
  text-align: center;
}

.eclipse-visual {
  width: 86px;
  height: 86px;
  position: relative;
  display: grid;
  place-items: center;
}

.eclipse-outer {
  position: absolute;
  width: 82px;
  height: 82px;
  border-radius: 50%;
  background: radial-gradient(circle, #f6c83d, #c26a1e);
}

.eclipse-inner {
  position: absolute;
  width: 74px;
  height: 74px;
  border-radius: 50%;
  background: var(--color-bg-card);
  transform: translateX(5px);
}

.eclipse-moon {
  width: 74px;
  height: 74px;
  border-radius: 50%;
  background: radial-gradient(circle at 35% 35%, #a9b7c9, #52667d);
}

.eclipse-shadow {
  position: absolute;
  width: 74px;
  height: 74px;
  border-radius: 50%;
  background: rgba(3, 7, 17, 0.66);
  transform: translateX(9px);
}

@media (max-width: 900px) {
  .article-grid,
  .knowledge-grid,
  .planets-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .article-grid,
  .knowledge-grid,
  .season-grid,
  .planets-grid,
  .eclipse-grid {
    grid-template-columns: 1fr;
  }

  .meteor-item,
  .tip-card {
    grid-template-columns: 1fr;
  }
}
</style>
