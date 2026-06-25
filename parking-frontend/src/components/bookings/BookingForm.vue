<script setup>
import { ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useCarStore } from '@/stores/carStore'
import { useParkingSpotStore } from '@/stores/parkingSpotStore'

const props = defineProps({
  visible: Boolean,
})

const emit = defineEmits(['update:visible', 'save'])

const carStore = useCarStore()
const spotStore = useParkingSpotStore()
const { cars } = storeToRefs(carStore)
const { freeSpots } = storeToRefs(spotStore)

const form = ref({
  car_id: null,
  spot_id: null,
  start_time: '',
  end_time: '',
})

const errors = ref({})
const loading = ref(false)

const setDefaultStartTime = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  form.value.start_time = `${year}-${month}-${day}T${hours}:${minutes}`
}

const validate = () => {
  errors.value = {}

  if (!form.value.car_id) {
    errors.value.car_id = 'Выберите автомобиль'
  }

  if (!form.value.spot_id) {
    errors.value.spot_id = 'Выберите парковочное место'
  }

  if (!form.value.start_time) {
    errors.value.start_time = 'Выберите время начала'
  }

  if (form.value.end_time && form.value.start_time) {
    const start = new Date(form.value.start_time)
    const end = new Date(form.value.end_time)
    if (end <= start) {
      errors.value.end_time = 'Время окончания должно быть позже времени начала'
    }
  }

  return Object.keys(errors.value).length === 0
}

watch(
  () => props.visible,
  async (visible) => {
    if (visible) {
      await Promise.all([carStore.fetchCars(), spotStore.fetchFreeSpots()])
      form.value = {
        car_id: null,
        spot_id: null,
        start_time: '',
        end_time: '',
      }
      setDefaultStartTime()
      errors.value = {}
    }
  },
)

const save = async () => {
  if (!validate()) return

  loading.value = true
  try {
    const bookingData = {
      car_id: form.value.car_id,
      spot_id: form.value.spot_id,
      start_time: form.value.start_time,
    }
    if (form.value.end_time) {
      bookingData.end_time = form.value.end_time
    }
    await emit('save', bookingData)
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
        <h3>Новое бронирование</h3>
        <button class="modal__close" @click="close">×</button>
      </div>

      <div class="modal__body">
        <div class="form-group">
          <label class="form-label">Автомобиль *</label>
          <select v-model="form.car_id" class="form-input" :class="{ error: errors.car_id }">
            <option :value="null">Выберите автомобиль</option>
            <option v-for="car in cars" :key="car.id" :value="car.id">
              {{ car.number }} - {{ car.brand }} ({{ car.owner || 'нет владельца' }})
            </option>
          </select>
          <span v-if="errors.car_id" class="form-error">{{ errors.car_id }}</span>
        </div>

        <div class="form-group">
          <label class="form-label">Парковочное место *</label>
          <select v-model="form.spot_id" class="form-input" :class="{ error: errors.spot_id }">
            <option :value="null">Выберите место</option>
            <option v-for="spot in freeSpots" :key="spot.id" :value="spot.id">
              Место {{ spot.number }}
            </option>
          </select>
          <span v-if="errors.spot_id" class="form-error">{{ errors.spot_id }}</span>
          <div v-if="freeSpots.length === 0" class="form-hint">Свободных мест нет</div>
        </div>

        <div class="form-group">
          <label class="form-label">Время начала *</label>
          <input
            v-model="form.start_time"
            type="datetime-local"
            class="form-input"
            :class="{ error: errors.start_time }"
          />
          <span v-if="errors.start_time" class="form-error">{{ errors.start_time }}</span>
        </div>

        <div class="form-group">
          <label class="form-label">Время окончания</label>
          <input
            v-model="form.end_time"
            type="datetime-local"
            class="form-input"
            :class="{ error: errors.end_time }"
          />
          <span v-if="errors.end_time" class="form-error">{{ errors.end_time }}</span>
        </div>
      </div>

      <div class="modal__footer">
        <button class="btn btn-secondary" @click="close">Отмена</button>
        <button class="btn btn-primary" @click="save" :disabled="loading">
          {{ loading ? 'Сохранение...' : 'Забронировать' }}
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

.form-hint {
  display: block;
  margin-top: 0.25rem;
  font-size: 0.75rem;
  color: #6b7280;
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

input[type='datetime-local'] {
  appearance: none;
}

input[type='datetime-local']::-webkit-calendar-picker-indicator {
  cursor: pointer;
}
</style>
