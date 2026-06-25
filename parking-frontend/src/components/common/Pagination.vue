<script setup>
import { computed } from 'vue'

const props = defineProps({
  currentPage: {
    type: Number,
    required: true,
    default: 0,
  },
  totalPages: {
    type: Number,
    required: true,
    default: 0,
  },
  totalElements: {
    type: Number,
    default: 0,
  },
})

const emit = defineEmits(['page-change'])

const totalPages = computed(() => props.totalPages || 0)
const currentPage = computed(() => props.currentPage || 0)

const prevPage = () => {
  if (currentPage.value > 0) {
    emit('page-change', currentPage.value - 1)
  }
}

const nextPage = () => {
  if (currentPage.value < totalPages.value - 1) {
    emit('page-change', currentPage.value + 1)
  }
}
</script>

<template>
  <div v-if="totalPages > 1" class="pagination">
    <button class="pagination__btn" :disabled="currentPage === 0" @click="prevPage">◀ Назад</button>

    <span class="pagination__info">
      Страница {{ currentPage + 1 }} из {{ totalPages }}
      <span class="pagination__count">(всего: {{ totalElements }})</span>
    </span>

    <button class="pagination__btn" :disabled="currentPage >= totalPages - 1" @click="nextPage">
      Вперед ▶
    </button>
  </div>
</template>

<style scoped>
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
  padding: 1rem 0;
  border-top: 1px solid #e5e7eb;
  margin-top: 1rem;
}

.pagination__btn {
  padding: 0.5rem 1rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  background: white;
  cursor: pointer;
  transition: all 0.2s;
}

.pagination__btn:hover:not(:disabled) {
  background: #f3f4f6;
}

.pagination__btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination__info {
  color: #6b7280;
  font-size: 0.875rem;
}

.pagination__count {
  color: #9ca3af;
  font-size: 0.75rem;
  margin-left: 0.5rem;
}
</style>
