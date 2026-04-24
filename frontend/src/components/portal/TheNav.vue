<template>
  <header class="nav" :class="{ scrolled: isScrolled, 'menu-open': menuOpen }">
    <div class="container nav-inner">
      <router-link to="/" class="nav-logo" @click="menuOpen = false">
        <div class="logo-icon" aria-hidden="true">
          <svg viewBox="0 0 40 40" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="20" cy="20" r="18" stroke="currentColor" stroke-width="1.4" opacity="0.35"/>
            <circle cx="20" cy="20" r="3.8" fill="currentColor"/>
            <ellipse cx="20" cy="20" rx="18" ry="7" stroke="currentColor" stroke-width="1.2" fill="none" transform="rotate(-30 20 20)" opacity="0.75"/>
            <circle cx="10" cy="12" r="1.4" fill="#f6c83d"/>
            <circle cx="31" cy="27" r="1.1" fill="#38bdf8"/>
          </svg>
        </div>
        <span class="logo-text">天问天文社</span>
      </router-link>

      <nav class="nav-links" role="navigation" aria-label="主导航">
        <router-link
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="nav-link"
          :class="{ active: isNavActive(item) }"
        >
          {{ item.label }}
        </router-link>
      </nav>

      <div class="nav-actions">
        <button class="hamburger" :class="{ open: menuOpen }" @click="menuOpen = !menuOpen" aria-label="打开菜单">
          <span /><span /><span />
        </button>
      </div>
    </div>

    <transition name="slide-down">
      <div v-if="menuOpen" class="mobile-menu">
        <router-link
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="mobile-link"
          :class="{ active: isNavActive(item) }"
          @click="menuOpen = false"
        >
          {{ item.label }}
        </router-link>
      </div>
    </transition>
  </header>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const isScrolled = ref(false)
const menuOpen = ref(false)

const navItems = [
  { to: '/', label: '首页', exact: true },
  { to: '/about', label: '关于我们' },
  { to: '/news', label: '新闻公告' },
  { to: '/activities', label: '活动中心' },
  { to: '/science', label: '天文科普' },
  { to: '/works', label: '作品展示' },
  { to: '/recruit', label: '招新专栏' },
  { to: '/resources', label: '学习资源' },
  { to: '/message', label: '留言互动' },
]

function isNavActive(item) {
  if (item.exact) return route.path === item.to
  return route.path === item.to || route.path.startsWith(`${item.to}/`)
}

function onScroll() {
  isScrolled.value = window.scrollY > 24
}

onMounted(() => {
  onScroll()
  window.addEventListener('scroll', onScroll)
})
onUnmounted(() => window.removeEventListener('scroll', onScroll))
</script>

<style scoped>
.nav {
  position: fixed;
  inset: 0 0 auto 0;
  z-index: 1000;
  height: var(--nav-height);
  background: linear-gradient(180deg, rgba(3, 7, 17, .84), rgba(3, 7, 17, .56) 70%, transparent);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  transition: background .28s ease, box-shadow .28s ease, backdrop-filter .28s ease;
}

.nav::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(79,142,247,.28), transparent);
  opacity: .55;
}

.nav.scrolled,
.nav.menu-open {
  background: rgba(4, 10, 24, .9);
  backdrop-filter: blur(18px);
  -webkit-backdrop-filter: blur(18px);
  box-shadow: 0 12px 36px rgba(0, 0, 0, .18);
}

.nav-inner {
  display: flex;
  align-items: center;
  height: var(--nav-height);
  gap: 1.25rem;
}

.nav-logo {
  display: inline-flex;
  align-items: center;
  gap: .65rem;
  flex-shrink: 0;
  color: var(--color-primary);
  text-shadow: 0 0 18px rgba(79, 142, 247, .18);
}

.logo-icon {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  border: 1px solid rgba(116, 174, 255, .34);
  border-radius: 50%;
  background: rgba(79,142,247,.11);
  box-shadow: 0 0 22px rgba(79, 142, 247, .12);
}

.logo-icon svg {
  width: 30px;
  height: 30px;
}

.logo-text {
  font-size: 1.14rem;
  font-weight: 850;
  letter-spacing: .03em;
  color: #f4f8ff;
  white-space: nowrap;
}

.nav-links {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: .18rem;
  min-width: 0;
}

.nav-link {
  position: relative;
  padding: .42rem .72rem;
  border-radius: var(--radius-sm);
  color: #b5c4df;
  font-size: .88rem;
  font-weight: 600;
  white-space: nowrap;
  text-shadow: 0 1px 12px rgba(0, 0, 0, .34);
  transition: color .18s ease, background .18s ease, transform .18s ease;
}

.nav-link::before {
  content: '';
  position: absolute;
  left: 50%;
  right: 50%;
  bottom: .26rem;
  height: 1px;
  background: linear-gradient(90deg, var(--color-primary), var(--color-cyan));
  transition: left .18s ease, right .18s ease;
}

.nav-link:hover {
  color: #f4f8ff;
  background: rgba(255, 255, 255, .07);
}

.nav-link.active {
  color: #f5f9ff;
  background: rgba(79, 142, 247, .22);
  box-shadow: inset 0 0 0 1px rgba(132, 203, 255, .16);
}

.nav-link.active::before {
  left: .72rem;
  right: .72rem;
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: .75rem;
  flex-shrink: 0;
}

.hamburger {
  display: none;
  flex-direction: column;
  gap: 5px;
  padding: 6px;
}

.hamburger span {
  width: 22px;
  height: 2px;
  background: var(--color-text-secondary);
  border-radius: 2px;
  transition: transform .22s ease, opacity .22s ease;
}

.hamburger.open span:nth-child(1) { transform: translateY(7px) rotate(45deg); }
.hamburger.open span:nth-child(2) { opacity: 0; }
.hamburger.open span:nth-child(3) { transform: translateY(-7px) rotate(-45deg); }

.mobile-menu {
  display: flex;
  flex-direction: column;
  gap: .25rem;
  padding: 1rem;
  background: rgba(5, 12, 28, .96);
  border-top: 1px solid var(--color-border);
  backdrop-filter: blur(18px);
}

.mobile-link {
  padding: .8rem 1rem;
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
}

.mobile-link.active,
.mobile-link:hover {
  color: var(--color-primary);
  background: rgba(79,142,247,.12);
}

.slide-down-enter-active { transition: opacity .24s ease, transform .24s ease; }
.slide-down-leave-active { transition: opacity .18s ease, transform .18s ease; }
.slide-down-enter-from,
.slide-down-leave-to { opacity: 0; transform: translateY(-8px); }

@media (max-width: 1120px) {
  .logo-text {
    font-size: 1rem;
  }
  .nav-link {
    padding-inline: .5rem;
    font-size: .82rem;
  }
}

@media (max-width: 960px) {
  .nav-links {
    display: none;
  }
  .hamburger {
    display: flex;
  }
  .nav-inner {
    justify-content: space-between;
  }
}
</style>
