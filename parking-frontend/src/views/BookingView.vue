<script setup>
import BookingList from '@/components/bookings/BookingList.vue'
</script>

<template>
  <div class="booking-view">
    <h1 class="booking-view__title">Бронирование мест</h1>
    <BookingList />
  </div>
</template>

<style scoped>
.booking-view {
  padding: 1.5rem;
}

.booking-view__title {
  margin: 0 0 1.5rem 0;
  font-size: 1.5rem;
  font-weight: 600;
  color: #1f2937;
}
</style>
