import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { bookingApi } from '@/api/bookingApi'

export const useBookingStore = defineStore('bookings', () => {
  const bookings = ref([])
  const loading = ref(false)
  const error = ref(null)

  const page = ref(0)
  const size = ref(7)
  const totalElements = ref(0)

  const totalPages = computed(() => {
    if (totalElements.value === 0) return 0
    return Math.ceil(totalElements.value / size.value)
  })

  const fetchBookings = async (newPage = page.value) => {
    loading.value = true
    error.value = null
    try {
      const response = await bookingApi.getAll(newPage, size.value)

      if (response.data?.content) {
        bookings.value = response.data.content || []
        totalElements.value = response.data.totalElements || 0
        page.value = newPage
      } else if (Array.isArray(response.data)) {
        bookings.value = response.data
        totalElements.value = response.data.length
        page.value = 0
      } else if (response.data?.bookings) {
        bookings.value = response.data.bookings || []
        totalElements.value = bookings.value.length
        page.value = 0
      } else {
        bookings.value = []
        totalElements.value = 0
      }
    } catch (err) {
      error.value = 'Ошибка загрузки бронирований'
      console.error(err)
    } finally {
      loading.value = false
    }
  }

  const searchBookings = async (number, name, newPage = 0) => {
    loading.value = true
    error.value = null
    try {
      const params = { page: newPage, size: size.value }
      if (number) params.number = number
      if (name) params.name = name

      const response = await bookingApi.search(params)

      if (response.data?.content) {
        bookings.value = response.data.content || []
        totalElements.value = response.data.totalElements || 0
        page.value = newPage
      } else if (response.data?.bookings) {
        bookings.value = response.data.bookings || []
        totalElements.value = bookings.value.length
        page.value = 0
      } else {
        bookings.value = []
        totalElements.value = 0
      }
    } catch (err) {
      if (err.response?.status === 404) {
        bookings.value = []
        totalElements.value = 0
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
      alert('Ошибка освобождения места')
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

  const changePage = (newPage) => {
    if (newPage >= 0 && newPage < totalPages.value) {
      fetchBookings(newPage)
    }
  }

  return {
    bookings,
    loading,
    error,
    page,
    size,
    totalElements,
    totalPages,
    fetchBookings,
    searchBookings,
    createBooking,
    releaseBooking,
    payBooking,
    changePage,
  }
})
