<script setup>
import { ref, onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import { useBookingStore } from '@/stores/bookingStore'
import BookingForm from './BookingForm.vue'
import Pagination from '@/components/common/Pagination.vue'

const bookingStore = useBookingStore()
const { bookings, loading, error, page, totalPages, totalElements } = storeToRefs(bookingStore)

const showCreateDialog = ref(false)
const searchNumber = ref('')
const searchName = ref('')
let searchTimeout = null

onMounted(() => {
  bookingStore.fetchBookings()
})

const handleSearch = () => {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => {
    bookingStore.searchBookings(searchNumber.value, searchName.value)
  }, 300)
}

const clearSearch = () => {
  searchNumber.value = ''
  searchName.value = ''
  bookingStore.fetchBookings()
}

const handleCreateBooking = async (bookingData) => {
  await bookingStore.createBooking(bookingData)
  showCreateDialog.value = false
}

const handlePay = async (id) => {
  if (confirm('Подтвердите оплату?')) {
    await bookingStore.payBooking(id)
  }
}

const handleRelease = async (id) => {
  if (confirm('Освободить место? Бронирование будет завершено.')) {
    await bookingStore.releaseBooking(id)
  }
}

const changePage = (newPage) => {
  bookingStore.changePage(newPage)
}
</script>

<template>
  <div class="booking-list">
    <div class="toolbar">
      <div class="search-form">
        <input
          v-model="searchNumber"
          type="text"
          placeholder="Поиск по номеру автомобиля"
          class="search-input"
          @input="handleSearch"
        />
        <input
          v-model="searchName"
          type="text"
          placeholder="Поиск по ФИО владельца"
          class="search-input"
          @input="handleSearch"
        />
        <button class="btn btn-secondary" @click="clearSearch">Очистить</button>
      </div>
      <button class="btn btn-primary" @click="showCreateDialog = true">+ Новое бронирование</button>
    </div>

    <div v-if="loading" class="loading">Загрузка...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else-if="bookings.length === 0" class="empty">Нет бронирований</div>
    <div v-else class="bookings-cards">
      <div v-for="booking in bookings" :key="booking.id" class="booking-card">
        <div class="booking-card__content">
          <div class="booking-card__info">
            <div class="info-row">
              <span class="label">ID:</span>
              <span class="value">{{ booking.id }}</span>
            </div>
            <div class="info-row">
              <span class="label">Автомобиль:</span>
              <span class="value">{{ booking.car || 'Не указан' }}</span>
            </div>
            <div class="info-row">
              <span class="label">Место:</span>
              <span class="value">{{ booking.spot ? `Место ${booking.spot}` : 'Не указано' }}</span>
            </div>
            <div class="info-row">
              <span class="label">Начало:</span>
              <span class="value">{{
                booking.startTime ? new Date(booking.startTime).toLocaleString() : '-'
              }}</span>
            </div>
            <div class="info-row">
              <span class="label">Конец:</span>
              <span class="value">{{
                booking.endTime ? new Date(booking.endTime).toLocaleString() : '-'
              }}</span>
            </div>
            <div class="info-row">
              <span class="label">Статус:</span>
              <span :class="['status-badge', booking.active ? 'status-active' : 'status-inactive']">
                {{ booking.active ? 'Активно' : 'Завершено' }}
              </span>
            </div>
            <div class="info-row">
              <span class="label">Оплата:</span>
              <span :class="['payment-badge', booking.paid ? 'payment-paid' : 'payment-unpaid']">
                {{ booking.paid ? 'Оплачено' : 'Не оплачено' }}
              </span>
            </div>
          </div>

          <div class="booking-card__actions">
            <button
              v-if="booking.active && !booking.paid"
              class="btn btn-success"
              @click="handlePay(booking.id)"
            >
              Оплатить
            </button>
            <button
              v-if="booking.active"
              class="btn btn-warning"
              @click="handleRelease(booking.id)"
            >
              Освободить
            </button>
          </div>
        </div>
      </div>
    </div>

    <Pagination
      :current-page="page"
      :total-pages="totalPages"
      :total-elements="totalElements"
      @page-change="changePage"
    />

    <BookingForm v-model:visible="showCreateDialog" @save="handleCreateBooking" />
  </div>
</template>

<style scoped>
.booking-list {
  background: white;
  border-radius: 8px;
  padding: 1rem;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  gap: 1rem;
  flex-wrap: wrap;
}

.search-form {
  display: flex;
  gap: 0.5rem;
  flex: 1;
  flex-wrap: wrap;
}

.search-input {
  flex: 1;
  min-width: 200px;
  padding: 0.5rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 0.875rem;
}

.search-input:focus {
  outline: none;
  border-color: #3b82f6;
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

.btn-primary:hover {
  background: #2563eb;
}

.btn-secondary {
  background: #e5e7eb;
  color: #374151;
}

.btn-secondary:hover {
  background: #d1d5db;
}

.btn-success {
  background: #10b981;
  color: white;
}

.btn-success:hover {
  background: #059669;
}

.btn-warning {
  background: #f59e0b;
  color: white;
}

.btn-warning:hover {
  background: #d97706;
}

.bookings-cards {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.booking-card {
  background: #f9fafb;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  overflow: hidden;
  transition: box-shadow 0.2s;
}

.booking-card:hover {
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.booking-card__content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.booking-card__info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 0.75rem;
  flex: 1;
}

.info-row {
  display: flex;
  align-items: baseline;
  gap: 0.5rem;
}

.info-row .label {
  font-size: 0.75rem;
  font-weight: 500;
  color: #6b7280;
  text-transform: uppercase;
}

.info-row .value {
  font-size: 0.875rem;
  color: #1f2937;
}

.booking-card__actions {
  display: flex;
  gap: 0.75rem;
}

.status-badge,
.payment-badge {
  display: inline-block;
  padding: 0.25rem 0.5rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 500;
}

.status-active {
  background: #dbeafe;
  color: #1e40af;
}

.status-inactive {
  background: #e5e7eb;
  color: #374151;
}

.payment-paid {
  background: #d1fae5;
  color: #065f46;
}

.payment-unpaid {
  background: #fee2e2;
  color: #991b1b;
}

.loading,
.error,
.empty {
  text-align: center;
  padding: 2rem;
}

.error {
  color: #ef4444;
}

.empty {
  color: #9ca3af;
}

@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
  }

  .search-form {
    width: 100%;
  }

  .search-input {
    width: 100%;
  }

  .booking-card__content {
    flex-direction: column;
    align-items: stretch;
  }

  .booking-card__actions {
    justify-content: flex-end;
  }
}
</style>
