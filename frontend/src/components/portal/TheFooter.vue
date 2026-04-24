<template>
  <footer class="footer">
    <div class="footer-stars" aria-hidden="true">
      <div v-for="i in 60" :key="i" class="fstar" :style="fstarStyle(i)" />
    </div>

    <div class="container footer-inner">
      <div class="footer-brand">
        <div class="footer-logo">
          <svg viewBox="0 0 40 40" fill="none" width="32" height="32">
            <circle cx="20" cy="20" r="18" stroke="#4f8ef7" stroke-width="1.5" opacity="0.5"/>
            <circle cx="20" cy="20" r="4" fill="#4f8ef7"/>
            <ellipse cx="20" cy="20" rx="18" ry="7" stroke="#4f8ef7" stroke-width="1.2" fill="none" transform="rotate(-30 20 20)" opacity="0.7"/>
          </svg>
          <span>天问天文社</span>
        </div>
        <p class="footer-tagline">仰望星空 · 探索宇宙 · 追光同行</p>
        <div class="footer-social">
          <a href="#" class="social-btn" aria-label="微信">
            <svg viewBox="0 0 24 24" fill="currentColor" width="18" height="18"><path d="M8.69 11.52c.48 0 .86-.39.86-.87s-.38-.87-.86-.87a.87.87 0 00-.87.87c0 .48.39.87.87.87zm5.6 0c.48 0 .87-.39.87-.87s-.39-.87-.87-.87a.87.87 0 00-.87.87c0 .48.39.87.87.87z"/><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1.74 14.5c-.65 0-1.17-.13-1.65-.26l-1.65.52.43-1.47c-1.13-.78-1.82-1.95-1.82-3.24 0-2.35 2.09-4.29 4.69-4.29 2.35 0 4.42 1.69 4.56 3.92-2.26-.13-4.39 1.3-4.39 3.3 0 .52.13 1.04.39 1.47-.18.04-.37.05-.56.05z"/></svg>
            WeChat
          </a>
          <a href="#" class="social-btn" aria-label="微博">
            <svg viewBox="0 0 24 24" fill="currentColor" width="18" height="18"><path d="M9.197 16.024c-2.714.242-5.053-.987-5.222-2.742-.17-1.756 1.887-3.383 4.6-3.625 2.715-.241 5.055.988 5.225 2.743.17 1.755-1.887 3.382-4.603 3.624zm5.98-7.785c-.374-.096-.63-.163-.435-.583.423-.944.468-1.757.009-2.337-.87-1.102-3.253-1.044-5.984.065 0 0-.857.375-.637-.303.42-1.349.355-2.476-.298-3.127-1.484-1.484-5.432.055-8.85 3.472C1.41 7.995 0 10.697 0 13.068c0 4.356 5.588 7 11.051 7 7.171 0 11.946-4.167 11.946-7.476 0-2-1.688-3.15-3.82-3.353z"/></svg>
            微博
          </a>
          <a href="#" class="social-btn" aria-label="QQ群">
            <svg viewBox="0 0 24 24" fill="currentColor" width="18" height="18"><path d="M12 2C6.477 2 2 6.477 2 12s4.477 10 10 10 10-4.477 10-10S17.523 2 12 2zm3.605 14.737C14.76 17.32 13.22 17.5 12 17.5s-2.76-.18-3.605-.763c-.15-.104-.17-.316-.04-.45.13-.133.33-.15.48-.042.71.503 2.052.755 3.165.755s2.455-.252 3.165-.755c.15-.108.35-.09.48.042.13.134.11.346-.04.45zM9 13.5a1.5 1.5 0 110-3 1.5 1.5 0 010 3zm6 0a1.5 1.5 0 110-3 1.5 1.5 0 010 3z"/></svg>
            QQ群
          </a>
        </div>
      </div>

      <div class="footer-links">
        <div class="footer-col">
          <h4>快速导航</h4>
          <router-link to="/about">关于我们</router-link>
          <router-link to="/news">新闻公告</router-link>
          <router-link to="/activities">活动中心</router-link>
          <router-link to="/science">天文科普</router-link>
        </div>
        <div class="footer-col">
          <h4>社团服务</h4>
          <router-link to="/works">作品展示</router-link>
          <router-link to="/recruit">招新专栏</router-link>
          <router-link to="/resources">学习资源</router-link>
          <router-link to="/message">留言互动</router-link>
        </div>
        <div class="footer-col">
          <h4>联系我们</h4>
          <a href="mailto:tianwen@school.edu.cn">tianwen@school.edu.cn</a>
          <span>活动地点：大学天文台</span>
          <router-link to="/contact">联系方式 →</router-link>
        </div>
      </div>
    </div>

    <div class="footer-bottom">
      <div class="container">
        <span>© {{ year }} 天问天文社 · 保留所有权利</span>
        <span class="footer-quote">「那些发光的并不都是星星，但真正的星星永远在发光。」</span>
      </div>
    </div>
  </footer>
</template>

<script setup>
const year = new Date().getFullYear()

function fstarStyle(i) {
  return {
    left: `${(i * 1664525 + 1013904223) % 100}%`,
    top:  `${(i * 22695477 + 1) % 100}%`,
    width:  `${1 + (i % 2)}px`,
    height: `${1 + (i % 2)}px`,
    opacity: 0.15 + (i % 4) * 0.08
  }
}
</script>

<style scoped>
.footer {
  position: relative;
  background: var(--color-bg-surface);
  border-top: 1px solid var(--color-border);
  overflow: hidden;
  margin-top: auto;
}

.footer-stars {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.fstar {
  position: absolute;
  border-radius: 50%;
  background: #fff;
}

.footer-inner {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: var(--sp-12);
  padding-top: var(--sp-12);
  padding-bottom: var(--sp-12);
  position: relative;
  z-index: 1;
}

.footer-brand {
  display: flex;
  flex-direction: column;
  gap: var(--sp-4);
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-family: var(--font-display);
  font-size: 1.1rem;
  font-weight: 700;
  color: var(--color-text-primary);
}

.footer-tagline {
  color: var(--color-text-muted);
  font-size: 0.875rem;
  letter-spacing: 0.05em;
}

.footer-social {
  display: flex;
  gap: var(--sp-3);
  flex-wrap: wrap;
}

.social-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: var(--radius-full);
  background: rgba(255,255,255,0.05);
  border: 1px solid var(--color-border);
  color: var(--color-text-muted);
  font-size: 0.8rem;
  transition: all 0.2s ease;
}

.social-btn:hover {
  background: rgba(79,142,247,0.1);
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.footer-links {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--sp-6);
}

.footer-col {
  display: flex;
  flex-direction: column;
  gap: var(--sp-2);
}

.footer-col h4 {
  font-size: 0.8rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  color: var(--color-text-muted);
  margin-bottom: var(--sp-2);
}

.footer-col a, .footer-col span {
  font-size: 0.875rem;
  color: var(--color-text-secondary);
  transition: color 0.2s;
}

.footer-col a:hover { color: var(--color-primary); }

.footer-bottom {
  border-top: 1px solid var(--color-border);
  padding: var(--sp-4) 0;
  position: relative;
  z-index: 1;
}

.footer-bottom .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--sp-2);
}

.footer-bottom span {
  font-size: 0.8rem;
  color: var(--color-text-muted);
}

.footer-quote {
  font-style: italic;
  opacity: 0.7;
}

@media (max-width: 768px) {
  .footer-inner { grid-template-columns: 1fr; gap: var(--sp-8); }
  .footer-links { grid-template-columns: repeat(2, 1fr); }
  .footer-quote { display: none; }
}
</style>
