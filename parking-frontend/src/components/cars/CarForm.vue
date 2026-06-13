<script setup>
import { ref, watch, computed, onMounted } from 'vue'
import { useOwnerStore } from '@/stores/ownerStore'
import { storeToRefs } from 'pinia'

const props = defineProps({
  visible: Boolean,
  car: {
    type: Object,
    default: null,
  },
})

const emit = defineEmits(['update:visible', 'save'])

const ownerStore = useOwnerStore()
const { owners } = storeToRefs(ownerStore)

const form = ref({
  owner_id: null,
  number: '',
  brand: '',
})

const errors = ref({})
const loading = ref(false)

const isEdit = computed(() => !!props.car?.id)

onMounted(() => {
  ownerStore.fetchOwners()
})

const validate = () => {
  errors.value = {}

  if (!form.value.owner_id) {
    errors.value.owner_id = 'Выберите владельца'
  }

  if (!form.value.number?.trim()) {
    errors.value.number = 'Номер автомобиля обязателен'
  } else if (form.value.number.length < 2) {
    errors.value.number = 'Введите корректный номер'
  }

  if (!form.value.brand?.trim()) {
    errors.value.brand = 'Марка автомобиля обязательна'
  } else if (form.value.brand.length < 2) {
    errors.value.brand = 'Введите корректную марку'
  }

  return Object.keys(errors.value).length === 0
}

watch(
  () => props.car,
  (newCar) => {
    if (newCar) {
      form.value = {
        owner_id: newCar.owner_id || null,
        number: newCar.number || '',
        brand: newCar.brand || '',
      }
    } else {
      form.value = { owner_id: null, number: '', brand: '' }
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
        <h3>{{ isEdit ? 'Редактировать автомобиль' : 'Новый автомобиль' }}</h3>
        <button class="modal__close" @click="close">×</button>
      </div>

      <div class="modal__body">
        <div class="form-group">
          <label class="form-label">Владелец *</label>
          <select v-model="form.owner_id" class="form-input" :class="{ error: errors.owner_id }">
            <option :value="null">Выберите владельца</option>
            <option v-for="owner in owners" :key="owner.id" :value="owner.id">
              {{ owner.full_name }} ({{ owner.phone }})
            </option>
          </select>
          <span v-if="errors.owner_id" class="form-error">{{ errors.owner_id }}</span>
        </div>

        <div class="form-group">
          <label class="form-label">Номер автомобиля *</label>
          <input
            v-model="form.number"
            type="text"
            class="form-input"
            :class="{ error: errors.number }"
            placeholder="Например: А123ВС77"
          />
          <span v-if="errors.number" class="form-error">{{ errors.number }}</span>
        </div>

        <div class="form-group">
          <label class="form-label">Марка *</label>
          <input
            v-model="form.brand"
            type="text"
            class="form-input"
            :class="{ error: errors.brand }"
            placeholder="Например: Toyota, BMW, Mercedes"
          />
          <span v-if="errors.brand" class="form-error">{{ errors.brand }}</span>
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

select.form-input {
  cursor: pointer;
}
</style>
