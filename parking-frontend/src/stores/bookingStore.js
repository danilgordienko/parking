import { defineStore } from 'pinia'
import { ref } from 'vue'
import { bookingApi } from '@/api/bookingApi'

export const useBookingStore = defineStore('bookings', () => {
  const bookings = ref([])
  const loading = ref(false)
  const error = ref(null)

  const fetchBookings = async () => {
    loading.value = true
    error.value = null
    try {
      const response = await bookingApi.getAll()
      bookings.value = response.data.bookings || []
    } catch (err) {
      error.value = 'Ошибка загрузки бронирований'
      console.error(err)
    } finally {
      loading.value = false
    }
  }

  const searchBookings = async (number, name) => {
    loading.value = true
    error.value = null
    try {
      const params = {}
      if (number) params.number = number
      if (name) params.name = name

      const response = await bookingApi.search(params)
      bookings.value = response.data.bookings || []
    } catch (err) {
      if (err.response?.status === 404) {
        bookings.value = []
      } else {
        error.value = 'Ошибка поиска'
      }
    } finally {
      loading.value = false
    }
  }

  const createBooking = async (bookingData) => {
    loading.value = true
    error.value = null
    try {
      const response = await bookingApi.create(bookingData)
      await fetchBookings()
      return response.data
    } catch (err) {
      error.value = 'Ошибка создания бронирования'
      throw err
    } finally {
      loading.value = false
    }
  }

  const releaseBooking = async (id) => {
    loading.value = true
    error.value = null
    try {
      await bookingApi.release(id)
      await fetchBookings()
    } catch (err) {
      error.value = 'Ошибка освобождения места'
      throw err
    } finally {
      loading.value = false
    }
  }

  const payBooking = async (id) => {
    loading.value = true
    error.value = null
    try {
      await bookingApi.pay(id)
      await fetchBookings()
    } catch (err) {
      error.value = 'Ошибка оплаты'
      throw err
    } finally {
      loading.value = false
    }
  }

  return {
    bookings,
    loading,
    error,
    fetchBookings,
    searchBookings,
    createBooking,
    releaseBooking,
    payBooking,
  }
})
