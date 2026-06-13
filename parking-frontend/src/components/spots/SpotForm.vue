<script setup>
import { ref, watch, computed } from 'vue'

const props = defineProps({
  visible: Boolean,
  spot: {
    type: Object,
    default: null,
  },
})

const emit = defineEmits(['update:visible', 'save'])

const form = ref({
  number: '',
  occupied: false,
})

const errors = ref({})
const loading = ref(false)

const isEdit = computed(() => !!props.spot?.id)

const validate = () => {
  errors.value = {}

  if (!form.value.number?.trim()) {
    errors.value.number = 'Номер места обязателен'
  } else if (form.value.number.length < 1) {
    errors.value.number = 'Введите номер места'
  }

  return Object.keys(errors.value).length === 0
}

watch(
  () => props.spot,
  (newSpot) => {
    if (newSpot) {
      form.value = {
        number: newSpot.number || '',
        occupied: newSpot.occupied || false,
      }
    } else {
      form.value = { number: '', occupied: false }
    }
    errors.value = {}
  },
  { immediate: true },
)

const save = async () => {
  if (!validate()) return

  loading.value = true
  try {
    await emit('save', { ...form.value })
    close()
  } catch (error) {
    console.error('Save error:', error)
  } finally {
    loading.value = false
  }
}

const close = () => {
  emit('update:visible', false)
}
</script>

<template>
  <div v-if="visible" class="modal-overlay" @click.self="close">
    <div class="modal">
      <div class="modal__header">
        <h3>{{ isEdit ? 'Редактировать место' : 'Новое место' }}</h3>
        <button class="modal__close" @click="close">×</button>
      </div>

      <div class="modal__body">
        <div class="form-group">
          <label class="form-label">Номер места *</label>
          <input
            v-model="form.number"
            type="text"
            class="form-input"
            :class="{ error: errors.number }"
            placeholder="Например: A1, B2, C3"
          />
          <span v-if="errors.number" class="form-error">{{ errors.number }}</span>
        </div>

        <div class="form-group">
          <label class="form-label">Статус</label>
          <select v-model="form.occupied" class="form-input">
            <option :value="false">Свободно</option>
            <option :value="true">Занято</option>
          </select>
        </div>
      </div>

      <div class="modal__footer">
        <button class="btn btn-secondary" @click="close">Отмена</button>
        <button class="btn btn-primary" @click="save" :disabled="loading">
          {{ loading ? 'Сохранение...' : 'Сохранить' }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow: auto;
}

.modal__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid #e5e7eb;
}

.modal__header h3 {
  margin: 0;
  font-size: 1.125rem;
  font-weight: 600;
}

.modal__close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #6b7280;
}

.modal__close:hover {
  color: #374151;
}

.modal__body {
  padding: 1.5rem;
}

.modal__footer {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  padding: 1rem 1.5rem;
  border-top: 1px solid #e5e7eb;
}

.form-group {
  margin-bottom: 1rem;
}

.form-label {
  display: block;
  margin-bottom: 0.5rem;
  font-size: 0.875rem;
  font-weight: 500;
  color: #374151;
}

.form-input {
  width: 100%;
  padding: 0.5rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 0.875rem;
  transition: border-color 0.2s;
}

.form-input:focus {
  outline: none;
  border-color: #3b82f6;
  ring: 2px solid rgba(59, 130, 246, 0.1);
}

.form-input.error {
  border-color: #ef4444;
}

.form-error {
  display: block;
  margin-top: 0.25rem;
  font-size: 0.75rem;
  color: #ef4444;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 6px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary {
  background: #3b82f6;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: #2563eb;
}

.btn-secondary {
  background: #e5e7eb;
  color: #374151;
}

.btn-secondary:hover {
  background: #d1d5db;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
