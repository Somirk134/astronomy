<template>
  <div class="stars-bg" aria-hidden="true">
    <div
      v-for="i in starCount"
      :key="i"
      class="star"
      :style="starStyle(i)"
    />
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ count: { type: Number, default: 120 } })
const starCount = computed(() => props.count)

function starStyle(i) {
  const seed = i * 2654435761
  const x = ((seed ^ (seed >> 16)) * 0x45d9f3b) % 100
  const y = ((seed * 1664525 + 1013904223) % 100000) / 1000
  const size = (((seed * 6364136223846793005n) || (i % 5)) % 3) + 1
  const delay = (i % 7) * 0.6
  const dur = 2 + (i % 4)
  return {
    left: `${Math.abs(x)}%`,
    top: `${Math.abs(y)}%`,
    width: `${size}px`,
    height: `${size}px`,
    animationDelay: `${delay}s`,
    animationDuration: `${dur}s`,
    opacity: 0.3 + (i % 5) * 0.14
  }
}
</script>

<style scoped>
.stars-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.star {
  position: absolute;
  border-radius: 50%;
  background: #fff;
  animation: twinkle var(--dur, 3s) ease-in-out infinite;
  animation-delay: var(--delay, 0s);
}

@keyframes twinkle {
  0%, 100% { opacity: inherit; transform: scale(1); }
  50%       { opacity: 0.1; transform: scale(0.6); }
}
</style>
