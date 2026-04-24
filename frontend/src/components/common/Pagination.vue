<template>
  <div class="pagination" v-if="totalPages > 1">
    <button
      class="page-btn text-btn"
      :disabled="modelValue <= 1"
      @click="emit('update:modelValue', modelValue - 1)"
    >
      上一页
    </button>

    <button
      v-for="p in pages"
      :key="p"
      class="page-btn"
      :class="{ active: p === modelValue, ellipsis: p === '...' }"
      :disabled="p === '...'"
      @click="p !== '...' && emit('update:modelValue', p)"
    >
      {{ p }}
    </button>

    <button
      class="page-btn text-btn"
      :disabled="modelValue >= totalPages"
      @click="emit('update:modelValue', modelValue + 1)"
    >
      下一页
    </button>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  modelValue: { type: Number, default: 1 },
  total: { type: Number, default: 0 },
  pageSize: { type: Number, default: 10 }
})

const emit = defineEmits(['update:modelValue'])

const totalPages = computed(() => Math.ceil(props.total / props.pageSize))

const pages = computed(() => {
  const current = props.modelValue
  const total = totalPages.value
  if (total <= 7) return Array.from({ length: total }, (_, index) => index + 1)
  if (current <= 4) return [1, 2, 3, 4, 5, '...', total]
  if (current >= total - 3) return [1, '...', total - 4, total - 3, total - 2, total - 1, total]
  return [1, '...', current - 1, current, current + 1, '...', total]
})
</script>

<style scoped>
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 6px;
  margin-top: 2rem;
  flex-wrap: wrap;
}

.page-btn {
  min-width: 36px;
  height: 36px;
  padding: 0 10px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.text-btn {
  min-width: 68px;
}

.page-btn:hover:not(:disabled):not(.ellipsis) {
  background: rgba(79, 142, 247, 0.12);
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.page-btn.active {
  background: var(--color-primary);
  border-color: var(--color-primary);
  color: #fff;
}

.page-btn:disabled:not(.ellipsis) {
  opacity: 0.35;
  cursor: not-allowed;
}

.page-btn.ellipsis {
  background: transparent;
  border-color: transparent;
  cursor: default;
}
</style>
