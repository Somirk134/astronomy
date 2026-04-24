<template>
  <div class="portal-root">
    <!-- 星空动画背景 -->
    <StarfieldBg />
    <TheNav />
    <main class="portal-main">
      <router-view v-slot="{ Component }">
        <transition name="page" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
    <TheFooter />
    <ToastNotify />
  </div>
</template>

<script setup>
import TheNav from '@/components/portal/TheNav.vue'
import TheFooter from '@/components/portal/TheFooter.vue'
import ToastNotify from '@/components/common/ToastNotify.vue'
import StarfieldBg from '@/components/common/StarfieldBg.vue'
</script>

<style scoped>
.portal-root {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  position: relative;
}
.portal-main {
  flex: 1;
  position: relative;
  z-index: 1;
}

/* 页面切换动画 */
.page-enter-active, .page-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}
.page-enter-from { opacity: 0; transform: translateY(12px); }
.page-leave-to   { opacity: 0; transform: translateY(-8px); }
</style>
